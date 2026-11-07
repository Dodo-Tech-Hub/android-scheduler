package io.github.dodotechhub.androidscheduler.action

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationEditorTest {
    private val editor = notificationEditor()
    private fun cfg(title: String, message: String) = buildJsonObject { put("title", title); put("message", message) }

    @Test fun `summary is the message, shortened when long`() {
        assertEquals("Battery is low", editor.summary(cfg("T", "Battery is low")))
        val long = "x".repeat(60)
        assertEquals("x".repeat(40) + "…", editor.summary(cfg("", long)))
    }

    @Test fun `empty message is invalid with a next step`() {
        assertEquals("Enter the message to show", editor.validate(cfg("T", "")))
        assertEquals("Enter the message to show", editor.validate(cfg("T", "   ")))
        assertNull(editor.validate(cfg("", "Hi")))
    }

    @Test fun `default config builds a real action`() {
        val a = NotificationAction.fromConfig(editor.defaultConfig, FakeNotifier())
        assertEquals(editor.defaultConfig, a.config)
    }
}
