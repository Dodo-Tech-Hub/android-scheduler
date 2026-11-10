package io.github.dodotechhub.androidscheduler.action

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.dodotechhub.androidscheduler.ui.ItemEditor
import io.github.dodotechhub.androidscheduler.ui.Section
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private fun notificationConfig(title: String, message: String): JsonObject = buildJsonObject {
    put("title", title)
    put("message", message)
}

private const val SUMMARY_MAX = 40

fun notificationEditor() = ItemEditor(
    typeId = NotificationAction.TYPE,
    label = "Show notification",
    defaultConfig = notificationConfig("", ""),
    summary = { cfg ->
        val m = NotificationAction.messageOf(cfg)
        if (m.length > SUMMARY_MAX) m.take(SUMMARY_MAX).trimEnd() + "…" else m
    },
    validate = { cfg -> if (NotificationAction.messageOf(cfg).isBlank()) "Enter the message to show" else null },
) { cfg, onChange ->
    val title = NotificationAction.titleOf(cfg)
    val message = NotificationAction.messageOf(cfg)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Section("Title") {
            OutlinedTextField(
                value = title, onValueChange = { onChange(notificationConfig(it, message)) },
                label = { Text("Title (optional)") }, supportingText = { Text("Empty shows the app name") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
        }
        Section("Message") {
            OutlinedTextField(
                value = message, onValueChange = { onChange(notificationConfig(title, it)) },
                label = { Text("Message") },
                supportingText = { Text("Use {level}, {time} and similar names from the trigger. Notifications can show on the lock screen.") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
