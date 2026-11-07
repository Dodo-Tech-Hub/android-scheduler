package io.github.dodotechhub.androidscheduler.trigger

import io.github.dodotechhub.androidscheduler.engine.Trigger
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

enum class Comparison {
    LESS, LESS_OR_EQUAL, EQUAL, GREATER_OR_EQUAL, GREATER;

    fun test(value: Int, threshold: Int) = when (this) {
        LESS -> value < threshold
        LESS_OR_EQUAL -> value <= threshold
        EQUAL -> value == threshold
        GREATER_OR_EQUAL -> value >= threshold
        GREATER -> value > threshold
    }
}

enum class ChargingFilter {
    ANY, CHARGING, NOT_CHARGING;

    fun test(charging: Boolean) = when (this) {
        ANY -> true
        CHARGING -> charging
        NOT_CHARGING -> !charging
    }
}

/** Battery readings as the trigger sees them; the Android side is [AndroidBattery]. */
interface BatterySource {
    /** Reports the current reading right away when one is available, then every change until [stop]. */
    fun start(onChange: (level: Int, charging: Boolean) -> Unit)
    fun stop()
}

/** Fires when "level compares to percent, and charging matches" turns from not met to met. Arming never fires. */
class BatteryLevelTrigger(
    val comparison: Comparison,
    val percent: Int,
    val charging: ChargingFilter,
    private val battery: BatterySource,
) : Trigger {
    init { require(percent in 0..100) { "Battery percent must be 0 to 100" } }

    override val typeId = TYPE
    override val config: JsonObject = buildJsonObject {
        put("op", comparison.name)
        put("percent", percent)
        put("charging", charging.name)
    }

    private var armed = false
    private var lastMet: Boolean? = null

    override fun arm(onEvent: (Map<String, String>) -> Unit) {
        synchronized(this) { armed = true; lastMet = null }
        battery.start { level, isCharging ->
            val fire = synchronized(this) {
                if (!armed) return@start
                val met = comparison.test(level, percent) && charging.test(isCharging)
                val was = lastMet
                lastMet = met
                met && was == false
            }
            // Outside the lock: the engine locks itself and calls arm/disarm under that lock.
            if (fire) onEvent(mapOf("level" to level.toString(), "charging" to isCharging.toString()))
        }
    }

    override fun disarm() {
        synchronized(this) { armed = false; lastMet = null }
        battery.stop()
    }

    companion object {
        const val TYPE = "battery_level"
        const val DEFAULT_PERCENT = 20

        /** Missing or unknown values fall back to the defaults so an old or edited file still loads. */
        fun fromConfig(cfg: JsonObject, battery: BatterySource) = BatteryLevelTrigger(
            comparisonOf(cfg), percentOf(cfg)?.takeIf { it in 0..100 } ?: DEFAULT_PERCENT, chargingOf(cfg), battery,
        )

        fun comparisonOf(cfg: JsonObject) =
            cfg["op"]?.jsonPrimitive?.contentOrNull?.let { runCatching { Comparison.valueOf(it) }.getOrNull() } ?: Comparison.LESS

        fun chargingOf(cfg: JsonObject) =
            cfg["charging"]?.jsonPrimitive?.contentOrNull?.let { runCatching { ChargingFilter.valueOf(it) }.getOrNull() } ?: ChargingFilter.ANY

        /** Null when the saved value is not a whole number; the editor reports that as invalid. */
        fun percentOf(cfg: JsonObject): Int? = cfg["percent"]?.jsonPrimitive?.intOrNull
    }
}
