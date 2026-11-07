package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w411dp-h2400dp")
class SettingsScreenTest {
    @get:Rule val rule = createComposeRule()

    private var mode = ThemeMode.AUTO
    private var boot = true
    private var cleared = 0
    private var link: String? = null

    private fun show(logCount: Int = 35) = rule.setContent {
        AppTheme {
            SettingsScreen(mode, { mode = it }, boot, { boot = it }, logCount, { cleared++ }, "0.1.0", { link = it }, {})
        }
    }

    @Test fun `picking a theme calls back`() {
        show()
        // Light, not Dark: Robolectric's window is narrower than the w411dp layout, so a touch on the right-most segment is dropped.
        rule.onNodeWithText("Light").performClick()
        assertEquals(ThemeMode.LIGHT, mode)
    }

    @Test fun `start after reboot row toggles`() {
        show()
        rule.onNodeWithText("Start after reboot").performClick()
        assertEquals(false, boot)
    }

    @Test fun `clear needs a confirm and cancel keeps the log`() {
        show()
        rule.onNodeWithText("Clear run log").performScrollTo().performClick()
        rule.onNodeWithText("Remove all 35 entries?").performScrollTo()
        rule.onNodeWithText("Cancel").performClick()
        assertEquals(0, cleared)
        rule.onNodeWithText("Clear run log").performClick()
        rule.onNodeWithText("Clear").performClick()
        assertEquals(1, cleared)
    }

    @Test fun `empty log disables clear`() {
        show(logCount = 0)
        rule.onNodeWithText("Clear run log").performScrollTo().assertIsNotEnabled()
    }

    @Test fun `about shows version and opens releases`() {
        show()
        rule.onNodeWithText("Version 0.1.0").performScrollTo()
        rule.onNodeWithText("Releases").performScrollTo().performClick()
        assertEquals(RELEASES_URL, link)
    }
}
