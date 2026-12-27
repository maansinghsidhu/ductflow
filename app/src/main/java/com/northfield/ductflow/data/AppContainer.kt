package com.northfield.ductflow.data

import android.content.Context
import com.northfield.ductflow.data.ai.AiBlueprintAnalyzer
import com.northfield.ductflow.data.billing.EntitlementRepository
import com.northfield.ductflow.data.billing.PlayBillingEntitlementRepository
import com.northfield.ductflow.data.export.ExportCoordinator
import com.northfield.ductflow.data.local.DuctFlowDatabase
import com.northfield.ductflow.data.local.DuctFlowRepository
import com.northfield.ductflow.data.local.PreferencesRepository
import com.northfield.ductflow.data.sync.CloudSyncRepository

class AppContainer(context: Context) {
    val database: DuctFlowDatabase = DuctFlowDatabase.getInstance(context)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(context)
    val ductFlowRepository: DuctFlowRepository = DuctFlowRepository(
        context = context,
        dao = database.ductFlowDao(),
        preferences = preferencesRepository,
    )
    val entitlementRepository: EntitlementRepository = PlayBillingEntitlementRepository(
        context = context,
        preferencesRepository = preferencesRepository,
    )
    val aiBlueprintAnalyzer: AiBlueprintAnalyzer = AiBlueprintAnalyzer(context)
    val cloudSyncRepository: CloudSyncRepository = CloudSyncRepository(
        context = context,
        ductFlowRepository = ductFlowRepository,
        preferencesRepository = preferencesRepository,
    )
    val exportCoordinator: ExportCoordinator = ExportCoordinator(context)
}
