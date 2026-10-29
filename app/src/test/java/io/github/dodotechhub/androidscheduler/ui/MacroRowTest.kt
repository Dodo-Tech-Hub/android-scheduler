package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MacroRowTest {
    @get:Rule val rule = createComposeRule()
    private val cats = listOf(Category.TimeSchedule, Category.Connectivity)

    @Test fun `row shows name and categories, with labelled switch and delete`() {
        var enabled: Boolean? = null
        var deleted = false
        rule.setContent {
            AppTheme { MacroRow("Night mode", false, true, cats, { enabled = it }, { deleted = true }, {}) }
        }
        rule.onNodeWithText("Night mode").assertIsDisplayed()
        rule.assertClickablesAccessible()
        rule.onNodeWithText("Time and schedule · Connectivity").assertIsDisplayed()
        rule.onNodeWithContentDescription("Turn on macro Night mode").performClick()
        assertEquals(true, enabled)
        val delete = rule.onNodeWithContentDescription("Delete macro Night mode")
        delete.assertTouchTargetAtLeast48dp(rule)
        delete.performClick()
        assertTrue(deleted)
    }

    @Test fun `tapping the name opens the macro but the switch does not`() {
        var opened = 0
        var enabled = false
        rule.setContent { AppTheme { MacroRow("Night mode", false, true, cats, { enabled = it }, {}, { opened++ }) } }
        rule.onNodeWithContentDescription("Turn on macro Night mode").performClick()
        assertEquals(0, opened)
        assertEquals(true, enabled)
        rule.onNodeWithText("Night mode").performClick()
        assertEquals(1, opened)
    }

    @Test fun `macro with an error cannot be switched on`() {
        rule.setContent { AppTheme { MacroRow("Broken", false, false, cats, {}, {}, {}) } }
        rule.onNodeWithContentDescription("Turn on macro Broken").assertIsNotEnabled()
    }
}
