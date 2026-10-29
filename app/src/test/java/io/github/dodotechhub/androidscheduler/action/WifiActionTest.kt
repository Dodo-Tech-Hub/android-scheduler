package io.github.dodotechhub.androidscheduler.action

import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

private class FakeWifi(var state: WifiState, var accepts: Boolean = true, var reaches: Boolean = true) : WifiController {
    val requests = mutableListOf<Boolean>()
    override fun state() = state
    override fun request(on: Boolean): Boolean {
        requests += on
        if (accepts && reaches) state = if (on) WifiState.ON else WifiState.OFF
        return accepts
    }
    override suspend fun awaitState(on: Boolean) { if (!reaches) awaitCancellation() }
}

class WifiActionTest {
    private val event = Event("t")
    private suspend fun run(mode: WifiMode, wifi: FakeWifi) = WifiAction(mode, wifi).run(event)
    private suspend fun failure(mode: WifiMode, wifi: FakeWifi): String =
        try { run(mode, wifi); fail("expected failure"); "" } catch (e: ActionFailure) { e.reason }

    @Test fun `mode round trip for each mode`() {
        for (m in WifiMode.values()) {
            val back = WifiAction.fromConfig(WifiAction(m, FakeWifi(WifiState.ON)).config, FakeWifi(WifiState.ON))
            assertEquals(m, back.mode)
        }
    }

    @Test fun `turn off while on`() = runTest {
        val w = FakeWifi(WifiState.ON); run(WifiMode.OFF, w)
        assertEquals(WifiState.OFF, w.state); assertEquals(listOf(false), w.requests)
    }

    @Test fun `already in requested state changes nothing`() = runTest {
        val w = FakeWifi(WifiState.OFF); run(WifiMode.OFF, w)
        assertTrue(w.requests.isEmpty())
    }

    @Test fun `toggle from on turns off and from off turns on`() = runTest {
        val on = FakeWifi(WifiState.ON); run(WifiMode.TOGGLE, on); assertEquals(WifiState.OFF, on.state)
        val off = FakeWifi(WifiState.OFF); run(WifiMode.TOGGLE, off); assertEquals(WifiState.ON, off.state)
    }

    @Test fun `toggle from unknown fails`() = runTest {
        assertEquals("Wi-Fi state unknown", failure(WifiMode.TOGGLE, FakeWifi(WifiState.UNKNOWN)))
    }

    @Test fun `refused call fails with reason`() = runTest {
        assertEquals("system refused Wi-Fi change", failure(WifiMode.OFF, FakeWifi(WifiState.ON, accepts = false)))
    }

    @Test fun `state not reached in time fails with timeout`() = runTest {
        assertEquals("Wi-Fi change timed out", failure(WifiMode.OFF, FakeWifi(WifiState.ON, reaches = false)))
    }
}
