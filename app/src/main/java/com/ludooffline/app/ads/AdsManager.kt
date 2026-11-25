package com.ludooffline.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.concurrent.TimeUnit

/**
 * Interstitials are considered only when a player leaves a completed-game screen.
 * Frequency cap: after 3 completed games, and no more than once per 5 minutes.
 * If an ad is not ready, the game transition continues immediately.
 */
class AdsManager(private val activity: Activity) {
    private val preferences = activity.getSharedPreferences("ad_frequency", Context.MODE_PRIVATE)
    private var interstitial: InterstitialAd? = null
    private var loading = false
    private var gamesSinceAd = preferences.getInt(KEY_GAMES, 0)
    private var lastAdShownAt = preferences.getLong(KEY_LAST_SHOWN, 0L)

    init {
        MobileAds.initialize(activity) {
            loadInterstitial()
        }
    }

    fun runAfterCompletedGame(continueToNextScreen: () -> Unit) {
        gamesSinceAd += 1
        preferences.edit().putInt(KEY_GAMES, gamesSinceAd).apply()

        val now = System.currentTimeMillis()
        val cooldownPassed = lastAdShownAt == 0L ||
            now - lastAdShownAt >= TimeUnit.MINUTES.toMillis(COOLDOWN_MINUTES)
        val shouldShow = gamesSinceAd >= GAMES_BETWEEN_ADS && cooldownPassed
        val readyAd = interstitial

        if (!shouldShow || readyAd == null) {
            if (shouldShow) loadInterstitial()
            continueToNextScreen()
            return
        }

        interstitial = null
        readyAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                recordAdShown()
                loadInterstitial()
                continueToNextScreen()
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                loadInterstitial()
                continueToNextScreen()
            }
        }
        readyAd.show(activity)
    }

    private fun recordAdShown() {
        gamesSinceAd = 0
        lastAdShownAt = System.currentTimeMillis()
        preferences.edit()
            .putInt(KEY_GAMES, gamesSinceAd)
            .putLong(KEY_LAST_SHOWN, lastAdShownAt)
            .apply()
    }

    private fun loadInterstitial() {
        val unitId = AdConfig.interstitialAdUnitId
        if (unitId.isBlank() || loading || interstitial != null) return
        loading = true
        InterstitialAd.load(
            activity,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loading = false
                    interstitial = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    interstitial = null
                }
            }
        )
    }

    companion object {
        private const val KEY_GAMES = "games_since_interstitial"
        private const val KEY_LAST_SHOWN = "last_interstitial_shown_at"
        private const val GAMES_BETWEEN_ADS = 3
        private const val COOLDOWN_MINUTES = 5L
    }
}
