package io.github.dodotechhub.androidscheduler.action

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.dodotechhub.androidscheduler.ui.ItemEditor
import io.github.dodotechhub.androidscheduler.ui.Section
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private fun smsConfig(number: String, message: String): JsonObject = buildJsonObject {
    put("number", number)
    put("message", message)
}

fun smsEditor() = ItemEditor(
    typeId = SmsAction.TYPE,
    label = "Send SMS",
    defaultConfig = smsConfig("", ""),
    summary = { cfg -> "Text to ${SmsAction.numberOf(cfg)}" },
    validate = { cfg ->
        when {
            !SmsAction.isValidNumber(SmsAction.numberOf(cfg)) -> "Enter a valid phone number"
            SmsAction.messageOf(cfg).isBlank() -> "Enter the message to send"
            else -> null
        }
    },
) { cfg, onChange ->
    val number = SmsAction.numberOf(cfg)
    val message = SmsAction.messageOf(cfg)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Section("Phone number") {
            OutlinedTextField(
                value = number, onValueChange = { onChange(smsConfig(it, message)) },
                label = { Text("Phone number") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
        }
        Section("Message") {
            OutlinedTextField(
                value = message, onValueChange = { onChange(smsConfig(number, it)) },
                label = { Text("Message") },
                supportingText = { Text("Use {level}, {time} and similar names from the trigger. Without the Read phone state permission only the first ${SmsAction.ONE_TEXT} characters are sent. Your carrier may charge for each text.") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
