package io.github.dodotechhub.androidscheduler.trigger

import android.os.BatteryManager
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeBattery(private val initial: Pair<Int, Boolean>? = null) : BatterySource {
    var listener: ((Int, Boolean) -> Unit)? = null
    override fun start(onChange: (Int, Boolean) -> Unit) { listener = onChange; initial?.let { onChange(it.first, it.second) } }
    override fun stop() { listener = null }
    fun report(level: Int, charging: Boolean = false) = listener?.invoke(level, charging)
}

class BatteryLevelTriggerTest {
    private val events = mutableListOf<Map<String, String>>()

    private fun armed(
        op: Comparison, percent: Int, charging: ChargingFilter = ChargingFilter.ANY, initial: Pair<Int, Boolean>? = null,
    ): Pair<BatteryLevelTrigger, FakeBattery> {
        val battery = FakeBattery(initial)
        val t = BatteryLevelTrigger(op, percent, charging, battery)
        t.arm { events += it }
        return t to battery
    }

    @Test fun `fires once when level crosses below`() {
        val (_, b) = armed(Comparison.LESS, 20, initial = 21 to false)
        b.report(20); assertEquals(0, events.size)
        b.report(19); assertEquals(1, events.size)
        b.report(18); b.report(17); assertEquals(1, events.size)
    }

    @Test fun `fires again after the condition clears`() {
        val (_, b) = armed(Comparison.LESS, 20, initial = 25 to false)
        b.report(19); b.report(20); b.report(19)
        assertEquals(2, events.size)
    }

    @Test fun `equal to fires when the level reaches it`() {
        val (_, b) = armed(Comparison.EQUAL, 50, initial = 51 to false)
        b.report(50); b.report(50); b.report(49); b.report(50)
        assertEquals(2, events.size)
    }

    @Test fun `every comparison`() {
        assertTrue(Comparison.LESS.test(19, 20) && !Comparison.LESS.test(20, 20))
        assertTrue(Comparison.LESS_OR_EQUAL.test(20, 20) && !Comparison.LESS_OR_EQUAL.test(21, 20))
        assertTrue(Comparison.EQUAL.test(20, 20) && !Comparison.EQUAL.test(19, 20))
        assertTrue(Comparison.GREATER_OR_EQUAL.test(20, 20) && !Comparison.GREATER_OR_EQUAL.test(19, 20))
        assertTrue(Comparison.GREATER.test(21, 20) && !Comparison.GREATER.test(20, 20))
    }

    @Test fun `charging filter flip fires on unplug`() {
        val (_, b) = armed(Comparison.LESS, 20, ChargingFilter.NOT_CHARGING, initial = 15 to false)
        b.report(15, charging = true)
        assertEquals(0, events.size)
        b.report(15, charging = false)
        assertEquals(1, events.size)
    }

    @Test fun `armed while already met does not fire`() {
        val (_, b) = armed(Comparison.LESS, 20, initial = 15 to false)
        b.report(14); b.report(13)
        assertEquals(0, events.size)
        b.report(20); b.report(19)
        assertEquals(1, events.size)
    }

    @Test fun `event carries level and charging`() {
        val (_, b) = armed(Comparison.LESS, 20, initial = 21 to false)
        b.report(19, charging = false)
        assertEquals(mapOf("level" to "19", "charging" to "false"), events.single())
    }

    @Test fun `disarm stops listening`() {
        val (t, b) = armed(Comparison.LESS, 20, initial = 25 to false)
        t.disarm()
        assertNull(b.listener)
        b.report(10)
        assertEquals(0, events.size)
    }

    @Test fun `config round trip`() {
        val t = BatteryLevelTrigger(Comparison.GREATER_OR_EQUAL, 80, ChargingFilter.CHARGING, FakeBattery())
        val back = BatteryLevelTrigger.fromConfig(t.config, FakeBattery())
        assertEquals(t.config, back.config)
    }

    @Test fun `bad config loads defaults`() {
        val t = BatteryLevelTrigger.fromConfig(buildJsonObject { put("op", "NOPE"); put("percent", 500); put("charging", "??") }, FakeBattery())
        assertEquals(Comparison.LESS, t.comparison)
        assertEquals(20, t.percent)
        assertEquals(ChargingFilter.ANY, t.charging)
        assertEquals(20, BatteryLevelTrigger.fromConfig(buildJsonObject {}, FakeBattery()).percent)
    }

    @Test fun `reading maths`() {
        assertEquals(19 to false, batteryReading(19, 100, BatteryManager.BATTERY_STATUS_DISCHARGING, 0))
        assertEquals(50 to true, batteryReading(127, 254, BatteryManager.BATTERY_STATUS_CHARGING, 0))
        assertEquals(100 to true, batteryReading(100, 100, BatteryManager.BATTERY_STATUS_FULL, 0))
        assertEquals(80 to true, batteryReading(80, 100, BatteryManager.BATTERY_STATUS_NOT_CHARGING, 2))
        assertNull(batteryReading(-1, 100, 0, 0))
        assertNull(batteryReading(50, 0, 0, 0))
    }
}
