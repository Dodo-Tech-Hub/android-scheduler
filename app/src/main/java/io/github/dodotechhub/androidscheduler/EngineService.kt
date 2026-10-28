package io.github.dodotechhub.androidscheduler

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import io.github.dodotechhub.androidscheduler.engine.Macro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Runs while at least one macro is enabled; keeps triggers armed and shows an enabled-count notification. */
class EngineService : Service() {
    private val scope = CoroutineScope(Dispatchers.Main.immediate + Job())
    private var collector: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = app
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Engine", NotificationManager.IMPORTANCE_LOW))
        // Must call startForeground promptly after startForegroundService.
        startForeground(NOTIFICATION_ID, notification(app.repo.macros.value.count { it.enabled }))
        collector?.cancel() // onStartCommand runs on every start call; keep one collector
        collector = scope.launch {
            app.repo.macros.collect { macros ->
                val enabled = macros.count(Macro::enabled)
                if (enabled == 0) {
                    app.engine.stop()
                    stopForeground(true)
                    stopSelf()
                } else {
                    app.engine.sync(macros)
                    nm.notify(NOTIFICATION_ID, notification(enabled))
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        app.engine.stop()
        scope.cancel()
    }

    private fun notification(enabled: Int): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Android Scheduler")
            .setContentText("$enabled macro(s) enabled")
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL = "engine"
        private const val NOTIFICATION_ID = 1

        /** Starts the service when any macro is enabled. The service stops itself when none are. */
        fun startIfNeeded(context: Context) {
            if (context.app.repo.macros.value.any(Macro::enabled)) {
                context.startForegroundService(Intent(context, EngineService::class.java))
            }
        }
    }
}
