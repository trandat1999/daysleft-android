package com.datnuclear.daysleft.billing

import com.datnuclear.daysleft.BuildConfig

/**
 * RevenueCat public SDK key. This is a client key, not a secret.
 * Set revenuecat.public.sdk.key in local.properties. While the value still
 * contains REPLACE, purchases stay disconnected and the paywall explains that.
 */
object AppConfig {
    const val ENTITLEMENT_ID = "pro"
    const val MONTHLY_PRODUCT_ID = "com.datnuclear.daysleft.monthly"
    const val YEARLY_PRODUCT_ID = "com.datnuclear.daysleft.yearly"
    const val LIFETIME_PRODUCT_ID = "com.datnuclear.daysleft.lifetime"
    const val TERMS_URL = "https://example.com/daysleft/terms"
    const val PRIVACY_URL = "https://example.com/daysleft/privacy"

    val revenueCatPublicSdkKey: String = BuildConfig.REVENUECAT_PUBLIC_SDK_KEY

    val usesRevenueCat: Boolean
        get() = revenueCatPublicSdkKey.isNotBlank() && !revenueCatPublicSdkKey.contains("REPLACE")
}
