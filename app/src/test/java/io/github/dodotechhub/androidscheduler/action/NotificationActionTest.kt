package io.github.dodotechhub.androidscheduler.action

import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.FakeTrigger
import io.github.dodotechhub.androidscheduler.engine.Outcome
import io.github.dodotechhub.androidscheduler.engine.RunLog
import io.github.dodotechhub.androidscheduler.engine.Runner
import io.github.dodotechhub.androidscheduler.permission.ID_NOTIFICATIONS
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class FakeNotifier(var enabled: Boolean = true) : Notifier {
    val shown = mutableListOf<Pair<String, String>>()
    override fun show(title: String, message: String): Boolean { if (enabled) shown += title to message; return enabled }
}

class NotificationActionTest {
    private val notifier = FakeNotifier()

    @Test fun `text is filled from the event`() = runTest {
        NotificationAction("Battery {level}", "Is {level}% at {time}", notifier).run(Event("t", mapOf("level" to "19", "time" to "07:00")))
        assertEquals("Battery 19" to "Is 19% at 07:00", notifier.shown.single())
    }

    @Test fun `empty title is passed through for the notifier to default`() = runTest {
        NotificationAction("", "Hi", notifier).run(Event("t"))
        assertEquals("" to "Hi", notifier.shown.single())
    }

    @Test fun `notifications off fails with a plain reason`() = runTest {
        try { NotificationAction("", "Hi", FakeNotifier(enabled = false)).run(Event("t")); fail("expected failure") }
        catch (e: ActionFailure) { assertEquals("notifications are off", e.reason) }
    }

    @Test fun `declares the notifications permission`() {
        assertEquals(setOf(ID_NOTIFICATIONS), NotificationAction("", "x", notifier).permissions)
    }

    @Test fun `config round trip`() {
        val a = NotificationAction("T", "M", notifier)
        assertEquals(a.config, NotificationAction.fromConfig(a.config, notifier).config)
        val empty = NotificationAction.fromConfig(kotlinx.serialization.json.JsonObject(emptyMap()), notifier)
        assertEquals("" to "", empty.title to empty.message)
    }

    @Test fun `run log holds no message text`() = runTest {
        val log = RunLog()
        val action = NotificationAction("Secret title", "Battery is {level}%", FakeNotifier(enabled = false))
        Runner(log).run(Macro("id", "Night", true, listOf(FakeTrigger()), actions = listOf(action)), Event("t", mapOf("level" to "19")))
        val text = log.entries.joinToString { "${it.macro} ${it.outcome} ${it.detail}" }
        assertTrue(log.entries.any { it.outcome == Outcome.ACTION_FAILED && it.detail == "notification: notifications are off" })
        assertFalse(text.contains("19")); assertFalse(text.contains("Secret")); assertFalse(text.contains("Battery is"))
    }
}
