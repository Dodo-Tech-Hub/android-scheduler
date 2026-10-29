package io.github.dodotechhub.androidscheduler.ui

import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class EditorRegistryTest {
    private val empty = JsonObject(emptyMap())
    private fun editor(id: String, label: String) = ItemEditor(id, label, empty, { "summary of $id" }) { _, _ -> }

    @Test fun `types are listed by label per kind`() {
        val r = EditorRegistry()
        r.register(Kind.Action, editor("b", "Zebra"))
        r.register(Kind.Action, editor("a", "Apple"))
        r.register(Kind.Trigger, editor("t", "Time"))
        assertEquals(listOf("Apple", "Zebra"), r.types(Kind.Action).map { it.label })
        assertEquals(listOf("Time"), r.types(Kind.Trigger).map { it.label })
        assertEquals(emptyList<ItemEditor>(), r.types(Kind.Constraint))
    }

    @Test fun `type without editor falls back to its id`() {
        val r = EditorRegistry()
        assertNull(r.get(Kind.Action, "x"))
        assertEquals("x", r.label(Kind.Action, "x"))
        assertEquals("x", r.summary(Kind.Action, DraftItem(0, "x", empty)))
    }

    @Test fun `summary comes from the editor`() {
        val r = EditorRegistry().also { it.register(Kind.Action, editor("a", "A")) }
        assertEquals("summary of a", r.summary(Kind.Action, DraftItem(0, "a", empty)))
    }

    @Test fun `duplicate registration is refused`() {
        val r = EditorRegistry().also { it.register(Kind.Action, editor("a", "A")) }
        assertThrows(IllegalArgumentException::class.java) { r.register(Kind.Action, editor("a", "Again")) }
    }
}
