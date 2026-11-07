package io.github.dodotechhub.androidscheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import java.util.TimeZone

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED ->
                if (shouldStartEngine(intent.action, AppSettings(context).startAfterReboot)) EngineService.startIfNeeded(context)
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                TimeZone.setDefault(null) // drop the cached zone so "now" uses the new one
                DayTimeTrigger.rearmAll()
            }
        }
    }
}

/** "Start after reboot" covers the boot broadcast only; an app update keeps a running engine running. */
internal fun shouldStartEngine(action: String?, startAfterReboot: Boolean) =
    action == Intent.ACTION_MY_PACKAGE_REPLACED || (action == Intent.ACTION_BOOT_COMPLETED && startAfterReboot)
