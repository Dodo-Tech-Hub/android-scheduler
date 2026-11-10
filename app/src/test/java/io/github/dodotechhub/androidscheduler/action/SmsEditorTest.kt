package io.github.dodotechhub.androidscheduler.action

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmsEditorTest {
    private val editor = smsEditor()
    private fun cfg(number: String, message: String) = buildJsonObject { put("number", number); put("message", message) }

    @Test fun `summary names the recipient`() = assertEquals("Text to +84 90 123 4567", editor.summary(cfg("+84 90 123 4567", "Hi")))

    @Test fun `numbers`() {
        val message = "Enter a valid phone number"
        assertNull(editor.validate(cfg("+84 90-123 (4567)", "Hi")))
        assertEquals(message, editor.validate(cfg("abc", "Hi")))
        assertEquals(message, editor.validate(cfg("12", "Hi")))
        assertEquals(message, editor.validate(cfg("", "Hi")))
    }

    @Test fun `empty message is invalid with a next step`() {
        assertEquals("Enter the message to send", editor.validate(cfg("123", "")))
        assertEquals("Enter the message to send", editor.validate(cfg("123", "  ")))
    }

    @Test fun `default config builds a real action`() {
        val a = SmsAction.fromConfig(editor.defaultConfig, FakeSms())
        assertEquals(editor.defaultConfig, a.config)
    }
}
