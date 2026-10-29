package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTest {
    private fun contrast(a: Color, b: Color): Double {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test fun `every category has an icon and a light and dark color`() {
        for (c in Category.values()) {
            assertNotNull(c.icon)
            assertTrue("${c.name} label", c.label.isNotBlank())
            assertTrue("${c.name} colors differ by theme", c.color(false) != c.color(true))
        }
    }

    @Test fun `category colors stand out from the surface in their theme`() {
        for (c in Category.values()) {
            assertTrue("${c.name} light", contrast(c.color(false), LightColors.surface) >= 4.5)
            assertTrue("${c.name} dark", contrast(c.color(true), DarkColors.surface) >= 4.5)
        }
    }

    @Test fun `category looks are unique`() {
        assertEquals(Category.values().size, Category.values().map { it.color(false) }.toSet().size)
        assertEquals(Category.values().size, Category.values().map { it.icon }.toSet().size)
    }
}
