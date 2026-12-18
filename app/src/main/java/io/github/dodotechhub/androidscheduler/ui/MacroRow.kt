package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private const val COMPACT_WIDTH_DP = 600

/** One macro in the list: category icons, name, the categories it uses, a labelled switch, and Duplicate and Delete (inline when wide, else in a More options menu). */
@Composable
fun MacroRow(
    name: String,
    enabled: Boolean,
    canEnable: Boolean,
    categories: List<Category>,
    onEnabled: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Only the icon and text open the macro, so the switch and delete button stay separate controls.
            Row(
                Modifier.weight(1f).heightIn(min = 56.dp).clickable(onClickLabel = "Open macro $name", onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                categories.firstOrNull()?.let { CategoryIcon(it, Modifier.size(40.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    if (categories.isNotEmpty()) {
                        Text(categories.joinToString(" · ") { it.label }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Switch(enabled, onEnabled, Modifier.semantics { contentDescription = "Turn on macro $name" }, enabled = canEnable)
            if (LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP) {
                var open by remember { mutableStateOf(false) }
                Box {
                    AppIconButton(Icons.Filled.MoreVert, "More options for macro $name", { open = true })
                    DropdownMenu(open, { open = false }) {
                        DropdownMenuItem({ Text("Duplicate") }, { open = false; onDuplicate() })
                        DropdownMenuItem({ Text("Delete") }, { open = false; onDelete() })
                    }
                }
            } else {
                AppIconButton(Icons.Filled.ContentCopy, "Duplicate macro $name", onDuplicate)
                AppIconButton(Icons.Filled.Delete, "Delete macro $name", onDelete)
            }
        }
    }
}
