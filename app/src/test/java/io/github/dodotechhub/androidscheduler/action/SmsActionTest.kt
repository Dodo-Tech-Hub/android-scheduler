package io.github.dodotechhub.androidscheduler.action

import android.app.Activity
import android.telephony.SmsManager
import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.FakeTrigger
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.Outcome
import io.github.dodotechhub.androidscheduler.engine.RunLog
import io.github.dodotechhub.androidscheduler.engine.Runner
import io.github.dodotechhub.androidscheduler.permission.ID_SEND_SMS
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class FakeSms(private val result: SendResult = SendResult.SENT, private val hang: Boolean = false) : SmsSender {
    val sent = mutableListOf<Pair<String, String>>()
    override suspend fun send(number: String, text: String): SendResult {
        sent += number to text
        if (hang) awaitCancellation()
        return result
    }
}

class SmsActionTest {
    @Test fun `limit leaves a short text and cuts a long one to 70`() {
        assertEquals("", SmsAction.limitToOneText(""))
        assertEquals("a".repeat(70), SmsAction.limitToOneText("a".repeat(70)))
        assertEquals("a".repeat(70), SmsAction.limitToOneText("a".repeat(71)))
    }

    @Test fun `limit never cuts a surrogate pair`() {
        val text = "a".repeat(69) + "\uD83D\uDD0B" + "tail"
        val cut = SmsAction.limitToOneText(text)
        assertEquals("a".repeat(69), cut)
    }

    private suspend fun reason(action: SmsAction): String =
        try { action.run(Event("t")); "" } catch (e: ActionFailure) { e.reason }

    @Test fun `sends the dialable number and the filled text`() = runTest {
        val sms = FakeSms()
        SmsAction("+84 (90) 123-4567", "Battery is {level}%", sms).run(Event("t", mapOf("level" to "19")))
        assertEquals("+84901234567" to "Battery is 19%", sms.sent.single())
    }

    @Test fun `each failure has a fixed reason`() = runTest {
        assertEquals("no mobile service", reason(SmsAction("123", "x", FakeSms(SendResult.NO_SERVICE))))
        assertEquals("radio is off", reason(SmsAction("123", "x", FakeSms(SendResult.RADIO_OFF))))
        assertEquals("SMS could not be sent", reason(SmsAction("123", "x", FakeSms(SendResult.GENERIC))))
        assertEquals("", reason(SmsAction("123", "x", FakeSms())))
    }

    @Test fun `times out after 30 seconds`() = runTest {
        assertEquals("SMS timed out", reason(SmsAction("123", "x", FakeSms(hang = true))))
        assertEquals(30_000L, testScheduler.currentTime)
    }

    @Test fun `declares the send permission`() {
        assertEquals(setOf(ID_SEND_SMS), SmsAction("123", "x", FakeSms()).permissions)
    }

    @Test fun `config round trip`() {
        val a = SmsAction("+84 90 123 4567", "On my way", FakeSms())
        assertEquals(a.config, SmsAction.fromConfig(a.config, FakeSms()).config)
        val empty = SmsAction.fromConfig(JsonObject(emptyMap()), FakeSms())
        assertEquals("" to "", empty.number to empty.message)
    }

    @Test fun `number validation`() {
        assertTrue(SmsAction.isValidNumber("+84 90-123 (4567)"))
        assertTrue(SmsAction.isValidNumber("123"))
        assertFalse(SmsAction.isValidNumber("12"))
        assertFalse(SmsAction.isValidNumber("abc123"))
        assertFalse(SmsAction.isValidNumber("12+3456"))
        assertFalse(SmsAction.isValidNumber(""))
    }

    @Test fun `run log holds neither number nor message`() = runTest {
        val log = RunLog()
        val action = SmsAction("+84 90 123 4567", "Battery is {level}%", FakeSms(SendResult.NO_SERVICE))
        Runner(log).run(Macro("id", "Night", true, listOf(FakeTrigger()), actions = listOf(action)), Event("t", mapOf("level" to "19")))
        val text = log.entries.joinToString { "${it.macro} ${it.outcome} ${it.detail}" }
        assertTrue(log.entries.any { it.outcome == Outcome.ACTION_FAILED && it.detail == "sms: no mobile service" })
        assertFalse(text.contains("123")); assertFalse(text.contains("19")); assertFalse(text.contains("Battery is"))
    }

    @Test fun `parts combine into one result`() {
        val ok = Activity.RESULT_OK
        assertEquals(SendResult.SENT, combineSmsResults(listOf(ok, ok, ok)))
        assertEquals(SendResult.NO_SERVICE, combineSmsResults(listOf(ok, SmsManager.RESULT_ERROR_NO_SERVICE)))
        assertEquals(SendResult.RADIO_OFF, combineSmsResults(listOf(SmsManager.RESULT_ERROR_RADIO_OFF, ok)))
        assertEquals(SendResult.GENERIC, combineSmsResults(listOf(ok, SmsManager.RESULT_ERROR_GENERIC_FAILURE)))
    }
}
