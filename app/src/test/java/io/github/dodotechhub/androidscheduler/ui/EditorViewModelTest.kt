package io.github.dodotechhub.androidscheduler.ui

import io.github.dodotechhub.androidscheduler.engine.MacroRepository
import io.github.dodotechhub.androidscheduler.engine.MacroStorage
import io.github.dodotechhub.androidscheduler.engine.testRegistry
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class EditorViewModelTest {
    @get:Rule val tmp = TemporaryFolder()
    private val registry = testRegistry()
    private val empty = JsonObject(emptyMap())
    private val editors = EditorRegistry().also {
        it.register(Kind.Trigger, ItemEditor("fake.trigger", "Fake trigger", empty, { "" }) { _, _ -> })
        it.register(Kind.Action, ItemEditor("fake.action", "Fake action", empty, { "" }) { _, _ -> })
    }
    private fun repo() = MacroRepository(MacroStorage(File(tmp.root, "macros.json"), registry))

    @Test fun `tab starts on Macros and can switch`() {
        val vm = EditorViewModel()
        assertEquals(Tab.Macros, vm.tab)
        vm.selectTab(Tab.Logs)
        assertEquals(Tab.Logs, vm.tab)
        vm.newMacro()
        vm.back()
        assertEquals(Tab.Logs, vm.tab) // returning from the editor keeps the tab
        vm.selectTab(Tab.Permissions)
        assertEquals(Tab.Permissions, vm.tab)
    }

    @Test fun `new macro opens the edit screen and back drops the draft`() {
        val vm = EditorViewModel()
        vm.newMacro()
        assertEquals(listOf(Dest.Macros, Dest.Edit), vm.stack)
        assertNotNull(vm.draft)
        vm.back()
        assertEquals(listOf(Dest.Macros), vm.stack)
        assertNull(vm.draft)
    }

    @Test fun `adding opens the item and back from the item keeps the draft`() {
        val vm = EditorViewModel()
        vm.newMacro()
        vm.add(Kind.Action, editors.types(Kind.Action).single())
        val item = vm.stack.last() as Dest.Item
        assertEquals(Kind.Action, item.kind)
        vm.back()
        assertEquals(Dest.Edit, vm.stack.last())
        assertEquals(1, vm.draft!!.items(Kind.Action).size)
    }

    @Test fun `back on the list does nothing`() {
        val vm = EditorViewModel()
        vm.back()
        assertEquals(listOf(Dest.Macros), vm.stack)
    }

    @Test fun `failed save keeps the screen and shows what is missing`() {
        val vm = EditorViewModel()
        val repo = repo()
        vm.newMacro()
        assertNull(vm.message(editors))
        vm.draft!!.name = "Night"
        assertFalse(vm.save(registry, editors, repo))
        assertEquals("Add at least one trigger", vm.message(editors))
        vm.add(Kind.Trigger, editors.types(Kind.Trigger).single())
        vm.back()
        assertNull(vm.message(editors)) // clears once the draft is fixed
        assertTrue(repo.macros.value.isEmpty())
    }

    @Test fun `save stores the macro and returns to the list`() {
        val vm = EditorViewModel()
        val repo = repo()
        vm.newMacro()
        vm.draft!!.name = "Night"
        vm.add(Kind.Trigger, editors.types(Kind.Trigger).single())
        vm.back()
        assertTrue(vm.save(registry, editors, repo))
        assertEquals(listOf(Dest.Macros), vm.stack)
        assertEquals("Night", repo.macros.value.single().name)
    }

    @Test fun `delete removes the stored macro`() {
        val vm = EditorViewModel()
        val repo = repo()
        vm.newMacro()
        vm.draft!!.name = "Night"
        vm.add(Kind.Trigger, editors.types(Kind.Trigger).single())
        vm.back()
        vm.save(registry, editors, repo)
        vm.open(repo.macros.value.single())
        vm.delete(repo)
        assertTrue(repo.macros.value.isEmpty())
        assertEquals(listOf(Dest.Macros), vm.stack)
    }
}
