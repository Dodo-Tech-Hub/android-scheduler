package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.JsonObject

private fun Kind.title() = when (this) {
    Kind.Trigger -> "Triggers"
    Kind.Constraint -> "Constraints"
    Kind.Action -> "Actions"
}

/** One macro on one screen: name, then triggers, constraints and actions. Edits go to [draft]; nothing is stored until [onSave]. */
@Composable
fun MacroScreen(
    draft: MacroDraft,
    editors: EditorRegistry,
    message: String?,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onOpenItem: (Kind, Int) -> Unit,
    onAdd: (Kind, ItemEditor) -> Unit,
) {
    ObjectScreen(
        title = if (draft.isNew) "New macro" else "Edit macro",
        onBack = onBack,
        actions = { TextButton(onSave, Modifier.heightIn(min = 48.dp)) { Text("Save") } },
    ) {
        draft.loadError?.let { item { Text("$it. It stays off until the unknown items are removed.", color = MaterialTheme.colorScheme.error) } }
        if (message != null) item { Text(message, color = MaterialTheme.colorScheme.error) }
        item {
            Section("Name") {
                OutlinedTextField(draft.name, { draft.name = it }, Modifier.fillMaxWidth(), label = { Text("Macro name") }, singleLine = true)
                Text("Back discards changes that are not saved.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        for (kind in Kind.values()) item(key = kind.ordinal) {
            Section(kind.title(), Modifier.fillMaxWidth()) { ItemList(kind, draft, editors, onOpenItem, onAdd) }
        }
        if (!draft.isNew) item {
            OutlinedButton(onDelete, Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Delete macro ${draft.name}" }) { Text("Delete macro") }
        }
    }
}

@Composable
private fun ItemList(kind: Kind, draft: MacroDraft, editors: EditorRegistry, onOpenItem: (Kind, Int) -> Unit, onAdd: (Kind, ItemEditor) -> Unit) {
    val items = draft.items(kind)
    val types = editors.types(kind)
    items.forEach { item ->
        ItemRow(
            kind, editors.label(kind, item.typeId), editors.summary(kind, item), categoryOf(item.typeId),
            onOpen = { onOpenItem(kind, item.key) },
            onRemove = { draft.remove(kind, item.key) },
            onMove = if (kind == Kind.Action) { delta -> draft.move(kind, item.key, delta) } else null,
        )
    }
    when {
        types.isEmpty() -> if (items.isEmpty()) Text("No ${kind.noun}s are available yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> {
            if (items.isEmpty()) Text("No ${kind.noun}s yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TypePicker(kind, types) { onAdd(kind, it) }
        }
    }
}

/** One item: icon, label and settings summary open its screen; remove, and for actions move up and down, are separate buttons. */
@Composable
private fun ItemRow(
    kind: Kind,
    label: String,
    summary: String,
    category: Category,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    onMove: ((Int) -> Unit)?,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).heightIn(min = 56.dp).clickable(onClickLabel = "Open ${kind.noun} $label", onClick = onOpen),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIcon(category, Modifier.size(32.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onMove != null) {
            AppIconButton(Icons.Filled.KeyboardArrowUp, "Move ${kind.noun} $label up", { onMove(-1) })
            AppIconButton(Icons.Filled.KeyboardArrowDown, "Move ${kind.noun} $label down", { onMove(1) })
        }
        AppIconButton(Icons.Filled.Close, "Remove ${kind.noun} $label", onRemove)
    }
}

/** Choose a type to add: every type as a button when there are [MAX_INLINE_SINGLE] or fewer, else a combo box. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypePicker(kind: Kind, types: List<ItemEditor>, onPick: (ItemEditor) -> Unit) {
    if (types.size <= MAX_INLINE_SINGLE) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Add ${kind.noun}", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                types.forEach { t ->
                    OutlinedButton({ onPick(t) }, Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Add ${kind.noun} ${t.label}" }) { Text(t.label) }
                }
            }
        }
    } else {
        ComboBox(types, null, onPick, { it.label }, fieldLabel = "Add ${kind.noun}")
    }
}

/** All settings of one trigger, constraint or action. A type with no editor says so and keeps its settings as they are. */
@Composable
fun ItemScreen(kind: Kind, item: DraftItem, editors: EditorRegistry, onChange: (JsonObject) -> Unit, onBack: () -> Unit) {
    val editor = editors.get(kind, item.typeId)
    ObjectScreen(editors.label(kind, item.typeId), onBack) {
        if (editor == null) {
            item { Text("This version of the app has no settings for this ${kind.noun} (${item.typeId}). It is kept as it is.") }
        } else {
            item { editor.form(item.config, onChange) }
            editor.validate(item.config)?.let { problem -> item { Text(problem, color = MaterialTheme.colorScheme.error) } }
        }
    }
}
