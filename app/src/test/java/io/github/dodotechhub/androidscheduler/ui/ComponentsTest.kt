package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.material3.Text
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ComponentsTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `icon button has a 48 dp target and a spoken description`() {
        var clicked = false
        rule.setContent { AppTheme { AppIconButton(Icons.Filled.Delete, "Delete macro Night mode", { clicked = true }) } }
        val node = rule.onNodeWithContentDescription("Delete macro Night mode")
        node.assertContentDescriptionEquals("Delete macro Night mode")
        rule.assertClickablesAccessible()
        node.assertTouchTargetAtLeast48dp(rule)
        node.performClick()
        assertTrue(clicked)
    }

    @Test fun `object screen puts sections on one screen with a labelled back button`() {
        var back = false
        rule.setContent {
            AppTheme {
                ObjectScreen("Day/Time", onBack = { back = true }) {
                    item { Section("When") { Text("07:30") } }
                    item { Section("Days") { Text("Mon, Fri") } }
                }
            }
        }
        rule.onNodeWithText("Day/Time").assertIsDisplayed()
        rule.assertClickablesAccessible()
        rule.onNodeWithText("When").assertIsDisplayed()
        rule.onNodeWithText("Days").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").performClick()
        assertTrue(back)
    }

    @Test fun `category icon is hidden from screen readers`() {
        rule.setContent { AppTheme { CategoryIcon(Category.TimeSchedule) } }
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)).assertCountEquals(0)
    }
}
