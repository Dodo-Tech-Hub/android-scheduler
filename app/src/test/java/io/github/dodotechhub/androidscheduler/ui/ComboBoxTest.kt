package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ComboBoxTest {
    @get:Rule val rule = createComposeRule()
    private val types = listOf("Battery Level", "Day/Time", "Wi-Fi State", "Bluetooth Event", "Battery Saver State")
    private var picked by mutableStateOf<String?>("Day/Time")

    private fun show() = rule.setContent {
        AppTheme { ComboBox(types, picked, { picked = it }, { it }, "Trigger type") }
    }

    @Test fun `current value is shown in the field`() {
        show()
        rule.onNodeWithText("Day/Time").assertIsDisplayed()
        rule.assertClickablesAccessible()
    }

    // The popup does not lay out under Robolectric (zero-size window), so the filter is tested as a function
    // and the one-tap pick is checked on the device (task 3.3 walk).
    @Test fun `typing bat filters the list`() {
        assertEquals(listOf("Battery Level", "Battery Saver State"), comboOptions(types, "Day/Time", "bat") { it })
        assertEquals(types, comboOptions(types, "Day/Time", "Day/Time") { it })
        assertEquals(emptyList<String>(), comboOptions(types, "Day/Time", "zzz") { it })
    }

    @Test fun `free text is not accepted as a value`() {
        show()
        typeQuery("zzz")
        rule.onNodeWithText("zzz").assertExists()
        assertEquals("Day/Time", picked)
    }

    private fun typeQuery(q: String) {
        rule.onNode(androidx.compose.ui.test.hasSetTextAction()).performTextReplacement(q)
    }
}
