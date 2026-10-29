package io.github.dodotechhub.androidscheduler

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.github.dodotechhub.androidscheduler.action.AndroidWifi
import io.github.dodotechhub.androidscheduler.action.WifiAction
import io.github.dodotechhub.androidscheduler.action.WifiMode
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.ui.AppTheme
import io.github.dodotechhub.androidscheduler.ui.Dest
import io.github.dodotechhub.androidscheduler.ui.EditorViewModel
import io.github.dodotechhub.androidscheduler.ui.ItemScreen
import io.github.dodotechhub.androidscheduler.ui.MacroScreen
import io.github.dodotechhub.androidscheduler.ui.MacroRow
import io.github.dodotechhub.androidscheduler.ui.ObjectScreen
import io.github.dodotechhub.androidscheduler.ui.categoryOf
import io.github.dodotechhub.androidscheduler.engine.LogEntry
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.Outcome
import io.github.dodotechhub.androidscheduler.engine.Runner
import io.github.dodotechhub.androidscheduler.trigger.AndroidAlarmScheduler
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import java.time.ZonedDateTime
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.text.DateFormat
import java.util.Date
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val editor: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppTheme { Root(editor) } }
    }
}

@Composable
private fun Root(vm: EditorViewModel) {
    val app = LocalContext.current.app
    BackHandler(enabled = vm.stack.size > 1) { vm.back() }
    when (val d = vm.stack.last()) {
        Dest.Macros -> Screen(onOpen = vm::open, onNew = vm::newMacro)
        Dest.Edit -> vm.draft?.let { draft ->
            MacroScreen(
                draft, app.editors, vm.message(app.editors),
                onBack = vm::back,
                onSave = { vm.save(app.registry, app.editors, app.repo) },
                onDelete = { vm.delete(app.repo) },
                onOpenItem = vm::openItem,
                onAdd = vm::add,
            )
        }
        is Dest.Item -> vm.draft?.let { draft ->
            ItemScreen(d.kind, draft.item(d.kind, d.key), app.editors, { draft.setConfig(d.kind, d.key, it) }, vm::back)
        }
    }
}

@Composable
private fun Screen(onOpen: (Macro) -> Unit, onNew: () -> Unit) {
    val app = LocalContext.current.app
    val macros by app.repo.macros.collectAsState()
    val alarmsBlocked by app.alarmsBlocked.collectAsState()
    val pm = LocalContext.current.getSystemService(Context.POWER_SERVICE) as PowerManager
    // Read at composition time; refreshes when the activity is recreated or macros change.
    val optimized = !pm.isIgnoringBatteryOptimizations(LocalContext.current.packageName)
    val ctx = LocalContext.current
    // The run log is not observable; poll so new entries show while the screen is open.
    var tick by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) { kotlinx.coroutines.delay(1000); tick++ }
    }
    val log = remember(tick, macros) { app.log.entries.asReversed() }

    ObjectScreen("Macros") {
        item { Button(onNew) { Text("New macro") } }
        if (optimized && macros.any(Macro::enabled)) item {
            Column {
                Text("Battery optimization is on; macros may stop in the background.")
                Button({ ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }) {
                    Text("Open battery settings")
                }
            }
        }
        items(app.repo.errors) { Text(it, color = MaterialTheme.colorScheme.error) }
        items(macros, key = { it.id }) { m ->
            MacroRow(
                m.name, m.enabled, canEnable = m.error == null,
                categories = (m.triggers + m.constraints + m.actions).map { categoryOf(it.typeId) }.distinct(),
                onEnabled = { app.setEnabled(m.id, it) },
                onDelete = { runCatching { app.repo.delete(m.id) } },
                onOpen = { onOpen(m) },
            )
            if (alarmsBlocked && m.enabled && m.triggers.any { it is DayTimeTrigger }) Column {
                Text("Needs \"Alarms & reminders\" access; it will not fire.", color = MaterialTheme.colorScheme.error)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Button({
                    ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}")))
                }) { Text("Open Alarms & reminders") }
            }
        }
        if (app.registry.hasTrigger("debug.timer")) item {
            Button({
                runCatching { app.repo.create(Macro(
                    UUID.randomUUID().toString(), "Debug timer ${macros.size + 1}", false,
                    listOf(app.registry.createTrigger("debug.timer", kotlinx.serialization.json.JsonObject(emptyMap()))),
                    actions = listOf(app.registry.createAction("debug.noop", kotlinx.serialization.json.JsonObject(emptyMap()))),
                )) }
            }) { Text("Add debug macro (fires every 15 s)") }
        }
        if (app.registry.hasTrigger("debug.timer")) item {
            Button({
                val at = ZonedDateTime.now().plusMinutes(2)
                val cfg = DayTimeTrigger(at.toLocalTime(), setOf(at.dayOfWeek), AndroidAlarmScheduler(ctx)).config
                runCatching { app.repo.create(Macro(
                    UUID.randomUUID().toString(), "Test Day/Time ${macros.size + 1}", false,
                    listOf(app.registry.createTrigger(DayTimeTrigger.TYPE, cfg)),
                )) }
            }) { Text("Seed Day/Time test macro (now + 2 min)") }
        }
        if (app.registry.hasTrigger("debug.timer")) item {
            Button({
                val at = ZonedDateTime.now().plusMinutes(2)
                val cfg = DayTimeTrigger(at.toLocalTime(), setOf(at.dayOfWeek), AndroidAlarmScheduler(ctx)).config
                runCatching { app.repo.create(Macro(
                    UUID.randomUUID().toString(), "Day/Time -> Wi-Fi off ${macros.size + 1}", false,
                    listOf(app.registry.createTrigger(DayTimeTrigger.TYPE, cfg)),
                    actions = listOf(app.registry.createAction(WifiAction.TYPE, buildJsonObject { put("mode", WifiMode.OFF.name) })),
                )) }
            }) { Text("Seed Day/Time -> Wi-Fi off (now + 2 min)") }
        }
        if (app.registry.hasTrigger("debug.timer")) item {
            Button({
                // Foreground run of the spike; the macro below repeats it from the service every 15 s.
                kotlinx.coroutines.GlobalScope.launch { app.registry.createAction("debug.wifi_spike", JsonObject(emptyMap())).run(Event("debug")) }
            }) { Text("Wi-Fi spike (foreground)") }
            Button({
                runCatching { app.repo.create(Macro(
                    UUID.randomUUID().toString(), "Wi-Fi spike (service) ${macros.size + 1}", false,
                    listOf(app.registry.createTrigger("debug.timer", JsonObject(emptyMap()))),
                    actions = listOf(app.registry.createAction("debug.wifi_spike", JsonObject(emptyMap()))),
                )) }
            }) { Text("Add Wi-Fi spike macro (service, every 15 s)") }
        }
        if (app.registry.hasTrigger("debug.timer")) item {
            // Runs a Wi-Fi action then a no-op through the runner, so the run log path is exercised.
            for (mode in WifiMode.values()) Button({
                val macro = Macro("debug", "Wi-Fi ${mode.name.lowercase()} (debug)", true,
                    listOf(app.registry.createTrigger("debug.timer", JsonObject(emptyMap()))),
                    actions = listOf(
                        app.registry.createAction(WifiAction.TYPE, buildJsonObject { put("mode", mode.name) }),
                        app.registry.createAction("debug.noop", JsonObject(emptyMap())),
                    ))
                kotlinx.coroutines.GlobalScope.launch {
                    val wifi = AndroidWifi(ctx)
                    val before = wifi.state()
                    Runner(app.log).run(macro, Event("debug"))
                    if (mode == WifiMode.TOGGLE) app.log.add(LogEntry(System.currentTimeMillis(), macro.name, Outcome.RAN, "Wi-Fi $before -> ${wifi.state()}"))
                }
            }) { Text("Run Wi-Fi action: ${mode.name.lowercase()}") }
        }
        item { Text("Run log", style = MaterialTheme.typography.titleMedium) }
        items(log) {
            Text("${DateFormat.getTimeInstance().format(Date(it.time))}  ${it.macro}  ${it.outcome}  ${it.detail}")
        }
    }
}
