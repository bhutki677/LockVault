package com.lockvault.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivityMainBinding
import com.lockvault.app.databinding.ViewMenuItemBinding
import com.lockvault.app.util.LockUtil
import com.lockvault.app.util.Prefs

/**
 * Entry point / dashboard.
 *
 * On first launch it routes the user into SetupActivity (create a lock), and
 * whenever usage-access or overlay permission is missing it routes them into
 * PermissionsActivity. Once everything is configured this screen acts as a
 * home dashboard with quick links into the settings / select-apps / change /
 * about screens.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.setupBtn.setOnClickListener {
            startActivity(Intent(this, SetupActivity::class.java))
        }
        binding.permBtn.setOnClickListener {
            startActivity(Intent(this, PermissionsActivity::class.java))
        }
        binding.statusCard.setOnClickListener {
            if (Prefs.isSetup()) startActivity(Intent(this, SettingsActivity::class.java))
        }

        buildMenu()

        // Dispatch to the right first screen on launch.
        if (!Prefs.isSetup()) {
            startActivity(Intent(this, SetupActivity::class.java))
        } else if (!LockUtil.hasUsageAccess(this) || !LockUtil.hasOverlayPermission(this)) {
            startActivity(Intent(this, PermissionsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val setup = Prefs.isSetup()
        val enabled = Prefs.isEnabled()
        val count = Prefs.getLockedApps().size

        binding.statusTitle.text = getString(
            if (enabled) R.string.status_locked_on else R.string.status_locked_off
        )
        binding.statusSubtitle.text = getString(R.string.apps_locked_count, count)

        binding.setupBtn.visibility = if (setup) View.GONE else View.VISIBLE
        binding.permBanner.visibility =
            if (!LockUtil.hasUsageAccess(this) || !LockUtil.hasOverlayPermission(this))
                View.VISIBLE else View.GONE
        binding.menuContainer.visibility = if (setup) View.VISIBLE else View.GONE
    }

    /** Inflate the reusable menu rows into the dashboard. */
    private fun buildMenu() {
        addMenu(R.drawable.ic_settings, R.string.settings, R.string.master_switch_desc) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        addMenu(R.drawable.ic_apps, R.string.select_apps_title, R.string.select_apps) {
            startActivity(Intent(this, SelectAppsActivity::class.java))
        }
        addMenu(R.drawable.ic_lock, R.string.change_lock, R.string.lock_type_desc) {
            startActivity(Intent(this, ChangeLockActivity::class.java))
        }
        addMenu(R.drawable.ic_pro, R.string.pro_title, R.string.pro_entry_desc) {
            startActivity(Intent(this, UpgradeActivity::class.java))
        }
        addMenu(R.drawable.ic_about, R.string.about_developer, R.string.developer_handle) {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun addMenu(icon: Int, titleRes: Int, subtitleRes: Int, onClick: () -> Unit) {
        val item = ViewMenuItemBinding.inflate(layoutInflater)
        item.menuIcon.setImageResource(icon)
        item.menuTitle.setText(titleRes)
        item.menuSubtitle.setText(subtitleRes)
        item.root.setOnClickListener { onClick() }
        binding.menuContainer.addView(item.root)
    }
}
