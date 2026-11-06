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
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import io.github.dodotechhub.androidscheduler.ui.AppTheme
import io.github.dodotechhub.androidscheduler.ui.Dest
import io.github.dodotechhub.androidscheduler.ui.EditorViewModel
import io.github.dodotechhub.androidscheduler.ui.HomeBar
import io.github.dodotechhub.androidscheduler.ui.ItemScreen
import io.github.dodotechhub.androidscheduler.ui.LogScreen
import io.github.dodotechhub.androidscheduler.ui.MacroRow
import io.github.dodotechhub.androidscheduler.ui.MacroScreen
import io.github.dodotechhub.androidscheduler.ui.NewMacroButton
import io.github.dodotechhub.androidscheduler.ui.ObjectScreen
import io.github.dodotechhub.androidscheduler.ui.Tab
import io.github.dodotechhub.androidscheduler.ui.categoryOf
import kotlinx.coroutines.delay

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
        Dest.Macros -> when (vm.tab) {
            Tab.Macros -> MacrosTab(vm.tab, vm::selectTab, onOpen = vm::open, onNew = vm::newMacro)
            Tab.Logs -> LogsTab(vm.tab, vm::selectTab)
        }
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
private fun MacrosTab(tab: Tab, onTab: (Tab) -> Unit, onOpen: (Macro) -> Unit, onNew: () -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.app
    val macros by app.repo.macros.collectAsState()
    val alarmsBlocked by app.alarmsBlocked.collectAsState()
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
    // Read at composition time; refreshes when the activity is recreated or macros change.
    val optimized = !pm.isIgnoringBatteryOptimizations(ctx.packageName)

    ObjectScreen("Macros", bottomBar = { HomeBar(tab, onTab) }, floatingActionButton = { NewMacroButton(onNew) }) {
        if (optimized && macros.any(Macro::enabled)) item {
            Column {
                Text("Battery optimization is on; macros may stop in the background.")
                Button({ ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }) {
                    Text("Open battery settings")
                }
            }
        }
        items(app.repo.errors) { Text(it, color = MaterialTheme.colorScheme.error) }
        if (macros.isEmpty()) item {
            Text("No macros yet. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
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
    }
}

@Composable
private fun LogsTab(tab: Tab, onTab: (Tab) -> Unit) {
    val app = LocalContext.current.app
    // The run log is not observable; poll so new entries show while this tab is open.
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) { delay(1000); tick++ }
    }
    val entries = remember(tick) { app.log.entries }
    LogScreen(entries, bottomBar = { HomeBar(tab, onTab) })
}
