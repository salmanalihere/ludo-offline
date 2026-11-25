package com.ludooffline.app.ads

import com.ludooffline.app.BuildConfig

/**
 * Debug builds always use Google's official test ad units.
 * Replace LIVE_INTERSTITIAL_AD_UNIT_ID after creating the Interstitial unit in AdMob.
 */
object AdConfig {
    const val LIVE_BANNER_AD_UNIT_ID = "ca-app-pub-4631046930249496/1812134796"
    const val LIVE_INTERSTITIAL_AD_UNIT_ID = ""

    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    val bannerAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else LIVE_BANNER_AD_UNIT_ID

    val interstitialAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_AD_UNIT_ID else LIVE_INTERSTITIAL_AD_UNIT_ID
}
