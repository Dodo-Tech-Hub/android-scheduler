package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue

/** Fails when the node's touch area (layout bounds grown to the minimum interactive size) is under 48 x 48 dp. */
fun SemanticsNodeInteraction.assertTouchTargetAtLeast48dp(rule: ComposeTestRule) {
    val b = fetchSemanticsNode().touchBoundsInRoot
    val min = with(rule.density) { 48.dp.toPx() } - 0.5f
    assertTrue("touch area ${b.width} x ${b.height} px is under 48 dp", b.width >= min && b.height >= min)
}

/**
 * Every clickable node must have a 48 x 48 dp touch area and a spoken label (content description or text).
 * Stands in for the Compose accessibility checks, which report nothing under Robolectric (see TmpNegative check in design.md).
 */
fun ComposeTestRule.assertClickablesAccessible() {
    val nodes = onAllNodes(hasClickAction()).fetchSemanticsNodes()
    assertTrue("no clickable nodes to check", nodes.isNotEmpty())
    val min = with(density) { 48.dp.toPx() } - 0.5f
    for (n in nodes) {
        val b = n.touchBoundsInRoot
        assertTrue("node ${n.id}: touch area ${b.width} x ${b.height} px is under 48 dp", b.width >= min && b.height >= min)
        val labelled = SemanticsProperties.ContentDescription in n.config || SemanticsProperties.Text in n.config
        assertTrue("node ${n.id}: clickable without a content description or text", labelled)
    }
}
