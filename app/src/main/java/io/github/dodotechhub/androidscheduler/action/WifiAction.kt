package io.github.dodotechhub.androidscheduler.action

import io.github.dodotechhub.androidscheduler.engine.Action
import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

enum class WifiState { ON, OFF, UNKNOWN }

/** The Wi-Fi radio as the action sees it; the Android side is [AndroidWifi]. */
interface WifiController {
    fun state(): WifiState
    /** False when the system refuses the change. */
    fun request(on: Boolean): Boolean
    /** Suspends until Wi-Fi is in the requested state. */
    suspend fun awaitState(on: Boolean)
}

enum class WifiMode { ON, OFF, TOGGLE }

class WifiAction(
    val mode: WifiMode,
    private val wifi: WifiController,
    private val timeoutMs: Long = 10_000,
) : Action {
    override val typeId = TYPE
    override val config: JsonObject = buildJsonObject { put("mode", mode.name) }

    override suspend fun run(event: Event) {
        val now = wifi.state()
        val target = when (mode) {
            WifiMode.ON -> true
            WifiMode.OFF -> false
            WifiMode.TOGGLE -> when (now) {
                WifiState.ON -> false
                WifiState.OFF -> true
                WifiState.UNKNOWN -> throw ActionFailure("Wi-Fi state unknown")
            }
        }
        if (now == if (target) WifiState.ON else WifiState.OFF) return
        if (!wifi.request(target)) throw ActionFailure("system refused Wi-Fi change")
        withTimeoutOrNull(timeoutMs) { wifi.awaitState(target) } ?: throw ActionFailure("Wi-Fi change timed out")
    }

    companion object {
        const val TYPE = "wifi"
        fun fromConfig(cfg: JsonObject, wifi: WifiController) =
            WifiAction(WifiMode.valueOf(cfg.getValue("mode").jsonPrimitive.content), wifi)
    }
}
