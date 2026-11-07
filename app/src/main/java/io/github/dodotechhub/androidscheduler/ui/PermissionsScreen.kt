package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** What one permission row shows. [id] is the catalog id handed back when the user taps Allow. */
data class PermissionRowState(val id: String, val label: String, val reason: String, val allowed: Boolean)

const val RESTRICTED_SETTINGS_NOTE =
    "If a button does nothing, open App info, tap the menu (three dots) and choose Allow restricted settings, then try again."

/** Every permission the app can use, with a status mark and an Allow button when not allowed. */
@Composable
fun PermissionsScreen(rows: List<PermissionRowState>, onAllow: (String) -> Unit, bottomBar: @Composable () -> Unit = {}) {
    ObjectScreen("Permissions", bottomBar = bottomBar) {
        item { Text(RESTRICTED_SETTINGS_NOTE, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(rows, key = { it.id }) { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(r.label, style = MaterialTheme.typography.titleMedium)
                    Text(r.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Status(r)
                        if (!r.allowed) Button({ onAllow(r.id) }, Modifier.semantics { contentDescription = "Allow ${r.label}" }) { Text("Allow") }
                    }
                }
            }
        }
    }
}

/** Icon plus text, so the status never depends on color alone. */
@Composable
private fun Status(r: PermissionRowState) {
    val text = if (r.allowed) "Allowed" else "Not allowed"
    val tint = if (r.allowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = "${r.label}: $text" }, verticalAlignment = Alignment.CenterVertically) {
        Icon(if (r.allowed) Icons.Filled.Check else Icons.Filled.Warning, contentDescription = null, tint = tint)
        Text(text, Modifier.padding(start = 8.dp), color = tint)
    }
}
