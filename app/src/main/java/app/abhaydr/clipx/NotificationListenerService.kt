package app.abhaydr.clipx

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService

class NotificationListenerService : NotificationListenerService() {
    private val handler = Handler(Looper.getMainLooper())
    private val screenReceiver = ScreenReceiver()
    private var pendingCleanRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        registerReceiver(screenReceiver, filter)
    }

    override fun onDestroy() {
        cancelPendingClean()
        runCatching { unregisterReceiver(screenReceiver) }
        super.onDestroy()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            migrateNotificationFilter(0, null)
        }
    }

    private fun scheduleClean(context: Context) {
        cancelPendingClean()
        val delayMillis = ClipXPreferences(context).autoCleanDelay.seconds * 1000L
        if (delayMillis <= 0L) {
            Utils(context).clean(showToast = false, triggerHaptic = false)
            return
        }
        val runnable = Runnable {
            Utils(context).clean(showToast = false, triggerHaptic = false)
            pendingCleanRunnable = null
        }
        pendingCleanRunnable = runnable
        handler.postDelayed(runnable, delayMillis)
    }

    private fun cancelPendingClean() {
        pendingCleanRunnable?.let { handler.removeCallbacks(it) }
        pendingCleanRunnable = null
    }

    private inner class ScreenReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val ctx = context ?: return
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> scheduleClean(ctx)
                Intent.ACTION_SCREEN_ON -> cancelPendingClean()
            }
        }
    }
}
