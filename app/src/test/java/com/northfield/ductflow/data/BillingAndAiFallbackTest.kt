package com.northfield.ductflow.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.ductflow.data.ai.AiBlueprintAnalyzer
import com.northfield.ductflow.data.billing.AppTier
import com.northfield.ductflow.data.billing.PlayBillingEntitlementRepository
import com.northfield.ductflow.data.local.PreferencesRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    @Test
    fun aiAnalyzerReturnsDeterministicOfflinePreviewWhenFirebaseUnavailable() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val analyzer = AiBlueprintAnalyzer(context)
            val result = analyzer.analyzeImageUri(null)
            assertFalse(result.isLiveModel)
            assertEquals(3, result.rooms.size)
            assertTrue(result.rooms.all { it.floorAreaSqFt > 0.0 })
        }

    @Test
    fun entitlementDebugPreviewTogglesBetweenFreeAndPro() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val prefs = PreferencesRepository(context)
            val billing = PlayBillingEntitlementRepository(context, prefs)
            billing.initialize()

            assertEquals(AppTier.FREE, billing.state.value.tier)
            billing.setDebugProPreview(true)
            assertEquals(AppTier.PRO, billing.state.value.tier)
            assertTrue(billing.state.value.isPro)

            billing.setDebugProPreview(false)
            assertEquals(AppTier.FREE, billing.state.value.tier)
            assertFalse(billing.state.value.isPro)
        }
}
