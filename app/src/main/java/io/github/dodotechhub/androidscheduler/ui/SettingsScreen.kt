package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

const val SOURCE_URL = "https://github.com/Dodo-Tech-Hub/android-scheduler"
const val RELEASES_URL = "$SOURCE_URL/releases"

private fun modeLabel(m: ThemeMode) = when (m) {
    ThemeMode.AUTO -> "Auto"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

/** User preferences. Clearing the log asks again on this screen (the guide allows no dialogs). */
@Composable
fun SettingsScreen(
    mode: ThemeMode,
    onMode: (ThemeMode) -> Unit,
    startAfterReboot: Boolean,
    onStartAfterReboot: (Boolean) -> Unit,
    logCount: Int,
    onClearLog: () -> Unit,
    version: String,
    onOpenLink: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    var confirming by remember { mutableStateOf(false) }
    ObjectScreen("Settings", bottomBar = bottomBar) {
        item {
            Section("Appearance") {
                Text("Theme", style = MaterialTheme.typography.labelLarge)
                ChoiceRow(ThemeMode.values().toList(), mode, onMode, ::modeLabel)
            }
        }
        item {
            Section("Macros") {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(startAfterReboot, role = Role.Switch, onValueChange = onStartAfterReboot),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Start after reboot")
                        Text(
                            "When off, macros start again the next time you open the app.",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(startAfterReboot, onCheckedChange = null)
                }
            }
        }
        item {
            Section("Run log") {
                when {
                    logCount == 0 -> {
                        OutlinedButton({}, Modifier.heightIn(min = 48.dp), enabled = false) { Text("Clear run log") }
                        Text("The run log is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    confirming -> {
                        Text("Remove all $logCount entries?")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button({ onClearLog(); confirming = false }, Modifier.heightIn(min = 48.dp)) { Text("Clear") }
                            OutlinedButton({ confirming = false }, Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
                        }
                    }
                    else -> OutlinedButton({ confirming = true }, Modifier.heightIn(min = 48.dp)) { Text("Clear run log") }
                }
            }
        }
        item {
            Section("About") {
                Text("Version $version")
                Text("Apache License 2.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton({ onOpenLink(SOURCE_URL) }, Modifier.heightIn(min = 48.dp)) { Text("Source code") }
                    TextButton({ onOpenLink(RELEASES_URL) }, Modifier.heightIn(min = 48.dp)) { Text("Releases") }
                }
            }
        }
    }
}
