package com.lockvault.app.lock

import android.view.View
import com.lockvault.app.util.Prefs

/**
 * Thin ad-integration point for the Free tier.
 *
 * The free tier is ad-supported; Pro removes ads. This class keeps the rest of
 * the app decoupled from the AdMob SDK, so real AdMob can be attached later
 * WITHOUT touching gating logic or every screen.
 *
 * REAL INTEGRATION (TODO — requires the owner's AdMob account):
 *  - Add the `play-services-ads` dependency in app/build.gradle.kts.
 *  - Initialise once with the AdMob app ID (typically in Application.onCreate):
 *        MobileAds.initialize(context, "ca-app-pub-.../...APP_ID")
 *  - In [maybeShowBanner], create/inflate an AdView, set the ad unit
 *        (bannerAdUnitId = "ca-app-pub-.../...AD_UNIT"), and call adView.loadAd(...).
 *  - The AdMob app ID and banner ad unit come from the owner's AdMob console;
 *        wire them through BuildConfig / an env/secrets mechanism later.
 */
object AdManager {

    /** Ads show only on the Free tier. Pro users get an ad-free experience. */
    fun shouldShowAds(): Boolean = !Prefs.isPro()

    /**
     * Shows the banner [container] when the user is on the Free tier, and hides
     * it for Pro users. Right now it only toggles visibility of a placeholder
     * view. TODO: attach a real AdView here (see class docs).
     */
    fun maybeShowBanner(container: View) {
        if (shouldShowAds()) {
            container.visibility = View.VISIBLE
            // TODO: inflate AdView into `container` and loadAd(bannerAdUnitId).
        } else {
            container.visibility = View.GONE
        }
    }
}
