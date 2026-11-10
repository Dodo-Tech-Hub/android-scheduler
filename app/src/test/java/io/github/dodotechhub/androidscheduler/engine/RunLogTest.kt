package io.github.dodotechhub.androidscheduler.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class RunLogTest {
    @Test fun `oldest entries dropped at cap`() {
        val log = RunLog(cap = 3)
        repeat(5) { log.add(LogEntry(it.toLong(), "m", Outcome.RAN)) }
        assertEquals(listOf(2L, 3L, 4L), log.entries.map { it.time })
    }

    @Test fun `initial entries over cap are trimmed and changes reported`() {
        var saved = emptyList<LogEntry>()
        val log = RunLog(2, List(4) { LogEntry(it.toLong(), "m", Outcome.RAN) }) { saved = it }
        log.add(LogEntry(9, "m", Outcome.ACTION_FAILED, "why"))
        assertEquals(listOf(3L, 9L), saved.map { it.time })
    }

    @Test fun `clear empties the log and saves the empty list`() {
        var saved: List<LogEntry>? = null
        val log = RunLog(initial = List(3) { LogEntry(it.toLong(), "m", Outcome.RAN) }) { saved = it }
        log.clear()
        assertEquals(emptyList<LogEntry>(), log.entries)
        assertEquals(emptyList<LogEntry>(), saved)
    }
}
