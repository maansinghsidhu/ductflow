package com.northfield.ductflow.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.ductflow.data.ai.AiBlueprintAnalyzer
import com.northfield.ductflow.data.billing.AppTier
import com.northfield.ductflow.data.billing.EntitlementRepository
import com.northfield.ductflow.data.billing.EntitlementState
import com.northfield.ductflow.data.export.ExportCoordinator
import com.northfield.ductflow.data.local.DuctFlowDatabase
import com.northfield.ductflow.data.local.DuctFlowRepository
import com.northfield.ductflow.data.local.PreferencesRepository
import com.northfield.ductflow.data.local.ThemeModePreference
import com.northfield.ductflow.data.sync.CloudSyncRepository
import com.northfield.ductflow.ui.screens.DuctFlowApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class DuctFlowUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DuctFlowDatabase
    private lateinit var viewModel: DuctFlowViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DuctFlowDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefs = PreferencesRepository(context)
        val repo = DuctFlowRepository(context, db.ductFlowDao(), prefs, enableWidgetSync = false)
        val fakeEntitlement = FakeEntitlementRepository()
        val ai = AiBlueprintAnalyzer(context)
        val cloud = CloudSyncRepository(context, repo, prefs)
        val export = ExportCoordinator(context)
        viewModel = DuctFlowViewModel(repo, prefs, fakeEntitlement, ai, cloud, export)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun floorStudioAddsRoomAndUpdatesDuctulatorAndSchedule() {
        composeRule.setContent {
            DuctFlowApp(viewModel = viewModel)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.summary != null
        }

        composeRule.onNodeWithTag("floor_zone_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("floor_studio_list").performScrollToNode(hasText("Great Room"))
        composeRule.onNodeWithText("Great Room").assertIsDisplayed()

        // Add a new room via RoomEditorSheet
        composeRule.onNodeWithTag("floor_studio_list").performScrollToNode(hasTestTag("add_room_button"))
        composeRule.onNodeWithTag("add_room_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_name_input").assertIsDisplayed()
        composeRule.onNodeWithTag("room_name_input").performTextReplacement("Studio Loft")
        composeRule.onNodeWithTag("room_area_input").performTextReplacement("340")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_save_button")
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        val deadlineMs = System.currentTimeMillis() + 10_000L
        while (System.currentTimeMillis() < deadlineMs) {
            composeRule.waitForIdle()
            val rooms = viewModel.uiState.value.summary?.roomResults.orEmpty()
            if (rooms.any { it.room.name == "Studio Loft" }) break
            Thread.sleep(50L)
        }
        val stateAfterSave = viewModel.uiState.value
        val roomNames = stateAfterSave.summary?.roomResults?.map { it.room.name }.orEmpty()
        assertTrue(
            "Expected Studio Loft in rooms=$roomNames " +
                "(editorOpen=${stateAfterSave.isRoomEditorOpen}, err=${stateAfterSave.errorMessage})",
            roomNames.contains("Studio Loft"),
        )
        composeRule.onNodeWithTag("floor_studio_list").performScrollToNode(hasText("Studio Loft"))
        composeRule.onNodeWithText("Studio Loft").assertIsDisplayed()

        // Switch to Ductulator Dial and test 1000 CFM preset
        composeRule.onNodeWithTag("mode_ductulator").performClick()
        composeRule.onNodeWithTag("ductulator_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("cfm_preset_1000").performClick()
        composeRule.onNodeWithTag("dial_round_size").assertIsDisplayed()

        // Switch to Schedule & Export
        composeRule.onNodeWithTag("mode_schedule").performClick()
        composeRule.onNodeWithTag("export_csv_button").assertIsDisplayed()
        composeRule.onNodeWithTag("export_pdf_button").assertIsDisplayed()
    }

    @Test
    fun darkThemeAndLargeFontScaleRenderCleanly() {
        viewModel.setThemeMode(ThemeModePreference.DARK)
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = 2.0f,
                    fontScale = 1.5f,
                ),
            ) {
                DuctFlowApp(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.summary != null
        }
        composeRule.onNodeWithTag("telemetry_cooling").assertIsDisplayed()
        composeRule.onNodeWithTag("floor_studio_list").performScrollToNode(hasTestTag("add_room_button"))
        composeRule.onNodeWithTag("add_room_button").assertIsDisplayed()
    }

    private class FakeEntitlementRepository : EntitlementRepository {
        private val _state = MutableStateFlow(EntitlementState())
        override val state: StateFlow<EntitlementState> = _state.asStateFlow()

        override fun initialize() = Unit

        override fun refreshEntitlements() = Unit

        override fun restorePurchases() = Unit

        override fun launchPurchaseFlow(
            activity: android.app.Activity,
            productId: String,
        ) = Unit

        override suspend fun setDebugProPreview(enabled: Boolean) {
            _state.value = _state.value.copy(
                tier = if (enabled) AppTier.PRO else AppTier.FREE,
                isPro = enabled,
                isDebugPreviewEnabled = enabled,
            )
        }
    }
}
