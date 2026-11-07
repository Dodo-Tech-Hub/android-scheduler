package io.github.dodotechhub.androidscheduler.permission

import android.content.Intent
import io.github.dodotechhub.androidscheduler.engine.FakeAction
import io.github.dodotechhub.androidscheduler.engine.FakeTrigger
import io.github.dodotechhub.androidscheduler.engine.Macro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PermissionRequesterTest {
    private class MemoryStore : AskedStore {
        val names = mutableSetOf<String>()
        override fun wasAsked(name: String) = name in names
        override fun markAsked(name: String) { names += name }
    }

    private val store = MemoryStore()
    private val launched = mutableListOf<List<String>>()
    private val opened = mutableListOf<String?>()
    private var rationale = true
    private val requester = PermissionRequester(
        store, { launched += it.toList() }, { opened += it.action }, { Intent("app.details") }, { rationale },
    )
    private val sms = PermissionInfo("sms", "SMS", "r", RequestKind.Runtime(listOf("p.SMS"))) { false }
    private val special = PermissionInfo("alarms", "Alarms", "r", RequestKind.Settings { Intent("settings.alarms") }) { false }

    @Test fun `first ask launches the dialog and a first denial opens nothing`() {
        requester.request(sms)
        assertEquals(listOf(listOf("p.SMS")), launched)
        requester.onResult(mapOf("p.SMS" to false))
        assertTrue(opened.isEmpty())
    }

    @Test fun `denied twice opens the app settings page`() {
        requester.request(sms); requester.onResult(mapOf("p.SMS" to false))
        rationale = false
        requester.request(sms); requester.onResult(mapOf("p.SMS" to false))
        assertEquals(listOf<String?>("app.details"), opened)
    }

    @Test fun `denied once with a rationale left does not open settings`() {
        requester.request(sms); requester.onResult(mapOf("p.SMS" to false))
        requester.request(sms); requester.onResult(mapOf("p.SMS" to false)) // rationale still true
        assertTrue(opened.isEmpty())
    }

    @Test fun `granted never opens settings`() {
        requester.request(sms); requester.onResult(mapOf("p.SMS" to true))
        rationale = false
        requester.request(sms); requester.onResult(mapOf("p.SMS" to true))
        assertTrue(opened.isEmpty())
    }

    @Test fun `special access opens its settings page`() {
        requester.request(special)
        assertEquals(listOf<String?>("settings.alarms"), opened)
        assertTrue(launched.isEmpty())
    }

    @Test fun `requestAll batches runtime names and opens only the first settings page`() {
        val other = PermissionInfo("n", "N", "r", RequestKind.Runtime(listOf("p.N", "p.SMS"))) { false }
        requester.requestAll(listOf(sms, other, special))
        assertEquals(listOf(listOf("p.SMS", "p.N")), launched)
        assertTrue(opened.isEmpty())
        val twoSettings = PermissionInfo("b", "B", "r", RequestKind.Settings { Intent("settings.battery") }) { false }
        requester.requestAll(listOf(special, twoSettings))
        assertEquals(listOf<String?>("settings.alarms"), opened)
    }

    @Test fun `result without a pending request is ignored`() {
        requester.onResult(mapOf("p.SMS" to false))
        assertTrue(opened.isEmpty())
    }

    private fun macro(vararg needs: String) = Macro(
        "id", "m", true, listOf(FakeTrigger()), actions = listOf(FakeAction("a", permissions = needs.toSet())),
    )

    @Test fun `enabling a macro requests only what it needs and is missing`() {
        val catalog = PermissionCatalog().apply {
            register(sms)
            register(PermissionInfo("granted", "G", "r", RequestKind.Runtime(listOf("p.G"))) { true })
            register(PermissionInfo("other", "O", "r", RequestKind.Runtime(listOf("p.O"))) { false })
        }
        requester.requestMissing(macro("sms", "granted"), catalog)
        assertEquals(listOf(listOf("p.SMS")), launched)
    }

    @Test fun `a macro that needs nothing missing starts no request`() {
        val catalog = PermissionCatalog().apply { register(sms) }
        requester.requestMissing(macro(), catalog)
        requester.requestMissing(macro("unknown-id"), catalog)
        assertTrue(launched.isEmpty() && opened.isEmpty())
    }

    @Test fun `a macro needing special access opens its settings page`() {
        val catalog = PermissionCatalog().apply { register(special) }
        requester.requestMissing(macro("alarms"), catalog)
        assertEquals(listOf<String?>("settings.alarms"), opened)
    }
}
