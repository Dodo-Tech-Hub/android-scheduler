package io.github.dodotechhub.androidscheduler.trigger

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
import io.github.dodotechhub.androidscheduler.ui.ChoiceRow
import io.github.dodotechhub.androidscheduler.ui.ComboBox
import io.github.dodotechhub.androidscheduler.ui.ItemEditor
import io.github.dodotechhub.androidscheduler.ui.Section
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private const val PERCENT_MESSAGE = "Enter a number from 0 to 100"

private fun batteryConfig(op: Comparison, percent: JsonPrimitive, charging: ChargingFilter): JsonObject = buildJsonObject {
    put("op", op.name)
    put("percent", percent)
    put("charging", charging.name)
}

/** What the user typed: a whole number is stored as a number, anything else as raw text so validation can report it. */
private fun percentValue(text: String): JsonPrimitive = text.trim().toIntOrNull()?.let(::JsonPrimitive) ?: JsonPrimitive(text)

private fun percentText(cfg: JsonObject) = cfg["percent"]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun comparisonLabel(c: Comparison) = when (c) {
    Comparison.LESS -> "is below"
    Comparison.LESS_OR_EQUAL -> "is at most"
    Comparison.EQUAL -> "is exactly"
    Comparison.GREATER_OR_EQUAL -> "is at least"
    Comparison.GREATER -> "is above"
}

private fun chargingLabel(f: ChargingFilter) = when (f) {
    ChargingFilter.ANY -> "Any"
    ChargingFilter.CHARGING -> "Charging"
    ChargingFilter.NOT_CHARGING -> "Not charging"
}

fun batteryLevelEditor() = ItemEditor(
    typeId = BatteryLevelTrigger.TYPE,
    label = "Battery level",
    defaultConfig = batteryConfig(Comparison.LESS, JsonPrimitive(BatteryLevelTrigger.DEFAULT_PERCENT), ChargingFilter.ANY),
    summary = { cfg ->
        val base = "Battery ${comparisonLabel(BatteryLevelTrigger.comparisonOf(cfg))} ${percentText(cfg)}%"
        when (BatteryLevelTrigger.chargingOf(cfg)) {
            ChargingFilter.ANY -> base
            ChargingFilter.CHARGING -> "$base, charging"
            ChargingFilter.NOT_CHARGING -> "$base, not charging"
        }
    },
    validate = { cfg -> if (BatteryLevelTrigger.percentOf(cfg)?.let { it in 0..100 } == true) null else PERCENT_MESSAGE },
) { cfg, onChange ->
    val op = BatteryLevelTrigger.comparisonOf(cfg)
    val charging = BatteryLevelTrigger.chargingOf(cfg)
    val percent = cfg["percent"]?.jsonPrimitive ?: JsonPrimitive(BatteryLevelTrigger.DEFAULT_PERCENT)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Section("When the battery") {
            ComboBox(Comparison.values().toList(), op, { onChange(batteryConfig(it, percent, charging)) }, ::comparisonLabel, "Comparison")
        }
        Section("Percent") {
            OutlinedTextField(
                value = percentText(cfg),
                onValueChange = { onChange(batteryConfig(op, percentValue(it), charging)) },
                label = { Text("Battery percent") },
                supportingText = { Text("Fires once when this becomes true, not on every change") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Section("Charging") {
            ChoiceRow(ChargingFilter.values().toList(), charging, { onChange(batteryConfig(op, percent, it)) }, ::chargingLabel)
        }
    }
}
