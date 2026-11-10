package io.github.dodotechhub.androidscheduler.engine

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Test

class RunLogContentTest {
    @Test fun `event details and exception text never reach the log`() = runTest {
        val log = RunLog()
        val action = FakeAction(error = IllegalStateException("Alice: secret body"))
        val macro = Macro("1", "m", true, listOf(FakeTrigger()), actions = listOf(action))
        Runner(log).run(macro, Event("fake.trigger", mapOf("sender" to "Alice", "text" to "secret body")))
        val json = Json.encodeToString(ListSerializer(LogEntry.serializer()), log.entries)
        assertFalse(json.contains("Alice") || json.contains("secret"))
    }

    @Test fun `ran entry from an event with sender and text holds neither`() = runTest {
        val log = RunLog()
        val macro = Macro("1", "m", true, listOf(FakeTrigger()), actions = listOf(FakeAction()))
        Runner(log).run(macro, Event("fake.trigger", mapOf("sender" to "Alice", "text" to "secret body")))
        val json = runLogLines(log.entries)
        assertFalse(json.contains("Alice") || json.contains("secret"))
    }
}
