package io.github.dodotechhub.androidscheduler

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.dodotechhub.androidscheduler.permission.PermissionRequester
import io.github.dodotechhub.androidscheduler.permission.PrefsAskedStore
import io.github.dodotechhub.androidscheduler.permission.appDetailsIntent
import io.github.dodotechhub.androidscheduler.engine.Macro
import io.github.dodotechhub.androidscheduler.engine.runLogFileName
import io.github.dodotechhub.androidscheduler.engine.runLogLines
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
import io.github.dodotechhub.androidscheduler.ui.PermissionRowState
import io.github.dodotechhub.androidscheduler.ui.PermissionsScreen
import io.github.dodotechhub.androidscheduler.ui.Tab
import io.github.dodotechhub.androidscheduler.ui.categoryOf
import androidx.compose.runtime.mutableStateOf
import io.github.dodotechhub.androidscheduler.ui.SettingsScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val editor: EditorViewModel by viewModels()
    // The launcher must be registered before the activity starts, so it is a property; the requester is built on first use.
    private val launcher: ActivityResultLauncher<Array<String>> = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { requester.onResult(it) }
    private val requester: PermissionRequester by lazy {
        PermissionRequester(
            PrefsAskedStore(this), { launcher.launch(it) }, ::startActivity, { appDetailsIntent(this) }, ::shouldShowRequestPermissionRationale,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Opening the app starts the engine when a macro is enabled (needed when "Start after reboot" is off).
        EngineService.startIfNeeded(this)
        setContent {
            val mode by app.settings.themeMode.collectAsState()
            AppTheme(mode) { Root(editor, requester) }
        }
    }
}

@Composable
private fun Root(vm: EditorViewModel, requester: PermissionRequester) {
    val app = LocalContext.current.app
    BackHandler(enabled = vm.stack.size > 1) { vm.back() }
    when (val d = vm.stack.last()) {
        Dest.Macros -> when (vm.tab) {
            Tab.Macros -> MacrosTab(vm.tab, vm::selectTab, requester, onOpen = vm::open, onNew = vm::newMacro)
            Tab.Logs -> LogsTab(vm.tab, vm::selectTab)
            Tab.Permissions -> PermissionsTab(vm.tab, vm::selectTab, requester)
            Tab.Settings -> SettingsTab(vm.tab, vm::selectTab)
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
private fun MacrosTab(tab: Tab, onTab: (Tab) -> Unit, requester: PermissionRequester, onOpen: (Macro) -> Unit, onNew: () -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.app
    val macros by app.repo.macros.collectAsState()
    val alarmsBlocked by app.alarmsBlocked.collectAsState()
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
    // Read at composition time; refreshes when the activity is recreated or macros change.
    val optimized = !pm.isIgnoringBatteryOptimizations(ctx.packageName)

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObjectScreen(
        "Macros", bottomBar = { HomeBar(tab, onTab) }, floatingActionButton = { NewMacroButton(onNew) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) {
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
                onEnabled = { on ->
                    app.setEnabled(m.id, on)
                    // Ask for what the macro needs, only once it is really on.
                    if (on && app.repo.macros.value.any { it.id == m.id && it.enabled }) {
                        requester.requestMissing(m, app.permissions)
                    }
                },
                onDelete = { runCatching { app.repo.delete(m.id) } },
                onOpen = { onOpen(m) },
                onDuplicate = {
                    val copy = runCatching { app.repo.duplicate(m.id) }.getOrNull()
                    scope.launch { snackbar.showSnackbar(if (copy != null) "Duplicated ${m.name}" else "Could not duplicate ${m.name}") }
                },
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
    val ctx = LocalContext.current
    // The picker returns null when cancelled; nothing is written until the user picks a place.
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-ndjson")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = runCatching { ctx.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(runLogLines(app.log.entries).toByteArray()) } }.isSuccess
        if (!ok) Toast.makeText(ctx, "Could not save the log", Toast.LENGTH_SHORT).show()
    }
    LogScreen(entries, onExport = { export.launch(runLogFileName()) }, bottomBar = { HomeBar(tab, onTab) })
}

@Composable
private fun PermissionsTab(tab: Tab, onTab: (Tab) -> Unit, requester: PermissionRequester) {
    val app = LocalContext.current.app
    // Status is read from the system each time; re-read when the app comes back from a dialog or settings page.
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val rows = remember(tick) { app.permissions.all().map { PermissionRowState(it.id, it.label, it.reason, it.isAllowed()) } }
    PermissionsScreen(
        rows,
        onAllow = { id -> app.permissions.all().firstOrNull { it.id == id }?.let(requester::request) },
        bottomBar = { HomeBar(tab, onTab) },
    )
}

@Composable
private fun SettingsTab(tab: Tab, onTab: (Tab) -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.app
    val mode by app.settings.themeMode.collectAsState()
    var startAfterReboot by remember { mutableStateOf(app.settings.startAfterReboot) }
    var logCount by remember { mutableIntStateOf(app.log.entries.size) }
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull().orEmpty() }
    SettingsScreen(
        mode = mode, onMode = app.settings::setThemeMode,
        startAfterReboot = startAfterReboot, onStartAfterReboot = { startAfterReboot = it; app.settings.startAfterReboot = it },
        logCount = logCount, onClearLog = { app.log.clear(); logCount = 0 },
        version = version,
        // A fixed https link opened in the browser; nothing happens if no browser is installed.
        onOpenLink = { url -> runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } },
        bottomBar = { HomeBar(tab, onTab) },
    )
}
