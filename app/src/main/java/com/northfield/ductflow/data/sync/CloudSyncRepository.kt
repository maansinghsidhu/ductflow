package com.northfield.ductflow.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.ductflow.BuildConfig
import com.northfield.ductflow.data.local.DuctFlowRepository
import com.northfield.ductflow.data.local.PreferencesRepository
import com.northfield.ductflow.domain.HvacProject
import com.northfield.ductflow.domain.RoomBlock
import com.northfield.ductflow.domain.ScheduleCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userId: String? = null,
    val isBusy: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val ductFlowRepository: DuctFlowRepository,
    private val preferencesRepository: PreferencesRepository,
) {
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    private fun resolveAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun resolveFirestore(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    suspend fun refreshStatus() {
        val prefs = preferencesRepository.getSnapshot()
        val auth = resolveAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = auth != null,
                isSignedIn = user != null,
                userEmail = user?.email,
                userId = user?.uid,
                lastSyncedEpochMs = prefs.lastCloudSyncEpochMs,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> =
        runCatching {
            val auth = resolveAuth()
                ?: error("Firebase is not configured in this build.")
            val webClientIdRes = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName,
            )
            val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
            require(webClientId.isNotBlank()) {
                "Google OAuth web client ID is not provisioned in google-services.json."
            }

            _state.update { it.copy(isBusy = true, statusMessage = "Signing in with Google…") }
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = try {
                credentialManager.getCredential(activity, request)
            } catch (noCred: NoCredentialException) {
                throw IllegalStateException(
                    "No Google account found on this device. Sign in to Google Play first.",
                    noCred,
                )
            }
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            auth.signInWithCredential(firebaseCredential).await()
            refreshStatus()
            _state.update { it.copy(isBusy = false, statusMessage = "Signed in as ${auth.currentUser?.email}") }
        }.onFailure { err ->
            _state.update { it.copy(isBusy = false, statusMessage = err.message ?: "Sign-in canceled.") }
        }

    suspend fun signOut() {
        resolveAuth()?.signOut()
        refreshStatus()
        _state.update { it.copy(statusMessage = "Signed out of cloud sync.") }
    }

    suspend fun syncToCloud(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val auth = resolveAuth()
                    ?: error("Cloud sync unavailable in offline preview build.")
                val db = resolveFirestore()
                    ?: error("Firestore database '${BuildConfig.FIRESTORE_DATABASE_ID}' unavailable.")
                val uid = auth.currentUser?.uid
                    ?: error("Sign in with Google first to sync across devices.")

                _state.update { it.copy(isBusy = true, statusMessage = "Syncing projects to Firestore…") }

                val projects: List<HvacProject> = ductFlowRepository.getAllProjectsSnapshot()
                val rooms: List<RoomBlock> = ductFlowRepository.getAllRoomsSnapshot()
                val now = System.currentTimeMillis()

                for (project in projects) {
                    val data = mapOf(
                        "id" to project.id,
                        "name" to project.name,
                        "address" to project.address,
                        "climateZone" to project.climateZone.name,
                        "summerOutdoorF" to project.summerOutdoorF,
                        "winterOutdoorF" to project.winterOutdoorF,
                        "targetFrictionRate" to project.targetFrictionRate,
                        "targetStaticPressureWc" to project.targetStaticPressureWc,
                        "trunkHeightInches" to project.trunkHeightInches,
                        "updatedAtEpochMs" to project.updatedAtEpochMs,
                    )
                    db.collection("users").document(uid)
                        .collection("records").document("hvac_projects")
                        .collection("items").document(project.id)
                        .set(data, SetOptions.merge())
                        .await()
                }

                for (room in rooms) {
                    val data = mapOf(
                        "id" to room.id,
                        "projectId" to room.projectId,
                        "name" to room.name,
                        "floorAreaSqFt" to room.floorAreaSqFt,
                        "ceilingHeightFt" to room.ceilingHeightFt,
                        "windowAreaSqFt" to room.windowAreaSqFt,
                        "orientation" to room.primaryWindowOrientation.name,
                        "hasDedicatedReturn" to room.hasDedicatedReturn,
                    )
                    db.collection("users").document(uid)
                        .collection("records").document("room_blocks")
                        .collection("items").document(room.id)
                        .set(data, SetOptions.merge())
                        .await()
                }

                val backupJson = ScheduleCodec.exportProjectJson(projects, rooms, now)
                db.collection("users").document(uid)
                    .collection("backups").document("latest")
                    .set(
                        mapOf(
                            "exportedAtEpochMs" to now,
                            "projectCount" to projects.size,
                            "roomCount" to rooms.size,
                            "payloadJson" to backupJson,
                        ),
                        SetOptions.merge(),
                    )
                    .await()

                preferencesRepository.setLastCloudSyncMs(now)
                _state.update {
                    it.copy(
                        isBusy = false,
                        lastSyncedEpochMs = now,
                        statusMessage = "Synced ${projects.size} projects & ${rooms.size} rooms.",
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(isBusy = false, statusMessage = err.message ?: "Cloud sync failed.")
                }
            }
        }
}
