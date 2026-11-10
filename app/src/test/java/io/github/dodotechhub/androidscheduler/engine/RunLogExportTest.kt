package io.github.dodotechhub.androidscheduler.engine

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RunLogExportTest {
    @Test fun `empty log gives empty text`() = assertEquals("", runLogLines(emptyList()))

    @Test fun `one line per entry, oldest first, each parses back`() {
        val entries = listOf(
            LogEntry(1, "A", Outcome.RAN, "battery.level"),
            LogEntry(2, "B", Outcome.SKIPPED_BY_CONSTRAINT),
            LogEntry(3, "C", Outcome.ACTION_FAILED, "sms: x"),
        )
        val lines = runLogLines(entries).lines().filter { it.isNotEmpty() }
        assertEquals(3, lines.size)
        assertEquals(entries, lines.map { Json.decodeFromString(LogEntry.serializer(), it) })
    }

    @Test fun `empty detail is still written`() {
        assertEquals(true, runLogLines(listOf(LogEntry(1, "A", Outcome.RAN))).contains("\"detail\":\"\""))
    }

    @Test fun `file name carries the date and time`() {
        val t = java.util.Calendar.getInstance().apply { clear(); set(2026, 10, 7, 18, 34, 5) }.time
        assertEquals("scheduler-run-log-20261107-183405.jsonl", runLogFileName(t))
    }
}
