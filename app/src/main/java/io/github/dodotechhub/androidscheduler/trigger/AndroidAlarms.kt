package io.github.dodotechhub.androidscheduler.trigger

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.os.bundleOf
import io.github.dodotechhub.androidscheduler.EngineService
import io.github.dodotechhub.androidscheduler.pendingBroadcast

class AndroidAlarmScheduler(private val context: Context) : AlarmScheduler {
    private val am = context.getSystemService(AlarmManager::class.java)

    override fun canScheduleExact() = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()

    override fun set(requestCode: Int, atMillis: Long) =
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending(requestCode, atMillis))

    override fun cancel(requestCode: Int) = am.cancel(pending(requestCode, 0))

    private fun pending(code: Int, at: Long) =
        pendingBroadcast(context, AlarmReceiver::class.java, code, bundleOf(EXTRA_CODE to code, EXTRA_AT to at))

    companion object {
        const val EXTRA_CODE = "code"
        const val EXTRA_AT = "at"
    }
}

/** Forwards a fired alarm to its trigger. If no armed trigger took it (process restarted), starts the service to re-arm. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val code = intent.getIntExtra(AndroidAlarmScheduler.EXTRA_CODE, 0)
        val at = intent.getLongExtra(AndroidAlarmScheduler.EXTRA_AT, 0)
        if (!DayTimeTrigger.dispatch(code, at)) EngineService.startIfNeeded(context)
    }
}
