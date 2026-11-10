package io.github.dodotechhub.androidscheduler.permission

import android.content.Intent
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.FakeAction
import io.github.dodotechhub.androidscheduler.engine.FakeConstraint
import io.github.dodotechhub.androidscheduler.engine.FakeTrigger
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.Outcome
import io.github.dodotechhub.androidscheduler.engine.PermissionChecker
import io.github.dodotechhub.androidscheduler.engine.RunLog
import io.github.dodotechhub.androidscheduler.engine.Runner
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PermissionCatalogTest {
    private fun info(id: String, allowed: Boolean) =
        PermissionInfo(id, "Label $id", "Reason", RequestKind.Settings { Intent() }) { allowed }

    private fun catalog(vararg i: PermissionInfo, fallback: (String) -> Boolean = { true }) =
        PermissionCatalog(fallback).also { c -> i.forEach(c::register) }

    @Test fun `list keeps registration order and status per entry`() {
        val c = catalog(info("a", true), info("b", false), info("c", true))
        assertEquals(listOf("a", "b", "c"), c.all().map { it.id })
        assertEquals(listOf(true, false, true), c.all().map { it.isAllowed() })
    }

    @Test fun `duplicate id is refused`() {
        val c = catalog(info("a", true))
        try { c.register(info("a", false)); fail("expected refusal") } catch (e: IllegalArgumentException) { }
    }

    @Test fun `known id uses the entry, unknown id uses the fallback`() {
        val c = catalog(info("known", false), fallback = { it == "plain-granted" })
        assertFalse(c.isAllowed("known"))
        assertTrue(c.isAllowed("plain-granted"))
        assertFalse(c.isAllowed("plain-denied"))
    }

    @Test fun `missing collects across triggers, constraints and actions without duplicates`() {
        val c = catalog(info("a", false), info("b", false), info("c", true))
        val macro = Macro(
            "id", "m", true, listOf(FakeTrigger()), listOf(FakeConstraint(true)),
            listOf(FakeAction("x", setOf("a", "c")), FakeAction("y", setOf("a", "b", "unknown"))),
        )
        assertEquals(listOf("a", "b"), c.missing(macro).map { it.id })
        assertTrue(c.missing(Macro("id", "m", true, listOf(FakeTrigger()), actions = listOf(FakeAction("z", setOf("c"))))).isEmpty())
    }

    @Test fun `runner logs a catalog-known missing permission and passes an unknown granted one`() = runTest {
        val c = catalog(info("known", false), fallback = { it == "granted" })
        val log = RunLog()
        val runner = Runner(log, PermissionChecker { needed -> needed.firstOrNull { !c.isAllowed(it) } })
        val blocked = FakeAction("a1", permissions = setOf("known")); val ok = FakeAction("a2", permissions = setOf("granted"))
        runner.run(Macro("id", "m", true, listOf(FakeTrigger()), actions = listOf(blocked, ok)), Event("t"))
        assertTrue(blocked.seen.isEmpty())
        assertEquals(1, ok.seen.size)
        assertTrue(log.entries.any { it.outcome == Outcome.ACTION_FAILED && it.detail.contains("known") })
    }

    @Test fun `sms entry is a runtime request that appears in the catalog`() {
        val c = PermissionCatalog()
        val info = smsPermissionInfo(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        c.register(info)
        assertEquals(listOf("android.permission.SEND_SMS"), c.all().map { it.id })
        assertEquals("Send text messages", info.label)
        assertEquals(listOf("android.permission.SEND_SMS"), (info.kind as RequestKind.Runtime).names)
    }
}
