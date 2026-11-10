package io.github.dodotechhub.androidscheduler.action

import io.github.dodotechhub.androidscheduler.engine.Action
import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.fillPlaceholders
import io.github.dodotechhub.androidscheduler.permission.ID_SEND_SMS
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

enum class SendResult { SENT, NO_SERVICE, RADIO_OFF, GENERIC }

/** Sends one text message; the Android side is [AndroidSms]. Suspends until every part is reported sent or failed. */
interface SmsSender {
    suspend fun send(number: String, text: String): SendResult
}

class SmsAction(
    val number: String,
    val message: String,
    private val sms: SmsSender,
    private val timeoutMs: Long = 30_000,
) : Action {
    override val typeId = TYPE
    override val permissions = setOf(ID_SEND_SMS)
    override val config: JsonObject = buildJsonObject {
        put("number", number)
        put("message", message)
    }

    override suspend fun run(event: Event) {
        val text = fillPlaceholders(message, event.details)
        // Reasons are fixed strings: the number and the text must never reach the run log.
        val result = withTimeoutOrNull(timeoutMs) { sms.send(dialable(number), text) } ?: throw ActionFailure("SMS timed out")
        when (result) {
            SendResult.SENT -> Unit
            SendResult.NO_SERVICE -> throw ActionFailure("no mobile service")
            SendResult.RADIO_OFF -> throw ActionFailure("radio is off")
            SendResult.GENERIC -> throw ActionFailure("SMS could not be sent")
        }
    }

    companion object {
        const val TYPE = "sms"
        /** One text always fits in this many characters, whatever the encoding (UCS-2 is the narrowest). */
        const val ONE_TEXT = 70
        private val SHAPE = Regex("""\+?[0-9 ()\-]+""")

        fun fromConfig(cfg: JsonObject, sms: SmsSender) = SmsAction(numberOf(cfg), messageOf(cfg), sms)

        fun numberOf(cfg: JsonObject) = cfg["number"]?.jsonPrimitive?.contentOrNull.orEmpty()
        fun messageOf(cfg: JsonObject) = cfg["message"]?.jsonPrimitive?.contentOrNull.orEmpty()

        /** Digits, spaces, dashes, parentheses and a leading plus, with at least 3 digits. */
        fun isValidNumber(s: String) = SHAPE.matches(s.trim()) && s.count { it.isDigit() } >= 3

        /** The first [ONE_TEXT] characters; a surrogate pair is never cut in half. */
        fun limitToOneText(s: String): String {
            if (s.length <= ONE_TEXT) return s
            return s.substring(0, if (Character.isHighSurrogate(s[ONE_TEXT - 1])) ONE_TEXT - 1 else ONE_TEXT)
        }

        /** The number as the system wants it: no spaces, dashes or parentheses. */
        fun dialable(s: String) = s.filter { it.isDigit() || it == '+' }
    }
}
