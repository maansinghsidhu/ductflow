package com.northfield.ductflow.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.ductflow.BuildConfig
import com.northfield.ductflow.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

data class ProPlanOption(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val formattedPrice: String,
    val billingPeriodLabel: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val isPro: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isDebugPreviewEnabled: Boolean = false,
    val isPlayConnected: Boolean = false,
    val activeProductId: String? = null,
    val statusMessage: String? = null,
    val plans: List<ProPlanOption> = defaultPlanOptions(),
)

fun defaultPlanOptions(): List<ProPlanOption> =
    listOf(
        ProPlanOption(
            productId = PlayBillingIds.PRO_YEARLY,
            title = "Pro Annual",
            fallbackPrice = "$49.99 / yr",
            formattedPrice = "$49.99 / yr",
            billingPeriodLabel = "Save 40% · Best Value",
            isSubscription = true,
            isBestValue = true,
        ),
        ProPlanOption(
            productId = PlayBillingIds.PRO_MONTHLY,
            title = "Pro Monthly",
            fallbackPrice = "$6.99 / mo",
            formattedPrice = "$6.99 / mo",
            billingPeriodLabel = "Cancel anytime",
            isSubscription = true,
        ),
        ProPlanOption(
            productId = PlayBillingIds.PRO_LIFETIME,
            title = "Lifetime Studio",
            fallbackPrice = "$79.99",
            formattedPrice = "$79.99",
            billingPeriodLabel = "One-time purchase",
            isSubscription = false,
        ),
    )

object PlayBillingIds {
    const val PRO_MONTHLY = "ductflow_pro_monthly"
    const val PRO_YEARLY = "ductflow_pro_yearly"
    const val PRO_LIFETIME = "ductflow_pro_lifetime"
}

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>

    fun initialize()

    fun refreshEntitlements()

    fun restorePurchases()

    fun launchPurchaseFlow(
        activity: Activity,
        productId: String,
    )

    suspend fun setDebugProPreview(enabled: Boolean)
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
) : EntitlementRepository, PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var hasPlayEntitlement = false
    private var hasPendingPlayPurchase = false
    private var activePlayProductId: String? = null
    private var isDebugPreview = false

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    override fun initialize() {
        scope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                isDebugPreview = BuildConfig.DEBUG && prefs.debugProPreview
                recomputeEntitlement()
            }
        }
        connectIfNeeded()
    }

    override fun refreshEntitlements() {
        if (billingClient.isReady) {
            queryProductDetails()
            queryActivePurchases()
        } else {
            connectIfNeeded()
        }
    }

    override fun restorePurchases() {
        if (billingClient.isReady) {
            queryActivePurchases(userInitiated = true)
        } else {
            _state.update { it.copy(statusMessage = "Connecting to Google Play Billing…") }
            connectIfNeeded()
        }
    }

    override fun launchPurchaseFlow(
        activity: Activity,
        productId: String,
    ) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            val offlineMsg = if (BuildConfig.DEBUG) {
                "Google Play store catalog unavailable offline. " +
                    "Use Debug Pro Preview in Settings to test Pro features."
            } else {
                "Google Play store catalog unavailable offline. Connect to verify or restore purchases."
            }
            _state.update { it.copy(statusMessage = offlineMsg) }
            connectIfNeeded()
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active subscription offer available.") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = "Purchase could not start (${result.debugMessage}).")
            }
        }
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        preferencesRepository.setDebugProPreview(enabled)
        isDebugPreview = enabled
        recomputeEntitlement()
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> handlePurchases(purchases.orEmpty(), userInitiated = true)
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActivePurchases(userInitiated = true)
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing status: ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun connectIfNeeded() {
        if (billingClient.isReady) return
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        val ready = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update { it.copy(isPlayConnected = ready) }
                        if (ready) {
                            queryProductDetails()
                            queryActivePurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isPlayConnected = false) }
                    }
                },
            )
        }
    }

    private fun queryProductDetails() {
        val subProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PlayBillingIds.PRO_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PlayBillingIds.PRO_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )
        val inAppProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PlayBillingIds.PRO_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subProducts).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                updatePlanPrices()
            }
        }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                updatePlanPrices()
            }
        }
    }

    private fun updatePlanPrices() {
        val updated = defaultPlanOptions().map { plan ->
            val details = productDetailsMap[plan.productId] ?: return@map plan
            val livePrice = if (plan.isSubscription) {
                val phases = details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                (phases?.lastOrNull { it.priceAmountMicros > 0L } ?: phases?.lastOrNull())
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (!livePrice.isNullOrBlank()) {
                plan.copy(formattedPrice = livePrice)
            } else {
                plan
            }
        }
        _state.update { it.copy(plans = updated) }
    }

    private fun queryActivePurchases(userInitiated: Boolean = false) {
        val collected = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inAppPurchases)
                }
                handlePurchases(collected, userInitiated)
            }
        }
    }

    private fun handlePurchases(
        purchases: List<Purchase>,
        userInitiated: Boolean,
    ) {
        var entitled = false
        var pending = false
        var ownedProductId: String? = null

        for (purchase in purchases) {
            val matchesPro = purchase.products.any {
                it == PlayBillingIds.PRO_MONTHLY ||
                    it == PlayBillingIds.PRO_YEARLY ||
                    it == PlayBillingIds.PRO_LIFETIME
            }
            if (!matchesPro) continue

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    entitled = true
                    ownedProductId = purchase.products.firstOrNull()
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }

        hasPlayEntitlement = entitled
        hasPendingPlayPurchase = pending
        activePlayProductId = ownedProductId
        recomputeEntitlement()

        if (userInitiated) {
            val message = when {
                entitled -> "DuctFlow Pro entitlement active."
                pending -> "Purchase pending confirmation from Google Play."
                else -> "No active Play purchases found for this account."
            }
            _state.update { it.copy(statusMessage = message) }
        }
    }

    private fun recomputeEntitlement() {
        val activeDebugPreview = BuildConfig.DEBUG && isDebugPreview
        val isPro = hasPlayEntitlement || activeDebugPreview
        _state.update {
            it.copy(
                tier = if (isPro) AppTier.PRO else AppTier.FREE,
                isPro = isPro,
                isPendingPurchase = hasPendingPlayPurchase,
                isDebugPreviewEnabled = activeDebugPreview,
                activeProductId = activePlayProductId ?: if (activeDebugPreview) "debug_preview" else null,
            )
        }
    }
}
