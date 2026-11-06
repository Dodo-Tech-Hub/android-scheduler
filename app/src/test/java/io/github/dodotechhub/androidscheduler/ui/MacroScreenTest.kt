package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.dodotechhub.androidscheduler.action.WifiAction
import io.github.dodotechhub.androidscheduler.action.wifiEditor
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import io.github.dodotechhub.androidscheduler.trigger.dayTimeEditor
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w411dp-h2400dp")
class MacroScreenTest {
    @get:Rule val rule = createComposeRule()
    private val editors = EditorRegistry().also {
        it.register(Kind.Trigger, dayTimeEditor())
        it.register(Kind.Action, wifiEditor())
    }
    private val dayTime = dayTimeEditor()

    private fun draft() = MacroDraft.empty().also {
        it.name = "Night mode"
        it.add(Kind.Trigger, DayTimeTrigger.TYPE, dayTime.defaultConfig)
        it.add(Kind.Action, WifiAction.TYPE, buildJsonObject { put("mode", "OFF") })
        it.add(Kind.Action, WifiAction.TYPE, buildJsonObject { put("mode", "TOGGLE") })
    }

    private fun show(d: MacroDraft, onAdd: (Kind, ItemEditor) -> Unit = { _, _ -> }, onSave: () -> Unit = {}, message: String? = null) =
        rule.setContent { AppTheme { MacroScreen(d, editors, message, {}, onSave, {}, { _, _ -> }, onAdd) } }

    @Test fun `sections show items with summaries`() {
        show(draft())
        listOf("Name", "Triggers", "Constraints", "Actions").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("08:00 · Every day").assertIsDisplayed()
        rule.onNodeWithText("Turn off Wi-Fi").assertIsDisplayed()
    }

    @Test fun `macro screen has no home bar`() {
        show(draft())
        rule.onAllNodesWithText("Logs").assertCountEquals(0)
    }

    @Test fun `constraints section says none are available and has no add control`() {
        show(draft())
        rule.onNodeWithText("No constraints are available yet.").assertIsDisplayed()
        rule.onAllNodesWithText("Add constraint").assertCountEquals(0)
    }

    @Test fun `add picks a type and reports it`() {
        var added: Pair<Kind, String>? = null
        show(draft(), onAdd = { k, e -> added = k to e.typeId })
        rule.onNodeWithContentDescription("Add action Wi-Fi").performClick()
        assertEquals(Kind.Action to WifiAction.TYPE, added)
    }

    @Test fun `move down reorders and remove drops the item`() {
        val d = draft()
        show(d)
        val first = d.items(Kind.Action)[0].key
        rule.onAllNodesWithContentDescription("Move action Wi-Fi down")[0].performClick()
        assertEquals(first, d.items(Kind.Action)[1].key)
        rule.onAllNodesWithContentDescription("Remove action Wi-Fi")[0].performClick()
        assertEquals(1, d.items(Kind.Action).size)
    }

    @Test fun `save and message show`() {
        var saved = 0
        show(draft(), onSave = { saved++ }, message = "Add at least one trigger")
        rule.onNodeWithText("Add at least one trigger").assertIsDisplayed()
        rule.onNodeWithText("Save").performClick()
        assertEquals(1, saved)
    }

    @Test fun `every clickable is labelled and at least 48 dp`() {
        show(draft())
        rule.assertClickablesAccessible()
    }

    @Test fun `stored macro offers delete with its name`() {
        val stored = MacroDraft.from(
            io.github.dodotechhub.androidscheduler.engine.Macro("1", "Night mode", false, listOf(io.github.dodotechhub.androidscheduler.engine.UnknownTrigger("x", buildJsonObject {}))),
        )
        show(stored)
        rule.onNodeWithContentDescription("Delete macro Night mode").assertIsDisplayed()
        rule.onNodeWithText("x").assertIsDisplayed() // unknown type listed by its id
    }
}
