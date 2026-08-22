package com.lockvault.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivityPermissionsBinding
import com.lockvault.app.lock.LockService
import com.lockvault.app.util.LockUtil
import com.lockvault.app.util.Prefs

/**
 * Step-through permission grant screen: opens Usage Access and overlay
 * settings, then the user taps Continue once they're both granted.
 */
class PermissionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPermissionsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivityPermissionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.permUsageBtn.setOnClickListener {
            LockUtil.openUsageAccessSettings(this)
        }
        binding.permOverlayBtn.setOnClickListener {
            LockUtil.openOverlaySettings(this)
        }
        binding.permContinueBtn.setOnClickListener {
            val ready = LockUtil.hasUsageAccess(this) && LockUtil.hasOverlayPermission(this)
            if (ready) {
                if (Prefs.isEnabled()) {
                    startService(Intent(this, LockService::class.java))
                }
                Toast.makeText(this, R.string.permissions_granted, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, R.string.permissions_needed, Toast.LENGTH_LONG).show()
            }
        }
    }
}
