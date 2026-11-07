package io.github.dodotechhub.androidscheduler.trigger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

/** Percent and charging state from the extras of a battery broadcast; null when the level is not reported. */
internal fun batteryReading(level: Int, scale: Int, status: Int, plugged: Int): Pair<Int, Boolean>? {
    if (level < 0 || scale <= 0) return null
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL || plugged != 0
    return (level * 100 / scale) to charging
}

/**
 * Listens to `ACTION_BATTERY_CHANGED`, which cannot be declared in the manifest, so the receiver lives only while armed.
 * The broadcast is sticky: registering returns the current state, which is reported first.
 */
class AndroidBattery(context: Context) : BatterySource {
    private val context = context.applicationContext
    private var receiver: BroadcastReceiver? = null

    @Synchronized
    override fun start(onChange: (Int, Boolean) -> Unit) {
        stop()
        val r = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) = report(intent, onChange)
        }
        receiver = r
        context.registerReceiver(r, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let { report(it, onChange) }
    }

    @Synchronized
    override fun stop() {
        receiver?.let { runCatching { context.unregisterReceiver(it) } }
        receiver = null
    }

    private fun report(intent: Intent, onChange: (Int, Boolean) -> Unit) {
        val reading = batteryReading(
            intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
            intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
            intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1),
            intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
        ) ?: return
        onChange(reading.first, reading.second)
    }
}
