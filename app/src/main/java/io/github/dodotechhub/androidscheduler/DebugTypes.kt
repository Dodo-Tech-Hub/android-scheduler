package io.github.dodotechhub.androidscheduler

import android.content.Context
import android.net.wifi.WifiManager
import io.github.dodotechhub.androidscheduler.engine.Action
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.Trigger
import io.github.dodotechhub.androidscheduler.engine.TypeRegistry
import java.util.Timer
import kotlin.concurrent.timer

/** Debug builds only: a trigger firing every 15 s and a no-op action, to prove the engine on device. */
fun registerDebugTypes(r: TypeRegistry, context: Context) {
    r.trigger("debug.timer") { DebugTimerTrigger() }
    r.action("debug.noop") { DebugNoopAction() }
    r.action("debug.wifi_spike") { DebugWifiSpikeAction(context) }
}

class DebugTimerTrigger : Trigger {
    override val typeId = "debug.timer"
    private var t: Timer? = null
    override fun arm(onEvent: (Map<String, String>) -> Unit) {
        t = timer(period = 15_000L, initialDelay = 15_000L) { onEvent(emptyMap()) }
    }
    override fun disarm() { t?.cancel(); t = null }
}

class DebugNoopAction : Action {
    override val typeId = "debug.noop"
    override suspend fun run(event: Event) = Unit
}

/**
 * Spike for the targetSdk 28 bet: setWifiEnabled(false) then (true), recording return values and wifiState.
 * Each step is logged as a run log entry so the result is readable on device.
 */
class DebugWifiSpikeAction(private val context: Context) : Action {
    override val typeId = "debug.wifi_spike"
    @Suppress("DEPRECATION")
    override suspend fun run(event: Event) {
        val wifi = context.getSystemService(WifiManager::class.java)
        val app = context.app
        for (target in listOf(false, true)) {
            val before = wifi.wifiState
            val ok = wifi.setWifiEnabled(target)
            kotlinx.coroutines.delay(3000)
            val d = "setWifiEnabled($target)=$ok state $before -> ${wifi.wifiState}"
            app.log.add(io.github.dodotechhub.androidscheduler.engine.LogEntry(
                System.currentTimeMillis(), "Wi-Fi spike", io.github.dodotechhub.androidscheduler.engine.Outcome.RAN, d))
        }
    }
}
