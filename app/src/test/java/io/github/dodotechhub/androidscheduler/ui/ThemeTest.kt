package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private fun contrast(a: Color, b: Color): Double {
    val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
    return (hi + 0.05) / (lo + 0.05)
}

/** Text/icon colors against the surface they sit on. */
private fun ColorScheme.pairs() = mapOf(
    "onBackground/background" to (onBackground to background),
    "onSurface/surface" to (onSurface to surface),
    "onSurfaceVariant/surface" to (onSurfaceVariant to surface),
    "onPrimary/primary" to (onPrimary to primary),
    "onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer),
    "onSecondaryContainer/secondaryContainer" to (onSecondaryContainer to secondaryContainer),
    "onError/error" to (onError to error),
    "error/surface" to (error to surface),
    "primary/surface" to (primary to surface),
)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ThemeTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `text and icon colors reach 4_5 to 1 in both schemes`() {
        for ((name, scheme) in mapOf("light" to LightColors, "dark" to DarkColors)) {
            for ((pair, c) in scheme.pairs()) {
                assertTrue("$name $pair is ${contrast(c.first, c.second)}", contrast(c.first, c.second) >= 4.5)
            }
        }
    }

    private fun renderedScheme(): ColorScheme {
        lateinit var scheme: ColorScheme
        rule.setContent {
            AppTheme {
                scheme = MaterialTheme.colorScheme
                Text("Hello")
                Button({}) { Text("Press") }
            }
        }
        rule.onNodeWithText("Hello").assertIsDisplayed()
        return scheme
    }

    @Test @Config(qualifiers = "notnight") fun `light mode uses the light scheme with accessible controls`() {
        assertEquals(LightColors.surface, renderedScheme().surface)
        rule.assertClickablesAccessible()
    }

    @Test @Config(qualifiers = "night") fun `dark mode uses the dark scheme with accessibility checks`() {
        assertEquals(DarkColors.surface, renderedScheme().surface)
        rule.assertClickablesAccessible()
    }

    private fun schemeFor(mode: ThemeMode): ColorScheme {
        lateinit var scheme: ColorScheme
        rule.setContent { AppTheme(mode) { scheme = MaterialTheme.colorScheme; Text("Hi") } }
        rule.onNodeWithText("Hi").assertIsDisplayed()
        return scheme
    }

    @Test @Config(qualifiers = "night") fun `light mode ignores a dark system`() {
        assertEquals(LightColors.surface, schemeFor(ThemeMode.LIGHT).surface)
    }

    @Test @Config(qualifiers = "notnight") fun `dark mode ignores a light system`() {
        assertEquals(DarkColors.surface, schemeFor(ThemeMode.DARK).surface)
    }

    @Test @Config(qualifiers = "night") fun `auto follows the system`() {
        assertEquals(DarkColors.surface, schemeFor(ThemeMode.AUTO).surface)
    }
}
