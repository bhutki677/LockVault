package com.lockvault.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivitySettingsBinding
import com.lockvault.app.lock.AdManager
import com.lockvault.app.lock.LockService
import com.lockvault.app.util.LockUtil
import com.lockvault.app.util.Prefs

/**
 * The main settings screen: master enable switch, auto-lock delay, links into
 * select-apps / change-lock / permissions / about, and a full reset.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.masterSwitch.isChecked = Prefs.isEnabled()
        binding.masterSwitch.setOnCheckedChangeListener { _, checked ->
            Prefs.setEnabled(checked)
            if (checked) {
                startService(Intent(this, LockService::class.java))
            } else {
                stopService(Intent(this, LockService::class.java))
            }
            refreshPermissionStatus()
        }

        // Auto-lock delay
        val delay = Prefs.autolockDelay()
        binding.autoImmediate.isChecked = delay <= 0
        binding.auto5s.isChecked = delay == 5
        binding.auto15s.isChecked = delay == 15
        binding.auto30s.isChecked = delay == 30
        binding.autoLockGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.autoImmediate -> Prefs.setAutolockDelay(0)
                R.id.auto5s -> Prefs.setAutolockDelay(5)
                R.id.auto15s -> Prefs.setAutolockDelay(15)
                R.id.auto30s -> Prefs.setAutolockDelay(30)
            }
        }

        binding.changeLockCard.setOnClickListener {
            startActivity(Intent(this, ChangeLockActivity::class.java))
        }

        binding.grantUsageBtn.setOnClickListener {
            LockUtil.openUsageAccessSettings(this)
        }
        binding.grantOverlayBtn.setOnClickListener {
            LockUtil.openOverlaySettings(this)
        }

        binding.proCard.setOnClickListener {
            startActivity(Intent(this, UpgradeActivity::class.java))
        }

        binding.resetBtn.setOnClickListener { confirmReset() }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionStatus()
        refreshProUi()
    }

    /** Reflect Free/Pro state in the Pro row and ad banner. */
    private fun refreshProUi() {
        val pro = Prefs.isPro()
        binding.proTitle.setText(if (pro) R.string.pro_title else R.string.upgrade_to_pro)
        binding.proStatus.setText(if (pro) R.string.pro_status_active else R.string.pro_status_free)
        // Free tier is ad-supported; Pro is ad-free.
        AdManager.maybeShowBanner(binding.adBanner)
    }

    private fun refreshPermissionStatus() {
        val granted = getString(R.string.permissions_granted)
        binding.usageStatus.text = getString(R.string.permissions_usage_title) +
            if (LockUtil.hasUsageAccess(this)) " · $granted" else ""
        binding.overlayStatus.text = getString(R.string.permissions_overlay_title) +
            if (LockUtil.hasOverlayPermission(this)) " · $granted" else ""
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle(R.string.reset_confirm_title)
            .setMessage(R.string.reset_confirm_msg)
            .setPositiveButton(R.string.reset_yes) { _, _ ->
                Prefs.reset()
                stopService(Intent(this, LockService::class.java))
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
