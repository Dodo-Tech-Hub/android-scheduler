package io.github.dodotechhub.androidscheduler.trigger

import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryLevelEditorTest {
    private val editor = batteryLevelEditor()

    private fun cfg(op: Comparison, percent: Any, charging: ChargingFilter) = buildJsonObject {
        put("op", op.name)
        put("percent", if (percent is Int) JsonPrimitive(percent) else JsonPrimitive(percent as String))
        put("charging", charging.name)
    }

    @Test fun `summary reads in everyday words`() {
        assertEquals("Battery is below 20%, not charging", editor.summary(cfg(Comparison.LESS, 20, ChargingFilter.NOT_CHARGING)))
        assertEquals("Battery is at least 80%, charging", editor.summary(cfg(Comparison.GREATER_OR_EQUAL, 80, ChargingFilter.CHARGING)))
        assertEquals("Battery is exactly 50%", editor.summary(cfg(Comparison.EQUAL, 50, ChargingFilter.ANY)))
    }

    @Test fun `percent out of range or empty is invalid with a next step`() {
        val message = "Enter a number from 0 to 100"
        assertEquals(message, editor.validate(cfg(Comparison.LESS, "", ChargingFilter.ANY)))
        assertEquals(message, editor.validate(cfg(Comparison.LESS, -1, ChargingFilter.ANY)))
        assertEquals(message, editor.validate(cfg(Comparison.LESS, 101, ChargingFilter.ANY)))
        assertEquals(message, editor.validate(cfg(Comparison.LESS, "abc", ChargingFilter.ANY)))
        assertNull(editor.validate(cfg(Comparison.LESS, 0, ChargingFilter.ANY)))
        assertNull(editor.validate(cfg(Comparison.LESS, 100, ChargingFilter.ANY)))
    }

    @Test fun `default config builds a real trigger`() {
        val t = BatteryLevelTrigger.fromConfig(editor.defaultConfig, FakeBattery())
        assertEquals(editor.defaultConfig, t.config)
        assertNull(editor.validate(editor.defaultConfig))
    }
}
