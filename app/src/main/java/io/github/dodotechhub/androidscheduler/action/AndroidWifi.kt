package io.github.dodotechhub.androidscheduler.action

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/** `setWifiEnabled` works only because the app targets SDK 28 (see AGENTS.md). Needs CHANGE_WIFI_STATE, granted at install. */
@Suppress("DEPRECATION")
class AndroidWifi(private val context: Context) : WifiController {
    private val wifi = context.applicationContext.getSystemService(WifiManager::class.java)

    override fun state() = when (wifi.wifiState) {
        WifiManager.WIFI_STATE_ENABLED, WifiManager.WIFI_STATE_ENABLING -> WifiState.ON
        WifiManager.WIFI_STATE_DISABLED, WifiManager.WIFI_STATE_DISABLING -> WifiState.OFF
        else -> WifiState.UNKNOWN
    }

    override fun request(on: Boolean) = wifi.setWifiEnabled(on)

    override suspend fun awaitState(on: Boolean) {
        val reached = if (on) WifiManager.WIFI_STATE_ENABLED else WifiManager.WIFI_STATE_DISABLED
        suspendCancellableCoroutine { c ->
            val done = AtomicBoolean()
            lateinit var receiver: BroadcastReceiver
            fun finish(resume: Boolean) {
                if (!done.compareAndSet(false, true)) return
                runCatching { context.unregisterReceiver(receiver) }
                if (resume) c.resume(Unit)
            }
            receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context, intent: Intent) {
                    if (intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1) == reached) finish(true)
                }
            }
            context.registerReceiver(receiver, IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION))
            c.invokeOnCancellation { finish(false) }
            if (wifi.wifiState == reached) finish(true) // registered first, so a change between the check and now is not lost
        }
    }
}
