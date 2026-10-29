package io.github.dodotechhub.androidscheduler.trigger

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.dodotechhub.androidscheduler.ui.ItemEditor
import io.github.dodotechhub.androidscheduler.ui.MultiChoiceRow
import io.github.dodotechhub.androidscheduler.ui.Section
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private val DEFAULT_TIME = LocalTime.of(8, 0)
private val HH_MM = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

internal fun dayTimeConfig(time: LocalTime, days: Set<DayOfWeek>): JsonObject = buildJsonObject {
    put("time", time.truncatedTo(ChronoUnit.MINUTES).toString())
    put("days", JsonArray(days.sortedBy { it.value }.map { JsonPrimitive(it.name) }))
}

private fun timeOf(cfg: JsonObject) =
    cfg["time"]?.jsonPrimitive?.contentOrNull?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: DEFAULT_TIME

private fun daysOf(cfg: JsonObject): Set<DayOfWeek> =
    (cfg["days"] as? JsonArray)?.mapNotNull { runCatching { DayOfWeek.valueOf(it.jsonPrimitive.content) }.getOrNull() }?.toSet().orEmpty()

private fun shortName(d: DayOfWeek) = d.getDisplayName(TextStyle.SHORT, Locale.getDefault())

fun dayTimeEditor() = ItemEditor(
    typeId = DayTimeTrigger.TYPE,
    label = "Day and time",
    defaultConfig = dayTimeConfig(DEFAULT_TIME, DayOfWeek.values().toSet()),
    summary = { cfg ->
        val days = daysOf(cfg)
        val shown = if (days.size == 7) "Every day" else days.sortedBy { it.value }.joinToString(", ", transform = ::shortName)
        "${timeOf(cfg).format(HH_MM)} · $shown"
    },
    validate = { cfg -> if (daysOf(cfg).isEmpty()) "Pick at least one day" else null },
) { cfg, onChange ->
    val ctx = LocalContext.current
    val time = timeOf(cfg)
    val days = daysOf(cfg)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Section("Time") {
            OutlinedButton(
                onClick = {
                    // System time picker: the one thing the guide lets open on top of a screen.
                    TimePickerDialog(ctx, { _, h, m -> onChange(dayTimeConfig(LocalTime.of(h, m), days)) },
                        time.hour, time.minute, DateFormat.is24HourFormat(ctx)).show()
                },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Time ${time.format(HH_MM)}. Change time" },
            ) { Text(time.format(HH_MM)) }
        }
        Section("Days") {
            MultiChoiceRow(
                DayOfWeek.values().toList(), days,
                onToggle = { d -> onChange(dayTimeConfig(time, if (d in days) days - d else days + d)) },
                label = ::shortName,
            )
        }
    }
}
