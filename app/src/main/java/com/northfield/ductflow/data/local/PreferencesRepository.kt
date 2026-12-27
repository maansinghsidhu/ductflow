package com.northfield.ductflow.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

enum class ThemeModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class StudioPreferences(
    val activeProjectId: String? = null,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val useMetricDisplay: Boolean = false,
    val debugProPreview: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
)

private val Context.ductFlowDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ductflow_studio_prefs",
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_PROJECT_ID = stringPreferencesKey("active_project_id")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_METRIC_DISPLAY = booleanPreferencesKey("use_metric_display")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
    }

    val preferencesFlow: Flow<StudioPreferences> =
        context.ductFlowDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                StudioPreferences(
                    activeProjectId = prefs[Keys.ACTIVE_PROJECT_ID],
                    useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                    themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                        ThemeModePreference.entries.firstOrNull { it.name == raw }
                    } ?: ThemeModePreference.SYSTEM,
                    useMetricDisplay = prefs[Keys.USE_METRIC_DISPLAY] ?: false,
                    debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                    lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L,
                )
            }

    suspend fun getSnapshot(): StudioPreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setActiveProjectId(projectId: String) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.ACTIVE_PROJECT_ID] = projectId }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setUseMetricDisplay(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.USE_METRIC_DISPLAY] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setLastCloudSyncMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.ductFlowDataStore.edit { it[Keys.LAST_CLOUD_SYNC_MS] = epochMs }
        }
    }
}
