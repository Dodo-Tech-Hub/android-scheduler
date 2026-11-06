package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.MacroRepository
import io.github.dodotechhub.androidscheduler.engine.TypeRegistry

sealed interface Dest {
    data object Macros : Dest
    data object Edit : Dest
    data class Item(val kind: Kind, val key: Int) : Dest
}

/** Screen stack and the macro draft. Lives in a ViewModel so both survive a rotation; leaving the macro screen drops the draft. */
class EditorViewModel : ViewModel() {
    var stack by mutableStateOf<List<Dest>>(listOf(Dest.Macros))
        private set
    var draft by mutableStateOf<MacroDraft?>(null)
        private set
    /** Selected home tab; kept here so a rotation keeps it. */
    var tab by mutableStateOf(Tab.Macros)
        private set
    /** True after a Save attempt, so the missing-piece message shows (and clears itself as the draft is fixed). */
    var tried by mutableStateOf(false)
        private set
    var storageError by mutableStateOf<String?>(null)
        private set

    fun selectTab(t: Tab) {
        tab = t
    }

    fun newMacro() = start(MacroDraft.empty())

    fun open(macro: Macro) = start(MacroDraft.from(macro))

    private fun start(d: MacroDraft) {
        draft = d
        tried = false
        storageError = null
        stack = listOf(Dest.Macros, Dest.Edit)
    }

    fun openItem(kind: Kind, key: Int) {
        stack = stack + Dest.Item(kind, key)
    }

    /** Adds a new item with the type's defaults and opens its settings. */
    fun add(kind: Kind, editor: ItemEditor) {
        val item = checkNotNull(draft).add(kind, editor.typeId, editor.defaultConfig)
        openItem(kind, item.key)
    }

    fun back() {
        if (stack.size <= 1) return
        if (stack.last() == Dest.Edit) draft = null
        stack = stack.dropLast(1)
    }

    /** True when saved and the list is showing again. */
    fun save(registry: TypeRegistry, editors: EditorRegistry, repo: MacroRepository): Boolean {
        val d = draft ?: return false
        tried = true
        if (d.problem(editors) != null) return false
        storageError = d.save(registry, editors, repo)
        if (storageError != null) return false
        finish()
        return true
    }

    fun delete(repo: MacroRepository) {
        val d = draft ?: return
        if (runCatching { repo.delete(d.id) }.isSuccess) finish()
    }

    /** Message to show under the top bar, or null. */
    fun message(editors: EditorRegistry): String? = storageError ?: if (tried) draft?.problem(editors) else null

    private fun finish() {
        draft = null
        stack = listOf(Dest.Macros)
    }
}
