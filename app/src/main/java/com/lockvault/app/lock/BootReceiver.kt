package com.lockvault.app.lock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lockvault.app.util.Prefs

/**
 * Restarts the guardian service after a device reboot, but only if the user has
 * completed setup and has the locker enabled.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        Prefs.init(context)
        if (Prefs.isSetup() && Prefs.isEnabled()) {
            context.startForegroundService(Intent(context, LockService::class.java))
        }
    }
}
