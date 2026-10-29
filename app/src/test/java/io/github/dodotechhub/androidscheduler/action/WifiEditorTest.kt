package io.github.dodotechhub.androidscheduler.action

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import io.github.dodotechhub.androidscheduler.ui.AppTheme
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class WifiEditorTest {
    @get:Rule val rule = createComposeRule()
    private val editor = wifiEditor()

    @Test fun `all three modes are visible and one tap changes the config`() {
        var cfg: JsonObject by mutableStateOf(editor.defaultConfig)
        rule.setContent { AppTheme { editor.form(cfg) { cfg = it } } }
        listOf("Turn on", "Turn off", "Toggle").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("Turn on").assertIsSelected()
        rule.onNodeWithText("Turn off").performClick()
        assertEquals("Turn off Wi-Fi", editor.summary(cfg))
        rule.onNodeWithText("Turn off").assertIsSelected()
        // A touch tap on the third segment does not land under Robolectric (the semantic click does); the Pixel check covers the touch.
        rule.onNodeWithText("Toggle").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals("Toggle Wi-Fi", editor.summary(cfg))
        rule.onNodeWithText("Toggle").assertIsSelected()
    }

    @Test fun `default config builds a real action`() {
        val a = WifiAction.fromConfig(editor.defaultConfig, object : WifiController {
            override fun state() = WifiState.OFF
            override fun request(on: Boolean) = true
            override suspend fun awaitState(on: Boolean) = Unit
        })
        assertEquals(editor.defaultConfig, a.config)
    }
}
