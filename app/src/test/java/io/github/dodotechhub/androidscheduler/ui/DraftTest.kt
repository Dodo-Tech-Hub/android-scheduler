package io.github.dodotechhub.androidscheduler.ui

import io.github.dodotechhub.androidscheduler.engine.MacroRepository
import io.github.dodotechhub.androidscheduler.engine.MacroStorage
import io.github.dodotechhub.androidscheduler.engine.UnknownAction
import io.github.dodotechhub.androidscheduler.engine.testRegistry
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DraftTest {
    @get:Rule val tmp = TemporaryFolder()
    private val registry = testRegistry()
    private val editors = EditorRegistry()
    private val empty = JsonObject(emptyMap())
    private fun file() = File(tmp.root, "macros.json")
    private fun repo() = MacroRepository(MacroStorage(file(), registry))

    private fun draft(name: String = "Night") = MacroDraft.empty().also {
        it.name = name
        it.add(Kind.Trigger, "fake.trigger", empty)
    }

    @Test fun `add remove and move keep order`() {
        val d = draft()
        val a = d.add(Kind.Action, "fake.action", buildJsonObject { put("n", "A") })
        val b = d.add(Kind.Action, "fake.action", buildJsonObject { put("n", "B") })
        d.move(Kind.Action, a.key, +1)
        assertEquals(listOf(b.key, a.key), d.items(Kind.Action).map { it.key })
        d.move(Kind.Action, a.key, +1) // already last
        assertEquals(listOf(b.key, a.key), d.items(Kind.Action).map { it.key })
        d.remove(Kind.Action, b.key)
        assertEquals(listOf(a.key), d.items(Kind.Action).map { it.key })
    }

    @Test fun `setConfig replaces only that item`() {
        val d = draft()
        val a = d.add(Kind.Action, "fake.action", empty)
        val cfg = buildJsonObject { put("mode", "OFF") }
        d.setConfig(Kind.Action, a.key, cfg)
        assertEquals(cfg, d.item(Kind.Action, a.key).config)
        assertEquals(empty, d.item(Kind.Trigger, d.items(Kind.Trigger).single().key).config)
    }

    @Test fun `no trigger is refused and nothing is stored`() {
        val repo = repo()
        val d = MacroDraft.empty().also { it.name = "x" }
        assertEquals("Add at least one trigger", d.save(registry, editors, repo))
        assertTrue(repo.macros.value.isEmpty())
        assertFalse(file().exists())
    }

    @Test fun `blank name is refused`() {
        assertEquals("Give the macro a name", draft("  ").save(registry, editors, repo()))
    }

    @Test fun `invalid item message blocks save`() {
        editors.register(Kind.Action, ItemEditor("fake.action", "Fake", empty, { "" }, { "Pick at least one day" }) { _, _ -> })
        val d = draft().also { it.add(Kind.Action, "fake.action", empty) }
        assertEquals("Pick at least one day", d.save(registry, editors, repo()))
    }

    @Test fun `new macro is saved off with its items`() {
        val repo = repo()
        val d = draft().also { it.add(Kind.Action, "fake.action", empty) }
        assertNull(d.save(registry, editors, repo))
        val m = repo.macros.value.single()
        assertEquals("Night", m.name)
        assertFalse(m.enabled)
        assertEquals(1, m.triggers.size)
        assertEquals(1, m.actions.size)
    }

    @Test fun `editing keeps id and enabled state`() {
        val repo = repo()
        assertNull(draft().save(registry, editors, repo))
        val id = repo.macros.value.single().id
        repo.setEnabled(id, true)
        val d = MacroDraft.from(repo.macros.value.single())
        d.name = "Renamed"
        assertNull(d.save(registry, editors, repo))
        val m = repo.macros.value.single()
        assertEquals(id, m.id)
        assertEquals("Renamed", m.name)
        assertTrue(m.enabled)
    }

    @Test fun `unknown item is kept and macro stays off`() {
        val repo = repo()
        val d = draft().also { it.add(Kind.Action, "future.thing", buildJsonObject { put("k", 1) }) }
        assertNull(d.save(registry, editors, repo))
        val m = repo.macros.value.single()
        assertTrue(m.actions.single() is UnknownAction)
        assertEquals(buildJsonObject { put("k", 1) }, m.actions.single().config)
        assertFalse(m.enabled)
        assertNotNull(m.error)
    }

    @Test fun `newer stored data refuses save and keeps the draft`() {
        val repo = repo()
        file().writeText("""{"version": 99, "macros": []}""")
        val d = draft()
        assertEquals("Saved data is from a newer version of the app, so changes cannot be saved.", d.save(registry, editors, repo))
        assertEquals("Night", d.name)
        assertEquals("""{"version": 99, "macros": []}""", file().readText())
    }

    @Test fun `unsaved draft leaves storage untouched`() {
        val repo = repo()
        assertNull(draft().save(registry, editors, repo))
        val before = file().readText()
        MacroDraft.from(repo.macros.value.single()).also { it.name = "Changed"; it.remove(Kind.Trigger, it.items(Kind.Trigger).single().key) }
        assertEquals(before, file().readText())
    }
}
