package com.lockvault.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.billing.BillingManager
import com.lockvault.app.databinding.ActivityUpgradeBinding
import com.lockvault.app.util.Prefs

/**
 * The LockVault Pro upgrade screen.
 *
 * Shows the value of Pro and a "Get Pro" button. The button is wired through
 * [BillingManager] which — for now — records the purchase locally via
 * Prefs.setPro(true) as a simulation (real Google Play Billing hooks in later).
 * If the user already owns Pro, the screen shows the "You're Pro" state.
 */
class UpgradeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUpgradeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)
        BillingManager.initialize(this)

        binding = ActivityUpgradeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener { finish() }

        binding.getProBtn.setOnClickListener {
            // Simulation today — flips Prefs.isPro() to true via BillingManager.
            BillingManager.purchasePro(this)
            refresh()
        }

        binding.restoreBtn.setOnClickListener {
            BillingManager.restorePurchases(this)
            refresh()
        }

        refresh()
    }

    /** Toggle between the purchase (Free) and "You're Pro" states. */
    private fun refresh() {
        val pro = Prefs.isPro()
        binding.purchaseSection.visibility = if (pro) View.GONE else View.VISIBLE
        binding.proStateLayout.visibility = if (pro) View.VISIBLE else View.GONE
    }
}
