package io.github.dodotechhub.androidscheduler.trigger

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class NextFireTest {
    private val berlin = ZoneId.of("Europe/Berlin")
    private val all = java.time.DayOfWeek.values().toSet()
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int) = ZonedDateTime.of(y, mo, d, h, mi, 0, 0, berlin)

    @Test fun `later today`() =
        assertEquals(at(2026, 11, 2, 7, 0), nextFire(at(2026, 11, 2, 6, 0), LocalTime.of(7, 0), setOf(MONDAY)))

    @Test fun `earlier today rolls to next selected day`() =
        assertEquals(at(2026, 11, 4, 7, 0), nextFire(at(2026, 11, 2, 8, 0), LocalTime.of(7, 0), setOf(MONDAY, WEDNESDAY)))

    @Test fun `only unselected days this week`() =
        assertEquals(at(2026, 11, 6, 7, 0), nextFire(at(2026, 11, 3, 8, 0), LocalTime.of(7, 0), setOf(FRIDAY)))

    @Test fun `single weekday a week ahead`() =
        assertEquals(at(2026, 11, 9, 7, 0), nextFire(at(2026, 11, 2, 8, 0), LocalTime.of(7, 0), setOf(MONDAY)))

    @Test fun `exact set time is not after now`() =
        assertEquals(at(2026, 11, 3, 7, 0), nextFire(at(2026, 11, 2, 7, 0), LocalTime.of(7, 0), all))

    @Test fun `spring forward gap shifts to 03-30`() =
        assertEquals(at(2026, 3, 29, 3, 30), nextFire(at(2026, 3, 28, 12, 0), LocalTime.of(2, 30), all))

    @Test fun `fall back overlap fires once at the earlier offset`() {
        val first = nextFire(at(2026, 10, 24, 12, 0), LocalTime.of(2, 30), all)
        assertEquals(at(2026, 10, 25, 2, 30).withEarlierOffsetAtOverlap(), first)
        assertEquals(at(2026, 10, 26, 2, 30), nextFire(first, LocalTime.of(2, 30), all))
        // Re-armed during the second pass through 02:xx must not fire again that day.
        val secondPass = at(2026, 10, 25, 2, 15).withLaterOffsetAtOverlap()
        assertEquals(at(2026, 10, 26, 2, 30), nextFire(secondPass, LocalTime.of(2, 30), all))
    }

    @Test fun `clock set past the time yields the next selected day`() =
        assertEquals(at(2026, 11, 3, 9, 0), nextFire(at(2026, 11, 2, 9, 10), LocalTime.of(9, 0), all))
}
