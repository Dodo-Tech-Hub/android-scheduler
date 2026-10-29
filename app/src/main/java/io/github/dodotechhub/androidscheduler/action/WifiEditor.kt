package io.github.dodotechhub.androidscheduler.action

import androidx.compose.runtime.Composable
import io.github.dodotechhub.androidscheduler.ui.ChoiceRow
import io.github.dodotechhub.androidscheduler.ui.ItemEditor
import io.github.dodotechhub.androidscheduler.ui.Section
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private fun modeOf(cfg: JsonObject) =
    cfg["mode"]?.jsonPrimitive?.contentOrNull?.let { runCatching { WifiMode.valueOf(it) }.getOrNull() } ?: WifiMode.ON

private fun modeLabel(m: WifiMode) = when (m) {
    WifiMode.ON -> "Turn on"
    WifiMode.OFF -> "Turn off"
    WifiMode.TOGGLE -> "Toggle"
}

fun wifiEditor() = ItemEditor(
    typeId = WifiAction.TYPE,
    label = "Wi-Fi",
    defaultConfig = buildJsonObject { put("mode", WifiMode.ON.name) },
    summary = { cfg -> "${modeLabel(modeOf(cfg))} Wi-Fi" },
) { cfg, onChange ->
    Section("Mode") {
        ChoiceRow(WifiMode.values().toList(), modeOf(cfg), { onChange(buildJsonObject { put("mode", it.name) }) }, ::modeLabel)
    }
}
