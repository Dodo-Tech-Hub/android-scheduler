package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.runtime.Composable
import kotlinx.serialization.json.JsonObject

enum class Kind(val noun: String) { Trigger("trigger"), Constraint("constraint"), Action("action") }

/**
 * How one type is edited. A feature registers this beside its type in App.kt.
 * [form] reads [JsonObject] settings and reports each change; [validate] returns a friendly message or null.
 */
class ItemEditor(
    val typeId: String,
    val label: String,
    val defaultConfig: JsonObject,
    val summary: (JsonObject) -> String,
    val validate: (JsonObject) -> String? = { null },
    val form: @Composable (config: JsonObject, onChange: (JsonObject) -> Unit) -> Unit,
)

/** Editors by kind and type id. A type without an editor is still listed (by type id) and removable. */
class EditorRegistry {
    private val editors = Kind.values().associateWith { mutableMapOf<String, ItemEditor>() }

    fun register(kind: Kind, editor: ItemEditor) {
        require(editor.typeId !in editors.getValue(kind)) { "Editor for '${editor.typeId}' already registered" }
        editors.getValue(kind)[editor.typeId] = editor
    }

    fun get(kind: Kind, typeId: String): ItemEditor? = editors.getValue(kind)[typeId]

    /** Types the user can add, in label order. */
    fun types(kind: Kind): List<ItemEditor> = editors.getValue(kind).values.sortedBy { it.label }

    fun label(kind: Kind, typeId: String) = get(kind, typeId)?.label ?: typeId

    fun summary(kind: Kind, item: DraftItem) = get(kind, item.typeId)?.summary?.invoke(item.config) ?: item.typeId
}
