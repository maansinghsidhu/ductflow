package com.northfield.ductflow.ui

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.ductflow.BuildConfig
import com.northfield.ductflow.data.AppContainer
import com.northfield.ductflow.data.ai.AiBlueprintAnalyzer
import com.northfield.ductflow.data.billing.EntitlementRepository
import com.northfield.ductflow.data.billing.EntitlementState
import com.northfield.ductflow.data.export.ExportCoordinator
import com.northfield.ductflow.data.local.DuctFlowRepository
import com.northfield.ductflow.data.local.PreferencesRepository
import com.northfield.ductflow.data.local.StudioPreferences
import com.northfield.ductflow.data.local.ThemeModePreference
import com.northfield.ductflow.data.sync.CloudSyncRepository
import com.northfield.ductflow.data.sync.CloudSyncState
import com.northfield.ductflow.domain.AiBlueprintAnalysis
import com.northfield.ductflow.domain.ClimateZonePreset
import com.northfield.ductflow.domain.DuctSizingResult
import com.northfield.ductflow.domain.HvacProject
import com.northfield.ductflow.domain.ManualDEngine
import com.northfield.ductflow.domain.ManualJEngine
import com.northfield.ductflow.domain.ProjectLoadSummary
import com.northfield.ductflow.domain.RoomBlock
import com.northfield.ductflow.domain.ScheduleCodec
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class StudioMode {
    FLOOR_STUDIO,
    DUCTULATOR,
    SCHEDULE,
}

enum class DialAdjustTarget {
    CFM,
    FRICTION_RATE,
}

data class DuctulatorState(
    val cfm: Int = 380,
    val frictionRate: Double = 0.08,
    val rectangularHeightIn: Int = 8,
    val isTrunkMode: Boolean = false,
    val adjustTarget: DialAdjustTarget = DialAdjustTarget.CFM,
    val linkedRoomId: String? = null,
    val sizingResult: DuctSizingResult = ManualDEngine.sizeDuct(380, 0.08, 8, false),
)

data class DuctFlowUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val studioMode: StudioMode = StudioMode.FLOOR_STUDIO,
    val projects: List<HvacProject> = emptyList(),
    val activeProject: HvacProject? = null,
    val summary: ProjectLoadSummary? = null,
    val selectedRoomId: String? = null,
    val ductulator: DuctulatorState = DuctulatorState(),
    val preferences: StudioPreferences = StudioPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val editingRoom: RoomBlock? = null,
    val isRoomEditorOpen: Boolean = false,
    val isAiSheetOpen: Boolean = false,
    val isAiAnalyzing: Boolean = false,
    val aiAnalysis: AiBlueprintAnalysis? = null,
    val isPaywallOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isProjectArchiveOpen: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DuctFlowViewModel(
    private val repository: DuctFlowRepository,
    private val preferencesRepository: PreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val aiBlueprintAnalyzer: AiBlueprintAnalyzer,
    private val cloudSyncRepository: CloudSyncRepository,
    private val exportCoordinator: ExportCoordinator,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DuctFlowUiState())
    val uiState: StateFlow<DuctFlowUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var seedJob: Job? = null
    private var observeJob: Job? = null

    init {
        bootstrap()
    }

    private fun bootstrap() {
        seedJob?.cancel()
        seedJob = viewModelScope.launch {
            runCatching {
                repository.ensureSeededAndResolveActiveProject()
                cloudSyncRepository.refreshStatus()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Unable to load local HVAC database.",
                    )
                }
            }
        }

        val activeRoomsFlow = combine(
            repository.observeProjects(),
            preferencesRepository.preferencesFlow,
        ) { projects, prefs ->
            val active = projects.firstOrNull { it.id == prefs.activeProjectId }
                ?: projects.firstOrNull()
            Triple(projects, active, prefs)
        }.flatMapLatest { (projects, active, prefs) ->
            if (active == null) {
                flowOf(StudioSnapshot(projects, null, emptyList(), prefs))
            } else {
                repository.observeRooms(active.id).combine(flowOf(Unit)) { rooms, _ ->
                    StudioSnapshot(projects, active, rooms, prefs)
                }
            }
        }

        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            combine(
                activeRoomsFlow,
                entitlementRepository.state,
                cloudSyncRepository.state,
            ) { snapshot, entitlement, cloudSync ->
                Triple(snapshot, entitlement, cloudSync)
            }.collect { (snapshot, entitlement, cloudSync) ->
                val summary = snapshot.active?.let {
                    ManualJEngine.calculateProjectSummary(it, snapshot.rooms)
                }
                _uiState.update { current ->
                    val resolvedSelectedRoom = current.selectedRoomId
                        ?.takeIf { id -> snapshot.rooms.any { it.id == id } }
                        ?: snapshot.rooms.firstOrNull()?.id
                    current.copy(
                        isLoading = false,
                        errorMessage = null,
                        projects = snapshot.projects,
                        activeProject = snapshot.active,
                        summary = summary,
                        selectedRoomId = resolvedSelectedRoom,
                        preferences = snapshot.prefs,
                        entitlement = entitlement,
                        cloudSync = cloudSync,
                    )
                }
            }
        }
    }

    fun retryBootstrap() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        bootstrap()
    }

    fun handleShortcutAction(action: String?) {
        when (action) {
            ACTION_ADD_ROOM -> {
                _uiState.update { it.copy(studioMode = StudioMode.FLOOR_STUDIO) }
                openNewRoomEditor()
            }
            ACTION_DUCTULATOR -> {
                _uiState.update { it.copy(studioMode = StudioMode.DUCTULATOR) }
            }
        }
    }

    fun selectStudioMode(mode: StudioMode) {
        _uiState.update { it.copy(studioMode = mode) }
    }

    fun selectRoom(roomId: String) {
        _uiState.update { it.copy(selectedRoomId = roomId) }
    }

    fun syncDuctulatorToRoom(roomId: String) {
        val row = _uiState.value.summary?.roomResults?.firstOrNull { it.room.id == roomId } ?: return
        val friction = _uiState.value.activeProject?.targetFrictionRate ?: 0.08
        val height = _uiState.value.activeProject?.trunkHeightInches ?: 8
        updateDuctulator(
            cfm = row.supplyCfm,
            frictionRate = friction,
            rectHeightIn = height,
            isTrunk = false,
            linkedRoomId = roomId,
        )
        _uiState.update { it.copy(studioMode = StudioMode.DUCTULATOR, selectedRoomId = roomId) }
    }

    fun syncDuctulatorToMainTrunk() {
        val summary = _uiState.value.summary ?: return
        updateDuctulator(
            cfm = summary.totalSupplyCfm.coerceAtLeast(100),
            frictionRate = summary.project.targetFrictionRate,
            rectHeightIn = summary.project.trunkHeightInches,
            isTrunk = true,
            linkedRoomId = null,
        )
        _uiState.update { it.copy(studioMode = StudioMode.DUCTULATOR) }
    }

    fun setDialAdjustTarget(target: DialAdjustTarget) {
        _uiState.update { it.copy(ductulator = it.ductulator.copy(adjustTarget = target)) }
    }

    fun updateDuctulator(
        cfm: Int = _uiState.value.ductulator.cfm,
        frictionRate: Double = _uiState.value.ductulator.frictionRate,
        rectHeightIn: Int = _uiState.value.ductulator.rectangularHeightIn,
        isTrunk: Boolean = _uiState.value.ductulator.isTrunkMode,
        linkedRoomId: String? = _uiState.value.ductulator.linkedRoomId,
    ) {
        val safeCfm = cfm.coerceIn(50, 2_500)
        val safeFriction = (Math.round(frictionRate.coerceIn(0.04, 0.25) * 100.0) / 100.0)
        val safeHeight = rectHeightIn.coerceIn(4, 16)
        val result = ManualDEngine.sizeDuct(
            cfm = safeCfm,
            frictionRate = safeFriction,
            rectangularHeightIn = safeHeight,
            isTrunk = isTrunk,
        )
        _uiState.update {
            it.copy(
                ductulator = it.ductulator.copy(
                    cfm = safeCfm,
                    frictionRate = safeFriction,
                    rectangularHeightIn = safeHeight,
                    isTrunkMode = isTrunk,
                    linkedRoomId = linkedRoomId,
                    sizingResult = result,
                ),
            )
        }
    }

    fun openNewRoomEditor() {
        val active = _uiState.value.activeProject ?: return
        val existing = _uiState.value.summary?.roomResults.orEmpty()
        val index = existing.size
        val col = index % 2
        val row = index / 2
        val draft = RoomBlock(
            id = "room-${UUID.randomUUID().toString().take(8)}",
            projectId = active.id,
            name = "Zone ${index + 1}",
            floorAreaSqFt = 220.0,
            ceilingHeightFt = 9.0,
            exteriorWallAreaSqFt = 160.0,
            windowAreaSqFt = 32.0,
            canvasX = 40f + col * 290f,
            canvasY = 40f + row * 190f,
            sortOrder = index,
        )
        _uiState.update { it.copy(editingRoom = draft, isRoomEditorOpen = true) }
    }

    fun openEditRoomEditor(room: RoomBlock) {
        _uiState.update { it.copy(editingRoom = room, isRoomEditorOpen = true) }
    }

    fun dismissRoomEditor() {
        _uiState.update { it.copy(isRoomEditorOpen = false, editingRoom = null) }
    }

    fun saveRoom(room: RoomBlock) {
        viewModelScope.launch {
            repository.saveRoom(room)
            _uiState.update {
                it.copy(
                    isRoomEditorOpen = false,
                    editingRoom = null,
                    selectedRoomId = room.id,
                )
            }
            _snackbarMessages.tryEmit("Saved ${room.name}")
        }
    }

    fun deleteRoom(room: RoomBlock) {
        viewModelScope.launch {
            repository.deleteRoom(room.id)
            _uiState.update { it.copy(isRoomEditorOpen = false, editingRoom = null) }
            _snackbarMessages.tryEmit("Removed ${room.name}")
        }
    }

    fun openAiBlueprintSheet() {
        if (!_uiState.value.entitlement.isPro) {
            _uiState.update { it.copy(isPaywallOpen = true) }
            return
        }
        _uiState.update { it.copy(isAiSheetOpen = true, aiAnalysis = null) }
    }

    fun dismissAiBlueprintSheet() {
        _uiState.update { it.copy(isAiSheetOpen = false) }
    }

    fun analyzeBlueprintImage(uri: Uri?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiAnalyzing = true) }
            val result = aiBlueprintAnalyzer.analyzeImageUri(uri)
            _uiState.update { it.copy(isAiAnalyzing = false, aiAnalysis = result) }
        }
    }

    fun applyAiExtractedRooms() {
        val analysis = _uiState.value.aiAnalysis ?: return
        val active = _uiState.value.activeProject ?: return
        val baseIndex = _uiState.value.summary?.roomResults?.size ?: 0
        viewModelScope.launch {
            analysis.rooms.forEachIndexed { offset, spec ->
                val idx = baseIndex + offset
                val room = RoomBlock(
                    id = "room-${UUID.randomUUID().toString().take(8)}",
                    projectId = active.id,
                    name = spec.name,
                    floorAreaSqFt = spec.floorAreaSqFt,
                    ceilingHeightFt = spec.ceilingHeightFt,
                    exteriorWallAreaSqFt = spec.exteriorWallAreaSqFt,
                    wallRValue = spec.wallRValue,
                    ceilingRValue = spec.ceilingRValue,
                    windowAreaSqFt = spec.windowAreaSqFt,
                    windowShgc = spec.windowShgc,
                    primaryWindowOrientation = spec.orientation,
                    occupantCount = spec.occupantCount,
                    canvasX = 40f + (idx % 2) * 290f,
                    canvasY = 40f + (idx / 2) * 190f,
                    sortOrder = idx,
                )
                repository.saveRoom(room)
            }
            _uiState.update { it.copy(isAiSheetOpen = false, studioMode = StudioMode.FLOOR_STUDIO) }
            _snackbarMessages.tryEmit("Imported ${analysis.rooms.size} rooms from blueprint scan")
        }
    }

    fun exportCsvSchedule() {
        val summary = _uiState.value.summary ?: return
        viewModelScope.launch {
            runCatching {
                val uri = exportCoordinator.writeCsvFile(summary)
                exportCoordinator.launchShareUri(uri, "text/csv", "Share DuctFlow CSV Schedule")
            }.onSuccess {
                _snackbarMessages.tryEmit("CSV fabrication schedule ready")
            }.onFailure { err ->
                _snackbarMessages.tryEmit("CSV export failed: ${err.message}")
            }
        }
    }

    fun sharePlainTextSchedule() {
        val summary = _uiState.value.summary ?: return
        val text = ScheduleCodec.exportPlainText(summary)
        exportCoordinator.launchSharePlainText(text, "Share DuctFlow Load Summary")
    }

    fun exportPermitPdf() {
        if (!_uiState.value.entitlement.isPro) {
            _uiState.update { it.copy(isPaywallOpen = true) }
            return
        }
        val summary = _uiState.value.summary ?: return
        viewModelScope.launch {
            runCatching {
                val uri = exportCoordinator.writePermitPdfFile(summary)
                exportCoordinator.launchShareUri(
                    uri,
                    "application/pdf",
                    "Share DuctFlow Permit PDF Report",
                )
            }.onSuccess {
                _snackbarMessages.tryEmit("Permit PDF report generated")
            }.onFailure { err ->
                _snackbarMessages.tryEmit("PDF export failed: ${err.message}")
            }
        }
    }

    fun exportBackupJsonText(): String {
        val project = _uiState.value.activeProject
        val rooms = _uiState.value.summary?.roomResults?.map { it.room }.orEmpty()
        return ScheduleCodec.exportProjectJson(
            projects = listOfNotNull(project),
            rooms = rooms,
            exportedAtEpochMs = System.currentTimeMillis(),
        )
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            ScheduleCodec.importProjectJson(rawJson)
                .onSuccess { payload ->
                    repository.importBackup(payload.projects, payload.rooms)
                    _snackbarMessages.tryEmit(
                        "Imported ${payload.projects.size} project(s), ${payload.rooms.size} room(s)",
                    )
                }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(err.message ?: "Invalid JSON backup")
                }
        }
    }

    fun openPaywall() {
        _uiState.update { it.copy(isPaywallOpen = true) }
    }

    fun dismissPaywall() {
        _uiState.update { it.copy(isPaywallOpen = false) }
    }

    fun purchasePlan(
        activity: Activity?,
        productId: String,
    ) {
        if (activity == null) {
            _snackbarMessages.tryEmit("Billing unavailable without active window.")
            return
        }
        entitlementRepository.launchPurchaseFlow(activity, productId)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            entitlementRepository.setDebugProPreview(enabled)
            _snackbarMessages.tryEmit(
                if (enabled) "Pro Preview enabled" else "Switched back to Free tier",
            )
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(isSettingsOpen = true) }
    }

    fun dismissSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun openProjectArchive() {
        _uiState.update { it.copy(isProjectArchiveOpen = true) }
    }

    fun dismissProjectArchive() {
        _uiState.update { it.copy(isProjectArchiveOpen = false) }
    }

    fun selectProject(projectId: String) {
        viewModelScope.launch {
            preferencesRepository.setActiveProjectId(projectId)
            _uiState.update { it.copy(isProjectArchiveOpen = false) }
        }
    }

    fun createNewProject(
        name: String,
        address: String,
        zone: ClimateZonePreset,
    ) {
        if (!_uiState.value.entitlement.isPro && _uiState.value.projects.size >= 1) {
            _uiState.update { it.copy(isProjectArchiveOpen = false, isPaywallOpen = true) }
            return
        }
        viewModelScope.launch {
            repository.createProject(name, address, zone)
            _uiState.update { it.copy(isProjectArchiveOpen = false) }
            _snackbarMessages.tryEmit("Created $name")
        }
    }

    fun updateActiveProjectSettings(updated: HvacProject) {
        viewModelScope.launch {
            repository.saveProject(updated)
            _snackbarMessages.tryEmit("Updated climate & duct design parameters")
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _snackbarMessages.tryEmit("Deleted project")
        }
    }

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseDynamicColor(enabled) }
    }

    fun setMetricDisplay(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseMetricDisplay(enabled) }
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
                .onFailure { err -> _snackbarMessages.tryEmit(err.message ?: "Sign-in failed") }
        }
    }

    fun signOutCloud() {
        viewModelScope.launch { cloudSyncRepository.signOut() }
    }

    fun syncCloudNow() {
        if (!_uiState.value.entitlement.isPro) {
            _uiState.update { it.copy(isPaywallOpen = true) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepository.syncToCloud()
                .onSuccess { _snackbarMessages.tryEmit("Cloud backup synced") }
                .onFailure { err -> _snackbarMessages.tryEmit(err.message ?: "Cloud sync unavailable") }
        }
    }

    fun refreshEntitlementsOnResume() {
        entitlementRepository.refreshEntitlements()
    }

    private data class StudioSnapshot(
        val projects: List<HvacProject>,
        val active: HvacProject?,
        val rooms: List<RoomBlock>,
        val prefs: StudioPreferences,
    )

    companion object {
        const val ACTION_ADD_ROOM = "com.northfield.ductflow.action.ADD_ROOM"
        const val ACTION_DUCTULATOR = "com.northfield.ductflow.action.DUCTULATOR"

        fun provideFactory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DuctFlowViewModel(
                        repository = container.ductFlowRepository,
                        preferencesRepository = container.preferencesRepository,
                        entitlementRepository = container.entitlementRepository,
                        aiBlueprintAnalyzer = container.aiBlueprintAnalyzer,
                        cloudSyncRepository = container.cloudSyncRepository,
                        exportCoordinator = container.exportCoordinator,
                    ) as T
            }
    }
}
