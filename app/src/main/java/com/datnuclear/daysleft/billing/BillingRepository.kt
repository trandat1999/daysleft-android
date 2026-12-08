package com.datnuclear.daysleft.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.datnuclear.daysleft.data.EventChangeSink
import com.datnuclear.daysleft.data.SettingsStore
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.PurchasesTransactionException
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitOfferings
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitRestore
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.models.StoreTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class PurchaseOutcome(val success: Boolean, val cancelled: Boolean, val message: String?)

@Singleton
class BillingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsStore,
    private val changes: EventChangeSink,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val isConfigured: Boolean get() = AppConfig.usesRevenueCat

    fun start() {
        if (!isConfigured || Purchases.isConfigured) return
        Purchases.logLevel = if (com.datnuclear.daysleft.BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.INFO
        Purchases.configure(PurchasesConfiguration.Builder(context, AppConfig.revenueCatPublicSdkKey).build())
        Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { info ->
            scope.launch { apply(info) }
        }
        scope.launch { refreshCustomer() }
    }

    suspend fun offerings(): Offerings? {
        if (!isConfigured) return null
        return try {
            Purchases.sharedInstance.awaitOfferings()
        } catch (error: Exception) {
            Log.w(TAG, "Offerings failed", error)
            null
        }
    }

    suspend fun purchase(activity: Activity, pack: Package): PurchaseOutcome {
        if (!isConfigured) return PurchaseOutcome(false, false, "Purchases are not configured.")
        return try {
            val result = Purchases.sharedInstance.awaitPurchase(
                com.revenuecat.purchases.PurchaseParams.Builder(activity, pack).build(),
            )
            apply(result.customerInfo)
            PurchaseOutcome(true, false, null)
        } catch (error: PurchasesTransactionException) {
            PurchaseOutcome(false, error.userCancelled, if (error.userCancelled) null else error.message)
        } catch (error: Exception) {
            PurchaseOutcome(false, false, error.message)
        }
    }

    suspend fun restore(): PurchaseOutcome {
        if (!isConfigured) return PurchaseOutcome(false, false, "Purchases are not configured.")
        return try {
            val info = Purchases.sharedInstance.awaitRestore()
            apply(info)
            val active = info.entitlements[AppConfig.ENTITLEMENT_ID]?.isActive == true
            PurchaseOutcome(active, false, if (active) null else "No active Pro purchase was found.")
        } catch (error: Exception) {
            PurchaseOutcome(false, false, error.message)
        }
    }

    suspend fun refreshCustomer() {
        if (!isConfigured) return
        try {
            apply(Purchases.sharedInstance.awaitCustomerInfo())
        } catch (error: Exception) {
            Log.w(TAG, "Customer info failed", error)
        }
    }

    private suspend fun apply(info: CustomerInfo) {
        val pro = info.entitlements[AppConfig.ENTITLEMENT_ID]?.isActive == true
        settings.setStorePro(pro)
        changes.onEventsChanged()
    }

    @Suppress("unused")
    private fun unusedErrorShape(error: PurchasesError, transaction: StoreTransaction?) = error to transaction

    companion object {
        private const val TAG = "DaysLeftBilling"
    }
}
