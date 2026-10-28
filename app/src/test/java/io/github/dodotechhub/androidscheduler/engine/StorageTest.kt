package io.github.dodotechhub.androidscheduler.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StorageTest {
    @get:Rule val tmp = TemporaryFolder()
    private val reg = testRegistry()
    private fun file() = java.io.File(tmp.root, "macros.json")
    private fun macro(id: String, enabled: Boolean = false) =
        Macro(id, "Macro $id", enabled, listOf(FakeTrigger()), listOf(FakeConstraint(true)), listOf(FakeAction()))

    @Test fun `round trip keeps ids, names, enabled and types`() {
        val s = MacroStorage(file(), reg)
        s.save(listOf(macro("a", true), macro("b")))
        val r = s.load()
        assertEquals(listOf("a", "b"), r.macros.map { it.id })
        assertEquals(listOf(true, false), r.macros.map { it.enabled })
        assertEquals("fake.action", r.macros[0].actions.single().typeId)
        assertTrue(r.errors.isEmpty())
    }

    @Test fun `one corrupt macro among three does not block others and survives save`() {
        val s = MacroStorage(file(), reg)
        s.save(listOf(macro("a"), macro("b"), macro("c")))
        file().writeText(file().readText().replace("\"id\": \"b\"", "\"idx\": \"b\""))
        val r = s.load()
        assertEquals(listOf("a", "c"), r.macros.map { it.id })
        assertTrue(r.errors.single().contains("Macro b"))
        s.save(r.macros, r.unreadable)
        assertTrue(file().readText().contains("\"idx\""))
    }

    @Test fun `unknown type id loads disabled with error and keeps config`() {
        val s = MacroStorage(file(), reg)
        s.save(listOf(macro("a", true)))
        file().writeText(file().readText().replace("fake.action", "gone.action"))
        val r = s.load()
        assertFalse(r.macros.single().enabled)
        assertTrue(r.macros.single().error!!.contains("gone.action"))
        s.save(r.macros)
        assertTrue(file().readText().contains("gone.action"))
    }

    @Test fun `newer version loads nothing and is not overwritten`() {
        file().writeText("""{"version": 99, "macros": []}""")
        val s = MacroStorage(file(), reg)
        assertTrue(s.load().newerVersion)
        assertThrows(IllegalStateException::class.java) { s.save(listOf(macro("a"))) }
        assertTrue(file().readText().contains("99"))
    }

    @Test fun `damaged file is backed up before it can be overwritten`() {
        file().writeText("{not json")
        val s = MacroStorage(file(), reg)
        assertTrue(s.load().errors.single().contains("macros.json.bad"))
        s.save(listOf(macro("a")))
        assertEquals("{not json", java.io.File(tmp.root, "macros.json.bad").readText())
    }

    @Test fun `repository changes are on disk when call returns`() {
        val repo = MacroRepository(MacroStorage(file(), reg))
        repo.create(macro("a")); repo.create(macro("b"))
        repo.setEnabled("a", true)
        repo.delete("b")
        val reloaded = MacroRepository(MacroStorage(file(), reg)).macros.value
        assertEquals(listOf("a"), reloaded.map { it.id })
        assertTrue(reloaded.single().enabled)
    }
}
