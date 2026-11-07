package io.github.dodotechhub.androidscheduler.engine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RunnerTest {
    private val log = RunLog()
    private val runner = Runner(log, { needed -> needed.firstOrNull { it == "denied" } }, { 0L })
    private fun macro(
        constraints: List<Constraint> = emptyList(),
        actions: List<Action> = emptyList(),
        triggers: List<Trigger> = listOf(FakeTrigger()),
        enabled: Boolean = true,
    ) = Macro("m", "M", enabled, triggers, constraints, actions)

    @Test fun `macro without trigger is rejected`() {
        val e = assertThrows(IllegalArgumentException::class.java) { macro(triggers = emptyList()) }
        assertTrue(e.message!!.contains("no trigger"))
    }

    @Test fun `macro with no actions is allowed and logs a run`() = runTest {
        runner.run(macro(), Event("t"))
        assertEquals(listOf(Outcome.RAN), log.entries.map { it.outcome })
    }

    @Test fun `ran entry records the trigger that started it`() = runTest {
        runner.run(macro(), Event("battery.level"))
        assertEquals("battery.level", log.entries.single().detail)
    }

    @Test fun `false constraint skips actions`() = runTest {
        val a = FakeAction()
        runner.run(macro(listOf(FakeConstraint(true), FakeConstraint(false)), listOf(a)), Event("t"))
        assertTrue(a.seen.isEmpty())
        assertEquals(Outcome.SKIPPED_BY_CONSTRAINT, log.entries.single().outcome)
    }

    @Test fun `no constraints runs actions and passes event details`() = runTest {
        val a = FakeAction()
        runner.run(macro(actions = listOf(a)), Event("t", mapOf("sender" to "Bob")))
        assertEquals("Bob", a.seen.single().details["sender"])
    }

    @Test fun `middle action failure is logged and later actions run`() = runTest {
        val a1 = FakeAction("a1"); val a3 = FakeAction("a3")
        runner.run(macro(actions = listOf(a1, FakeAction("a2", error = RuntimeException("boom")), a3)), Event("t"))
        assertEquals(1, a3.seen.size)
        val failed = log.entries.single { it.outcome == Outcome.ACTION_FAILED }
        assertTrue(failed.detail == "a2: Unexpected error: RuntimeException")
    }

    @Test fun `missing permission skips action, names permission, continues`() = runTest {
        val blocked = FakeAction("a1", permissions = setOf("denied")); val next = FakeAction("a2")
        runner.run(macro(actions = listOf(blocked, next)), Event("t"))
        assertTrue(blocked.seen.isEmpty())
        assertEquals(1, next.seen.size)
        assertTrue(log.entries.first().detail.contains("denied"))
    }

    @Test fun `disabled macro does nothing`() = runTest {
        val a = FakeAction()
        runner.run(macro(actions = listOf(a), enabled = false), Event("t"))
        assertTrue(a.seen.isEmpty() && log.entries.isEmpty())
    }

    @Test fun `either trigger starts exactly one run`() = TestScope().run {
        val ta = FakeTrigger("a"); val tb = FakeTrigger("b"); val act = FakeAction()
        val m = macro(triggers = listOf(ta, tb), actions = listOf(act))
        Engine(runner, this).sync(listOf(m))
        tb.fire(); advanceUntilIdle()
        assertEquals(listOf("b"), act.seen.map { it.trigger })
    }

    @Test fun `disabling disarms trigger and stops runs`() = TestScope().run {
        val t = FakeTrigger(); val act = FakeAction()
        val engine = Engine(runner, this)
        val m = macro(triggers = listOf(t), actions = listOf(act))
        engine.sync(listOf(m)); assertTrue(t.armed)
        engine.sync(listOf(m.withEnabled(false))); assertFalse(t.armed)
        t.fire(); advanceUntilIdle()
        assertTrue(act.seen.isEmpty())
    }

    @Test fun `stop disarms everything`() = TestScope().run {
        val t = FakeTrigger()
        val engine = Engine(runner, this)
        engine.sync(listOf(macro(triggers = listOf(t)))); engine.stop()
        assertFalse(t.armed)
    }
}
