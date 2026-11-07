package io.github.dodotechhub.androidscheduler.engine

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionFailureLogTest {
    @Test fun `failure reason is logged and the next action runs`() = runTest {
        val log = RunLog()
        val next = FakeAction("next")
        val macro = Macro("1", "m", true, listOf(FakeTrigger()),
            actions = listOf(FakeAction("a", error = ActionFailure("system refused Wi-Fi change")), next))
        Runner(log).run(macro, Event("t"))
        assertEquals("a: system refused Wi-Fi change", log.entries.first { it.outcome == Outcome.ACTION_FAILED }.detail)
        assertEquals(1, next.seen.size)
    }

    @Test fun `unexpected exception logs a description and the class but not its message`() = runTest {
        val log = RunLog()
        val macro = Macro("1", "m", true, listOf(FakeTrigger()),
            actions = listOf(FakeAction("sms", error = SecurityException("send to +84868463630"))))
        Runner(log).run(macro, Event("t"))
        assertEquals("sms: Permission refused by the system: SecurityException", log.entries.first { it.outcome == Outcome.ACTION_FAILED }.detail)
    }

    @Test fun `descriptions by exception type`() {
        assertEquals("Network or file problem: IOException", describeFailure(java.io.IOException("x")))
        assertEquals("Unexpected error: IllegalStateException", describeFailure(IllegalStateException("x")))
        assertEquals("fixed reason", describeFailure(ActionFailure("fixed reason")))
    }
}
