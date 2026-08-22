package com.lockvault.app.billing

import android.app.Activity
import android.content.Context
import com.lockvault.app.util.Prefs

/**
 * Billing integration point for the LockVault Pro one-time purchase.
 *
 * Today this SIMULATES a purchase: [purchasePro] simply flips [Prefs.setPro]
 * to true. This lets the whole Free/Pro gating framework (app limits, banners,
 * ad removal, UI) be built and verified end-to-end without any Google account.
 *
 * REAL INTEGRATION (TODO — requires the owner's Play Console, with the app
 * published and a product configured):
 *  - Add the billing dependency to app/build.gradle.kts:
 *        implementation("com.android.billingclient:billing:7.x.x")
 *  - [initialize]: create a BillingClient and call
 *        BillingClient.newBuilder(context).setListener(listener).enablePendingPurchases().build()
 *        then billingClient.startConnection(...).
 *  - [purchasePro]: for a one-time pro product, launch the billing flow with
 *        BillingFlowParams.newBuilder().setProductDetails(productDetails).build()
 *        via billingClient.launchBillingFlow(activity, params). In the purchase
 *        updated listener, handle PURCHASED → acknowledgePurchase(...) → and
 *        call Prefs.setPro(true) on success.
 *  - [restorePurchases]: queryPurchasesAsync(QueryProductDetailsParams...) for
 *        the pro product and, if owned, call Prefs.setPro(true).
 *  - The product id used here, [PRODUCT_ID], must match the console product
 *        (e.g. "lockvault_pro"). The real billing dependency/product are added
 *        once the owner provides Play Console setup.
 */
object BillingManager {

    /** Play Console product id for the Pro upgrade. */
    const val PRODUCT_ID = "lockvault_pro"

    /** Initialize billing. Today only ensures Prefs are ready; real BillingClient
     *  connection + purchase-updated listener attach here later (see class docs). */
    fun initialize(context: Context) {
        Prefs.init(context.applicationContext)
        // TODO: build + startConnection(BillingClient), register purchase listener.
    }

    /**
     * Begin the Pro purchase flow. Currently SIMULATED: marks the user as Pro
     * immediately. When real billing is wired up, this triggers the Google Play
     * billing flow instead (see class docs for launchBillingFlow placement).
     */
    fun purchasePro(activity: Activity) {
        Prefs.init(activity.applicationContext)
        // TODO: launch real billing flow here (BillingFlowParams + launchBillingFlow).
        //       Only set Pro upon a confirmed, acknowledged PURCHASED state.
        Prefs.setPro(true) // SIMULATION — remove/replace when real billing lands.
    }

    /**
     * Restore a previously-purchased Pro entitlement (e.g. after reinstall).
     * Today it only re-reads local state. TODO: query Play for the product and
     * call Prefs.setPro(true) if owned.
     */
    fun restorePurchases(context: Context) {
        Prefs.init(context.applicationContext)
        // TODO: billingClient.queryPurchasesAsync(...) → if owned, Prefs.setPro(true).
    }
}
