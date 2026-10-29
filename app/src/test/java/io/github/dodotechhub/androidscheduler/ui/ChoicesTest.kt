package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ChoicesTest {
    @get:Rule val rule = createComposeRule()
    private val modes = listOf("Turn on", "Turn off", "Toggle")
    private val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    @Test fun `segmented choice shows every option and one tap selects`() {
        var picked by mutableStateOf("Turn on")
        rule.setContent { AppTheme { ChoiceRow(modes, picked, { picked = it }, { it }) } }
        modes.forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.assertClickablesAccessible()
        rule.onNode(hasText("Turn off") and hasClickAction()).assertTouchTargetAtLeast48dp(rule)
        rule.onNodeWithText("Turn off").performClick()
        assertEquals("Turn off", picked)
        rule.onNodeWithText("Turn off").assertIsSelected()
    }

    @Test fun `long labels fall back to a radio list that still shows every option`() {
        var picked by mutableStateOf("Only when charging")
        val long = listOf("Only when charging", "Only on battery power", "Always")
        rule.setContent { AppTheme { ChoiceRow(long, picked, { picked = it }, { it }) } }
        long.forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("Always").performClick()
        assertEquals("Always", picked)
    }

    @Test fun `more than four options are refused`() {
        try {
            rule.setContent { ChoiceRow(listOf("a", "b", "c", "d", "e"), "a", {}, { it }) }
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) { /* expected */ }
    }

    @Test fun `weekday chips are all visible and each tap toggles one`() {
        var picked by mutableStateOf(setOf("Mon"))
        rule.setContent {
            AppTheme { MultiChoiceRow(days, picked, { picked = if (it in picked) picked - it else picked + it }, { it }) }
        }
        days.forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.assertClickablesAccessible()
        rule.onNode(hasText("Tue") and hasClickAction()).assertTouchTargetAtLeast48dp(rule)
        rule.onNodeWithText("Tue").performClick()
        rule.onNodeWithText("Mon").performClick()
        assertEquals(setOf("Tue"), picked)
    }
}
