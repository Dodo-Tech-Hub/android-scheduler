package io.github.dodotechhub.androidscheduler.action

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import io.github.dodotechhub.androidscheduler.MainActivity
import io.github.dodotechhub.androidscheduler.R
import io.github.dodotechhub.androidscheduler.pendingActivity
import java.util.concurrent.atomic.AtomicInteger

/** Own channel, so the user can silence macro notifications without touching the engine's persistent one. */
class AndroidNotifier(context: Context) : Notifier {
    private val context = context.applicationContext
    private val nm = this.context.getSystemService(NotificationManager::class.java)

    override fun show(title: String, message: String): Boolean {
        if (!nm.areNotificationsEnabled()) return false
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Macro notifications", NotificationManager.IMPORTANCE_DEFAULT))
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title.ifBlank { context.getString(R.string.app_name) })
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(pendingActivity(context, MainActivity::class.java))
            .setAutoCancel(true)
            .build()
        nm.notify(nextId.incrementAndGet(), notification) // a new id per run, so earlier notifications stay
        return true
    }

    companion object {
        private const val CHANNEL = "macro_notifications"
        // Starts above the engine notification's id (1).
        private val nextId = AtomicInteger(1000)
    }
}
