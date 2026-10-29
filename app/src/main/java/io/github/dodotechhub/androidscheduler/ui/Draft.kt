package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.MacroRepository
import io.github.dodotechhub.androidscheduler.engine.TypeRegistry
import io.github.dodotechhub.androidscheduler.engine.UnknownAction
import io.github.dodotechhub.androidscheduler.engine.UnknownConstraint
import io.github.dodotechhub.androidscheduler.engine.UnknownTrigger
import kotlinx.serialization.json.JsonObject
import java.util.UUID

/** One trigger, constraint or action being edited: its settings as JSON, not a live object. [key] is stable while the draft exists. */
class DraftItem(val key: Int, val typeId: String, val config: JsonObject)

/** Unsaved edits of one macro. Nothing reaches storage until [save]. */
class MacroDraft private constructor(
    val id: String,
    val isNew: Boolean,
    private val enabled: Boolean,
    /** Load error of the stored macro (for example an unknown type); shown on the screen. */
    val loadError: String?,
    name: String,
    items: Map<Kind, List<DraftItem>>,
) {
    var name by mutableStateOf(name)
    private var lists by mutableStateOf(items)
    private var nextKey = items.values.flatten().maxOfOrNull { it.key + 1 } ?: 0

    fun items(kind: Kind): List<DraftItem> = lists.getValue(kind)

    fun item(kind: Kind, key: Int) = items(kind).first { it.key == key }

    fun add(kind: Kind, typeId: String, config: JsonObject): DraftItem {
        val item = DraftItem(nextKey++, typeId, config)
        lists = lists + (kind to items(kind) + item)
        return item
    }

    fun remove(kind: Kind, key: Int) {
        lists = lists + (kind to items(kind).filterNot { it.key == key })
    }

    fun setConfig(kind: Kind, key: Int, config: JsonObject) {
        lists = lists + (kind to items(kind).map { if (it.key == key) DraftItem(key, it.typeId, config) else it })
    }

    /** Moves an item by [delta] places (-1 up, +1 down); stays put at either end. */
    fun move(kind: Kind, key: Int, delta: Int) {
        val list = items(kind).toMutableList()
        val from = list.indexOfFirst { it.key == key }
        val to = from + delta
        if (from < 0 || to !in list.indices) return
        list.add(to, list.removeAt(from))
        lists = lists + (kind to list)
    }

    /** First problem that blocks saving, as a message that says what to change; null when the draft can be saved. */
    fun problem(editors: EditorRegistry): String? {
        if (name.isBlank()) return "Give the macro a name"
        if (items(Kind.Trigger).isEmpty()) return "Add at least one trigger"
        for (kind in Kind.values()) for (item in items(kind)) {
            editors.get(kind, item.typeId)?.validate?.invoke(item.config)?.let { return it }
        }
        return null
    }

    /** Builds the real macro. Unknown types stay as placeholders, which keeps the macro off, as on load. */
    fun build(registry: TypeRegistry): Macro {
        val triggers = items(Kind.Trigger).map { registry.createTrigger(it.typeId, it.config) }
        val constraints = items(Kind.Constraint).map { registry.createConstraint(it.typeId, it.config) }
        val actions = items(Kind.Action).map { registry.createAction(it.typeId, it.config) }
        val unknown = (triggers + constraints + actions).filter {
            it is UnknownTrigger || it is UnknownConstraint || it is UnknownAction
        }.map { it.typeId }.distinct()
        val error = if (unknown.isEmpty()) null else "Macro '$name' uses unknown type: ${unknown.joinToString()}"
        return Macro(id, name.trim(), enabled && error == null, triggers, constraints, actions, error)
    }

    /** Returns null when saved, else a message for the screen. The draft is kept either way. */
    fun save(registry: TypeRegistry, editors: EditorRegistry, repo: MacroRepository): String? {
        problem(editors)?.let { return it }
        return try {
            val macro = build(registry)
            if (isNew) repo.create(macro) else repo.update(macro)
            null
        } catch (e: Exception) {
            if (e.message?.contains("newer") == true) "Saved data is from a newer version of the app, so changes cannot be saved."
            else "Could not save. Check each trigger and action."
        }
    }

    companion object {
        /** A new macro: off until the user turns it on from the list. */
        fun empty() = MacroDraft(UUID.randomUUID().toString(), true, false, null, "", Kind.values().associateWith { emptyList() })

        fun from(m: Macro): MacroDraft {
            var key = 0
            fun items(list: List<io.github.dodotechhub.androidscheduler.engine.Typed>) = list.map { DraftItem(key++, it.typeId, it.config) }
            return MacroDraft(
                m.id, false, m.enabled, m.error, m.name,
                mapOf(Kind.Trigger to items(m.triggers), Kind.Constraint to items(m.constraints), Kind.Action to items(m.actions)),
            )
        }
    }
}
