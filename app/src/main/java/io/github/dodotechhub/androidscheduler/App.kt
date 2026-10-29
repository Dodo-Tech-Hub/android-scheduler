package io.github.dodotechhub.androidscheduler

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import io.github.dodotechhub.androidscheduler.action.AndroidWifi
import io.github.dodotechhub.androidscheduler.action.WifiAction
import io.github.dodotechhub.androidscheduler.action.wifiEditor
import io.github.dodotechhub.androidscheduler.engine.Engine
import io.github.dodotechhub.androidscheduler.engine.LogEntry
import io.github.dodotechhub.androidscheduler.engine.MacroRepository
import io.github.dodotechhub.androidscheduler.engine.MacroStorage
import io.github.dodotechhub.androidscheduler.engine.PermissionChecker
import io.github.dodotechhub.androidscheduler.engine.Runner
import io.github.dodotechhub.androidscheduler.engine.RunLog
import io.github.dodotechhub.androidscheduler.engine.TypeRegistry
import io.github.dodotechhub.androidscheduler.trigger.AndroidAlarmScheduler
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import io.github.dodotechhub.androidscheduler.trigger.dayTimeEditor
import io.github.dodotechhub.androidscheduler.ui.EditorRegistry
import io.github.dodotechhub.androidscheduler.ui.Kind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/** Process-wide engine objects. The registry is where feature changes register their types. */
class App : Application() {
    val registry = TypeRegistry()
    /** Settings forms by type; register one beside each type below. */
    val editors = EditorRegistry()
    lateinit var repo: MacroRepository
    lateinit var log: RunLog
    lateinit var engine: Engine
    /** True when the system blocked an exact alarm for a Day/Time trigger ("Alarms & reminders" access). */
    val alarmsBlocked = MutableStateFlow(false)

    override fun onCreate() {
        super.onCreate()
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) registerDebugTypes(registry, this)
        val alarms = AndroidAlarmScheduler(this)
        registry.trigger(DayTimeTrigger.TYPE) { DayTimeTrigger.fromConfig(it, alarms) { alarmsBlocked.value = true } }
        editors.register(Kind.Trigger, dayTimeEditor())
        val wifi = AndroidWifi(this)
        registry.action(WifiAction.TYPE) { WifiAction.fromConfig(it, wifi) }
        editors.register(Kind.Action, wifiEditor())
        repo = MacroRepository(MacroStorage(File(filesDir, "macros.json"), registry))
        val logFile = File(filesDir, "runlog.json")
        val serializer = ListSerializer(LogEntry.serializer())
        val saved = runCatching { Json.decodeFromString(serializer, logFile.readText()) }.getOrDefault(emptyList())
        log = RunLog(initial = saved) { logFile.writeText(Json.encodeToString(serializer, it)) }
        val permissions = PermissionChecker { needed ->
            needed.firstOrNull { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        }
        engine = Engine(Runner(log, permissions), CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }

    fun setEnabled(id: String, enabled: Boolean) {
        // Saving is refused when stored data is from a newer version; the error is already in repo.errors.
        if (runCatching { repo.setEnabled(id, enabled) }.isFailure) return
        EngineService.startIfNeeded(this)
    }
}

val Context.app get() = applicationContext as App
