package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w411dp-h891dp")
class PermissionsScreenTest {
    @get:Rule val rule = createComposeRule()
    private val rows = listOf(
        PermissionRowState("n", "Notifications", "Lets macros show notifications", allowed = true),
        PermissionRowState("b", "Unrestricted battery use", "Keeps macros running", allowed = false),
    )

    @Test fun `both statuses show as text and only a not-allowed row has a button`() {
        val asked = mutableListOf<String>()
        rule.setContent { AppTheme { PermissionsScreen(rows, { asked += it }) } }
        rule.onNodeWithText("Allowed").assertIsDisplayed()
        rule.onNodeWithText("Not allowed").assertIsDisplayed()
        assertEquals(1, rule.onAllNodesWithText("Allow").fetchSemanticsNodes().size)
        rule.onNodeWithContentDescription("Allow Unrestricted battery use").performClick()
        assertEquals(listOf("b"), asked)
        rule.assertClickablesAccessible()
    }

    @Test fun `button speaks the permission name and the note names restricted settings`() {
        rule.setContent { AppTheme { PermissionsScreen(listOf(PermissionRowState("n", "Notifications", "r", false)), {}) } }
        rule.onNodeWithContentDescription("Allow Notifications").assertIsDisplayed()
        rule.onNodeWithContentDescription("Notifications: Not allowed").assertIsDisplayed()
        rule.onNodeWithText(RESTRICTED_SETTINGS_NOTE).assertIsDisplayed()
    }

    @Test fun `no floating plus button on the tab`() {
        rule.setContent { AppTheme { PermissionsScreen(rows, {}, bottomBar = { HomeBar(Tab.Permissions) {} }) } }
        assertEquals(0, rule.onAllNodesWithContentDescription("New macro").fetchSemanticsNodes().size)
        rule.onNode(hasText("Permissions") and hasClickAction()).assertIsSelected()
    }
}
