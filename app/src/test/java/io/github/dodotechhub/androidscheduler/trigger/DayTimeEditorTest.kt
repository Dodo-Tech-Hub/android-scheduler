package io.github.dodotechhub.androidscheduler.trigger

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.dodotechhub.androidscheduler.ui.AppTheme
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DayTimeEditorTest {
    @get:Rule val rule = createComposeRule()
    private val editor = dayTimeEditor()
    private val weekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)

    @Test fun `summary shows time and days`() {
        assertEquals("22:00 · Mon, Tue", editor.summary(dayTimeConfig(LocalTime.of(22, 0), weekdays)))
        assertEquals("08:00 · Every day", editor.summary(editor.defaultConfig))
    }

    @Test fun `no day is invalid with a next step`() {
        assertEquals("Pick at least one day", editor.validate(dayTimeConfig(LocalTime.of(8, 0), emptySet())))
        assertNull(editor.validate(editor.defaultConfig))
    }

    @Test fun `default config builds a real trigger`() {
        val t = DayTimeTrigger.fromConfig(editor.defaultConfig, object : AlarmScheduler {
            override fun canScheduleExact() = true
            override fun set(requestCode: Int, atMillis: Long) = Unit
            override fun cancel(requestCode: Int) = Unit
        }) {}
        assertEquals(editor.defaultConfig, t.config)
    }

    @Test fun `time and all seven days are on screen and a tap toggles a day`() {
        var cfg: JsonObject by mutableStateOf(dayTimeConfig(LocalTime.of(22, 0), weekdays))
        rule.setContent { AppTheme { editor.form(cfg) { cfg = it } } }
        rule.onNodeWithText("22:00").assertIsDisplayed()
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("Wed").performClick()
        assertEquals("22:00 · Mon, Tue, Wed", editor.summary(cfg))
        rule.onNodeWithText("Tue").performClick()
        assertEquals("22:00 · Mon, Wed", editor.summary(cfg))
    }
}
