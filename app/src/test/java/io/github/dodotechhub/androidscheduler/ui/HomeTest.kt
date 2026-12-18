package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.dodotechhub.androidscheduler.engine.LogEntry
import io.github.dodotechhub.androidscheduler.engine.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w411dp-h891dp")
class HomeTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `both tab labels show, selection is marked and a tap switches`() {
        var tab by mutableStateOf(Tab.Macros)
        rule.setContent { AppTheme { HomeBar(tab) { tab = it } } }
        rule.onNodeWithText("Macros").assertIsDisplayed().assertIsSelected()
        rule.onNodeWithText("Logs").assertIsDisplayed().assertIsNotSelected()
        rule.onNodeWithText("Settings").assertIsDisplayed().assertIsNotSelected()
        rule.onNodeWithText("Logs").performClick()
        assertEquals(Tab.Logs, tab)
        rule.onNodeWithText("Logs").assertIsSelected()
        rule.assertClickablesAccessible()
    }

    @Test fun `floating button is labelled and reports taps`() {
        var taps = 0
        rule.setContent { AppTheme { NewMacroButton { taps++ } } }
        rule.onNodeWithContentDescription("New macro").performClick()
        assertEquals(1, taps)
        rule.assertClickablesAccessible()
    }

    @Test fun `last row stays clear of the floating button`() {
        var switched = 0
        rule.setContent {
            AppTheme {
                ObjectScreen("Macros", bottomBar = { HomeBar(Tab.Macros) {} }, floatingActionButton = { NewMacroButton {} }) {
                    rows(12) { switched++ }
                }
            }
        }
        rule.onNode(hasScrollAction()).performScrollToIndex(11)
        val fab = rule.onNodeWithContentDescription("New macro").fetchSemanticsNode().boundsInRoot
        val last = rule.onNodeWithContentDescription("Turn on macro Macro 11").fetchSemanticsNode().boundsInRoot
        assertTrue("last row (bottom ${last.bottom}) is under the button (top ${fab.top})", last.bottom <= fab.top || last.right <= fab.left)
        rule.onNodeWithContentDescription("Turn on macro Macro 11").performClick()
        assertEquals(1, switched)
    }

    private fun LazyListScope.rows(n: Int, onSwitch: () -> Unit) {
        items(n) { i ->
            MacroRow("Macro $i", false, true, emptyList(), { onSwitch() }, {}, {}, {}, Modifier.testTag("row$i"))
        }
    }

    private fun log(vararg e: LogEntry) = e.toList()

    @Test fun `log lists newest first with plain outcomes`() {
        val entries = log(
            LogEntry(1_000, "Early", Outcome.RAN),
            LogEntry(2_000, "Middle", Outcome.SKIPPED_BY_CONSTRAINT),
            LogEntry(3_000, "Late", Outcome.ACTION_FAILED, "wifi: system refused Wi-Fi change"),
        )
        rule.setContent { AppTheme { LogScreen(entries) } }
        rule.onNodeWithText("Ran").assertIsDisplayed()
        rule.onNodeWithText("Skipped: a condition was not met").assertIsDisplayed()
        rule.onNodeWithText("Action failed: wifi: system refused Wi-Fi change").assertIsDisplayed()
        val tops = listOf("Late", "Middle", "Early").map { rule.onNodeWithText(it).fetchSemanticsNode().boundsInRoot.top }
        assertEquals(tops.sorted(), tops)
    }

    @Test fun `export button calls back and is absent without a handler`() {
        var exported = 0
        rule.setContent { AppTheme { LogScreen(emptyList(), onExport = { exported++ }) } }
        rule.onNodeWithContentDescription("Export log").performClick()
        assertEquals(1, exported)
    }

    @Test fun `no export button without a handler`() {
        rule.setContent { AppTheme { LogScreen(emptyList()) } }
        rule.onNodeWithContentDescription("Export log").assertDoesNotExist()
    }

    @Test fun `empty log says nothing has run`() {
        rule.setContent { AppTheme { LogScreen(emptyList()) } }
        rule.onNodeWithText("Nothing has run yet.").assertIsDisplayed()
    }

    @Test fun `outcome text`() {
        assertEquals("Ran", outcomeText(LogEntry(0, "m", Outcome.RAN)))
        assertEquals("Ran: triggered by battery.level", outcomeText(LogEntry(0, "m", Outcome.RAN, "battery.level")))
        assertEquals("Action failed", outcomeText(LogEntry(0, "m", Outcome.ACTION_FAILED)))
        assertEquals("Action failed: why", outcomeText(LogEntry(0, "m", Outcome.ACTION_FAILED, "why")))
    }
}
