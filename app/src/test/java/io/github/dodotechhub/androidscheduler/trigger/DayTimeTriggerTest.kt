package io.github.dodotechhub.androidscheduler.trigger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

private class FakeAlarms(var exact: Boolean = true) : AlarmScheduler {
    val alarms = mutableMapOf<Int, Long>()
    var sets = 0
    override fun canScheduleExact() = exact
    override fun set(requestCode: Int, atMillis: Long) { alarms[requestCode] = atMillis; sets++ }
    override fun cancel(requestCode: Int) { alarms.remove(requestCode) }
}

class DayTimeTriggerTest {
    private val berlin = ZoneId.of("Europe/Berlin")
    private val mon6 = ZonedDateTime.of(2026, 11, 2, 6, 0, 0, 0, berlin)
    private val alarms = FakeAlarms()
    private var zone = berlin
    private fun trigger(time: LocalTime = LocalTime.of(7, 0), onBlocked: () -> Unit = {}) =
        DayTimeTrigger(time, setOf(MONDAY), alarms, { mon6.withZoneSameInstant(zone) }, onBlocked)

    @Test fun `no weekday is refused`() {
        try { DayTimeTrigger(LocalTime.of(7, 0), emptySet(), alarms); fail() } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("weekday"))
        }
    }

    @Test fun `config round trip keeps time and days`() {
        val t = DayTimeTrigger(LocalTime.of(7, 30), setOf(FRIDAY, MONDAY), alarms)
        val back = DayTimeTrigger.fromConfig(t.config, alarms) {}
        assertEquals(LocalTime.of(7, 30), back.time)
        assertEquals(setOf(MONDAY, FRIDAY), back.days)
    }

    @Test fun `arm sets re-arm replaces disarm cancels`() {
        val t = trigger()
        t.arm {}
        assertEquals(mon6.withHour(7).toInstant().toEpochMilli(), alarms.alarms[t.code])
        t.schedule()
        assertEquals(1, alarms.alarms.size)
        assertEquals(2, alarms.sets)
        t.disarm()
        assertTrue(alarms.alarms.isEmpty())
    }

    @Test fun `fire passes details and sets the next alarm`() {
        val t = trigger()
        var details: Map<String, String>? = null
        t.arm { details = it }
        val at = alarms.alarms.getValue(t.code)
        assertTrue(DayTimeTrigger.dispatch(t.code, at))
        assertEquals(mapOf("time" to "07:00", "weekday" to "Monday"), details)
        assertEquals(alarms.sets, 2) // re-armed for the next fire
        t.disarm()
    }

    @Test fun `stale instant does not fire`() {
        val t = trigger()
        var fired = false
        t.arm { fired = true }
        assertFalse(t.onAlarm(alarms.alarms.getValue(t.code) - 60_000))
        assertFalse(fired)
        t.disarm()
    }

    @Test fun `zone change recalculates the next fire`() {
        val t = trigger()
        t.arm {}
        val before = alarms.alarms.getValue(t.code)
        zone = ZoneId.of("America/New_York")
        DayTimeTrigger.rearmAll()
        val after = alarms.alarms.getValue(t.code)
        assertEquals(mon6.withZoneSameInstant(zone).withHour(7).withMinute(0).toInstant().toEpochMilli(), after)
        assertTrue(after != before)
        t.disarm()
    }

    @Test fun `blocked exact alarms report and set nothing`() {
        alarms.exact = false
        var blocked = false
        val t = trigger(onBlocked = { blocked = true })
        t.arm {}
        assertTrue(blocked)
        assertNull(alarms.alarms[t.code])
        t.disarm()
    }
}
