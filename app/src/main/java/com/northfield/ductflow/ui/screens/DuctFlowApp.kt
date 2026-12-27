package com.northfield.ductflow.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.ductflow.R
import com.northfield.ductflow.domain.ScheduleCodec
import com.northfield.ductflow.ui.DuctFlowUiState
import com.northfield.ductflow.ui.DuctFlowViewModel
import com.northfield.ductflow.ui.StudioMode
import com.northfield.ductflow.ui.components.TelemetryRibbon
import com.northfield.ductflow.ui.theme.DuctFlowTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DuctFlowApp(
    viewModel: DuctFlowViewModel,
    widthSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    val json = viewModel.exportBackupJsonText()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("JSON backup saved")
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("Backup failed: ${err.message}")
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val out = ByteArrayOutputStream()
                            val chunk = ByteArray(8192)
                            var totalRead = 0
                            while (true) {
                                val read = input.read(chunk)
                                if (read <= 0) break
                                totalRead += read
                                require(totalRead <= ScheduleCodec.MAX_IMPORT_JSON_BYTES) {
                                    "Import file exceeds 1 MB limit."
                                }
                                out.write(chunk, 0, read)
                            }
                            out.toString(Charsets.UTF_8.name())
                        }.orEmpty()
                    }
                }.onSuccess { rawJson ->
                    viewModel.importBackupJson(rawJson)
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(err.message ?: "Unable to read backup file")
                }
            }
        }
    }

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact

    DuctFlowTheme(
        themeMode = uiState.preferences.themeMode,
        useDynamicColor = uiState.preferences.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true }
                .windowInsetsPadding(WindowInsets.safeDrawing),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TelemetryRibbon(
                    summary = uiState.summary,
                    isPro = uiState.entitlement.isPro,
                    useMetric = uiState.preferences.useMetricDisplay,
                    onOpenProjectArchive = viewModel::openProjectArchive,
                    onOpenPaywall = viewModel::openPaywall,
                    onOpenSettings = viewModel::openSettings,
                )
            },
            bottomBar = {
                if (!useRail) {
                    StudioBottomBar(
                        activeMode = uiState.studioMode,
                        onSelectMode = viewModel::selectStudioMode,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    StudioSideRail(
                        activeMode = uiState.studioMode,
                        onSelectMode = viewModel::selectStudioMode,
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    StudioModeContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onExportJson = {
                            val slug = (uiState.activeProject?.name ?: "ductflow")
                                .lowercase()
                                .replace(Regex("[^a-z0-9]+"), "-")
                                .trim('-')
                            exportJsonLauncher.launch("$slug-backup.json")
                        },
                        onImportJson = {
                            importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                    )
                }
            }
        }

        if (uiState.isRoomEditorOpen && uiState.editingRoom != null) {
            RoomEditorSheet(
                initialRoom = uiState.editingRoom!!,
                onSave = viewModel::saveRoom,
                onDismiss = viewModel::dismissRoomEditor,
            )
        }

        if (uiState.isAiSheetOpen) {
            AiBlueprintSheet(
                isAnalyzing = uiState.isAiAnalyzing,
                analysis = uiState.aiAnalysis,
                onPickImage = { uri -> viewModel.analyzeBlueprintImage(uri) },
                onRunSampleScan = { viewModel.analyzeBlueprintImage(null) },
                onApplyExtractedRooms = viewModel::applyAiExtractedRooms,
                onDismiss = viewModel::dismissAiBlueprintSheet,
            )
        }

        if (uiState.isPaywallOpen) {
            ProPaywallSheet(
                entitlement = uiState.entitlement,
                onPurchasePlan = viewModel::purchasePlan,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleDebugPreview = viewModel::setDebugProPreview,
                onDismiss = viewModel::dismissPaywall,
            )
        }

        if (uiState.isSettingsOpen) {
            SettingsSyncSheet(
                activeProject = uiState.activeProject,
                preferences = uiState.preferences,
                entitlement = uiState.entitlement,
                cloudSync = uiState.cloudSync,
                onUpdateProject = viewModel::updateActiveProjectSettings,
                onThemeModeChanged = viewModel::setThemeMode,
                onDynamicColorChanged = viewModel::setDynamicColor,
                onMetricDisplayChanged = viewModel::setMetricDisplay,
                onDebugProPreviewChanged = viewModel::setDebugProPreview,
                onGoogleSignIn = viewModel::signInWithGoogle,
                onSignOut = viewModel::signOutCloud,
                onSyncNow = viewModel::syncCloudNow,
                onDismiss = viewModel::dismissSettings,
            )
        }

        if (uiState.isProjectArchiveOpen) {
            ProjectArchiveSheet(
                projects = uiState.projects,
                activeProjectId = uiState.activeProject?.id,
                isPro = uiState.entitlement.isPro,
                onSelectProject = viewModel::selectProject,
                onCreateProject = viewModel::createNewProject,
                onDeleteProject = viewModel::deleteProject,
                onDismiss = viewModel::dismissProjectArchive,
            )
        }
    }
}

@Composable
private fun StudioModeContent(
    uiState: DuctFlowUiState,
    viewModel: DuctFlowViewModel,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        when (uiState.studioMode) {
            StudioMode.FLOOR_STUDIO -> FloorStudioScreen(
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                summary = uiState.summary,
                selectedRoomId = uiState.selectedRoomId,
                onRetry = viewModel::retryBootstrap,
                onSelectRoom = viewModel::selectRoom,
                onAddRoom = viewModel::openNewRoomEditor,
                onOpenAiScan = viewModel::openAiBlueprintSheet,
                onEditRoom = viewModel::openEditRoomEditor,
                onDeleteRoom = viewModel::deleteRoom,
                onOpenRoomInDuctulator = viewModel::syncDuctulatorToRoom,
            )
            StudioMode.DUCTULATOR -> DuctulatorScreen(
                state = uiState.ductulator,
                summary = uiState.summary,
                onSelectAdjustTarget = viewModel::setDialAdjustTarget,
                onCfmChanged = { cfm -> viewModel.updateDuctulator(cfm = cfm) },
                onFrictionChanged = { friction -> viewModel.updateDuctulator(frictionRate = friction) },
                onRectHeightChanged = { height -> viewModel.updateDuctulator(rectHeightIn = height) },
                onTrunkModeChanged = { isTrunk -> viewModel.updateDuctulator(isTrunk = isTrunk) },
                onSyncToRoom = viewModel::syncDuctulatorToRoom,
                onSyncToTrunk = viewModel::syncDuctulatorToMainTrunk,
            )
            StudioMode.SCHEDULE -> ScheduleExportScreen(
                summary = uiState.summary,
                isPro = uiState.entitlement.isPro,
                onExportCsv = viewModel::exportCsvSchedule,
                onShareText = viewModel::sharePlainTextSchedule,
                onExportPdf = viewModel::exportPermitPdf,
                onExportJsonBackup = onExportJson,
                onImportJsonBackup = onImportJson,
                onOpenPaywall = viewModel::openPaywall,
            )
        }
    }
}

@Composable
private fun StudioBottomBar(
    activeMode: StudioMode,
    onSelectMode: (StudioMode) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeMode == StudioMode.FLOOR_STUDIO,
            onClick = { onSelectMode(StudioMode.FLOOR_STUDIO) },
            icon = { Icon(Icons.Outlined.GridView, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_floor)) },
            modifier = Modifier.testTag("mode_floor_studio"),
        )
        NavigationBarItem(
            selected = activeMode == StudioMode.DUCTULATOR,
            onClick = { onSelectMode(StudioMode.DUCTULATOR) },
            icon = { Icon(Icons.Outlined.Speed, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_ductulator)) },
            modifier = Modifier.testTag("mode_ductulator"),
        )
        NavigationBarItem(
            selected = activeMode == StudioMode.SCHEDULE,
            onClick = { onSelectMode(StudioMode.SCHEDULE) },
            icon = { Icon(Icons.AutoMirrored.Outlined.ListAlt, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_schedule)) },
            modifier = Modifier.testTag("mode_schedule"),
        )
    }
}

@Composable
private fun StudioSideRail(
    activeMode: StudioMode,
    onSelectMode: (StudioMode) -> Unit,
) {
    NavigationRail {
        NavigationRailItem(
            selected = activeMode == StudioMode.FLOOR_STUDIO,
            onClick = { onSelectMode(StudioMode.FLOOR_STUDIO) },
            icon = { Icon(Icons.Outlined.GridView, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_floor)) },
            modifier = Modifier.testTag("mode_floor_studio"),
        )
        NavigationRailItem(
            selected = activeMode == StudioMode.DUCTULATOR,
            onClick = { onSelectMode(StudioMode.DUCTULATOR) },
            icon = { Icon(Icons.Outlined.Speed, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_ductulator)) },
            modifier = Modifier.testTag("mode_ductulator"),
        )
        NavigationRailItem(
            selected = activeMode == StudioMode.SCHEDULE,
            onClick = { onSelectMode(StudioMode.SCHEDULE) },
            icon = { Icon(Icons.AutoMirrored.Outlined.ListAlt, contentDescription = null) },
            label = { Text(stringResource(R.string.studio_mode_schedule)) },
            modifier = Modifier.testTag("mode_schedule"),
        )
    }
}
