package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.dodotechhub.androidscheduler.engine.LogEntry
import io.github.dodotechhub.androidscheduler.engine.Outcome
import java.text.DateFormat
import java.util.Date

/** The home tabs. Icons are from the core set, so no extra icon dependency. */
enum class Tab(val label: String, val icon: ImageVector) {
    Macros("Macros", Icons.Filled.Menu),
    Logs("Logs", Icons.Filled.Info),
    Permissions("Permissions", Icons.Filled.Lock),
    Settings("Settings", Icons.Filled.Settings),
}

/** Bottom bar for the home screens only. Each item has an icon and a text label. */
@Composable
fun HomeBar(selected: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar {
        Tab.values().forEach { tab ->
            NavigationBarItem(selected == tab, { onSelect(tab) }, icon = { Icon(tab.icon, contentDescription = null) }, label = { Text(tab.label) })
        }
    }
}

/** Truly round (circle) "+" button, since Material's default is a rounded square; its spoken label is "New macro". Material's default 56 dp size is above the 48 dp touch minimum. */
@Composable
fun NewMacroButton(onClick: () -> Unit) {
    FloatingActionButton(onClick, shape = CircleShape) { Icon(Icons.Filled.Add, contentDescription = "New macro") }
}

/** Plain-language outcome with the recorded reason, if any. */
fun outcomeText(e: LogEntry): String {
    val base = when (e.outcome) {
        Outcome.RAN -> "Ran"
        Outcome.SKIPPED_BY_CONSTRAINT -> "Skipped: a condition was not met"
        Outcome.ACTION_FAILED -> "Action failed"
    }
    if (e.detail.isBlank()) return base
    return if (e.outcome == Outcome.RAN) "$base: triggered by ${e.detail}" else "$base: ${e.detail}"
}

/** Run log, newest first. [entries] is in the order the log stores them (oldest first). */
@Composable
fun LogScreen(entries: List<LogEntry>, onExport: (() -> Unit)? = null, bottomBar: @Composable () -> Unit = {}) {
    val format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    ObjectScreen("Logs", actions = {
        if (onExport != null) AppIconButton(Icons.Filled.Share, "Export log", onExport)
    }, bottomBar = bottomBar) {
        if (entries.isEmpty()) item { Text("Nothing has run yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(entries.asReversed()) { e ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(e.macro, style = MaterialTheme.typography.titleMedium)
                    Text(outcomeText(e), style = MaterialTheme.typography.bodyMedium)
                    Text(format.format(Date(e.time)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
