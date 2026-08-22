package com.lockvault.app.lock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lockvault.app.MainActivity
import com.lockvault.app.R
import com.lockvault.app.util.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The core guardian service.
 *
 * It runs in the foreground (with a persistent notification so Android keeps it
 * alive), polls the top/focused app via UsageStatsManager on a coroutine loop,
 * and when a protected app is brought to the foreground it paints the lock
 * overlay over it. An app stays unlocked only while it remains the active app;
 * switching away re-locks it (with a small grace equal to Prefs.autolockDelay()).
 */
class LockService : Service() {

    companion object {
        private const val CHANNEL_ID = "lockvault_service"
        private const val NOTIFICATION_ID = 1
        private const val POLL_MS = 600L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var overlay: LockOverlay? = null

    // session = which app is currently allowed; recentlyUnlocked = grace map
    // pkg -> expiry epoch ms (so returning within autolockDelay stays unlocked)
    private var sessionPkg: String? = null
    private val recentlyUnlocked = HashMap<String, Long>()

    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Prefs.init(this)
        startForeground(NOTIFICATION_ID, buildNotification())
        scope.launch {
            while (isActive) {
                try {
                    handleForeground(currentForeground())
                } catch (_: Exception) {
                    // never let a single bad tick kill the loop
                }
                delay(POLL_MS)
            }
        }
        return START_STICKY
    }

    private fun handleForeground(fg: String?) {
        if (fg == null) {
            hideOverlay()
            return
        }
        if (fg == packageName) {
            // Our own lock screen / UI is in front — never lock ourselves.
            return
        }

        val now = System.currentTimeMillis()
        val allowed =
            sessionPkg == fg || (recentlyUnlocked[fg] ?: 0L) > now

        if (allowed) {
            sessionPkg = fg
            hideOverlay()
            return
        }

        val shouldLock = Prefs.isSetup() && Prefs.isEnabled() && fg in Prefs.getLockedApps()
        if (shouldLock) {
            if (overlay == null) {
                showOverlay(fg)
            }
            // else: an overlay is already up; leave it until dismissed
        } else {
            hideOverlay()
        }
    }

    private fun showOverlay(pkg: String) {
        overlay = LockOverlay(this) { unlocked ->
            val delayMs = Prefs.autolockDelay().coerceAtLeast(1) * 1000L
            recentlyUnlocked[unlocked] = System.currentTimeMillis() + delayMs
            sessionPkg = unlocked
            overlay = null // LockOverlay removes itself; clear our reference
        }.also { it.show(pkg) }
    }

    private fun hideOverlay() {
        overlay?.hide()
        overlay = null
    }

    /** Top-most (focused) app package, ignoring our own process. */
    private fun currentForeground(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null
        val end = System.currentTimeMillis()
        val begin = end - 1000
        val events = usm.queryEvents(begin, end)
        val event = UsageEvents.Event()
        var top: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val type = event.eventType
            if (type == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                type == UsageEvents.Event.ACTIVITY_RESUMED
            ) {
                if (event.packageName != packageName) {
                    top = event.packageName
                }
            }
        }
        return top
    }

    private fun buildNotification(): Notification {
        createChannel()
        val contentIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val text = getString(R.string.notification_text, Prefs.getLockedApps().size)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = getString(R.string.notification_channel_desc)
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        hideOverlay()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
