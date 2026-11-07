package io.github.dodotechhub.androidscheduler

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import io.github.dodotechhub.androidscheduler.action.AndroidNotifier
import io.github.dodotechhub.androidscheduler.action.AndroidSms
import io.github.dodotechhub.androidscheduler.action.AndroidWifi
import io.github.dodotechhub.androidscheduler.action.SmsAction
import io.github.dodotechhub.androidscheduler.action.smsEditor
import io.github.dodotechhub.androidscheduler.action.NotificationAction
import io.github.dodotechhub.androidscheduler.action.notificationEditor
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
import io.github.dodotechhub.androidscheduler.permission.PermissionCatalog
import io.github.dodotechhub.androidscheduler.permission.phoneStatePermissionInfo
import io.github.dodotechhub.androidscheduler.permission.registerBasePermissions
import io.github.dodotechhub.androidscheduler.permission.smsPermissionInfo
import io.github.dodotechhub.androidscheduler.trigger.AndroidAlarmScheduler
import io.github.dodotechhub.androidscheduler.trigger.AndroidBattery
import io.github.dodotechhub.androidscheduler.trigger.BatteryLevelTrigger
import io.github.dodotechhub.androidscheduler.trigger.DayTimeTrigger
import io.github.dodotechhub.androidscheduler.trigger.batteryLevelEditor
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
    /** Permissions and special access the app can use; a feature registers its own beside its type. */
    val permissions = PermissionCatalog { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
    lateinit var repo: MacroRepository
    lateinit var log: RunLog
    lateinit var settings: AppSettings
    lateinit var engine: Engine
    /** True when the system blocked an exact alarm for a Day/Time trigger ("Alarms & reminders" access). */
    val alarmsBlocked = MutableStateFlow(false)

    override fun onCreate() {
        super.onCreate()
        settings = AppSettings(this)
        val alarms = AndroidAlarmScheduler(this)
        registerBasePermissions(permissions, this, alarms)
        registry.trigger(DayTimeTrigger.TYPE) { DayTimeTrigger.fromConfig(it, alarms) { alarmsBlocked.value = true } }
        editors.register(Kind.Trigger, dayTimeEditor())
        registry.trigger(BatteryLevelTrigger.TYPE) { BatteryLevelTrigger.fromConfig(it, AndroidBattery(this)) }
        editors.register(Kind.Trigger, batteryLevelEditor())
        val wifi = AndroidWifi(this)
        registry.action(WifiAction.TYPE) { WifiAction.fromConfig(it, wifi) }
        editors.register(Kind.Action, wifiEditor())
        val notifier = AndroidNotifier(this)
        registry.action(NotificationAction.TYPE) { NotificationAction.fromConfig(it, notifier) }
        editors.register(Kind.Action, notificationEditor())
        val sms = AndroidSms(this)
        registry.action(SmsAction.TYPE) { SmsAction.fromConfig(it, sms) }
        editors.register(Kind.Action, smsEditor())
        permissions.register(smsPermissionInfo(this))
        permissions.register(phoneStatePermissionInfo(this))
        repo = MacroRepository(MacroStorage(File(filesDir, "macros.json"), registry))
        val logFile = File(filesDir, "runlog.json")
        val serializer = ListSerializer(LogEntry.serializer())
        val saved = runCatching { Json.decodeFromString(serializer, logFile.readText()) }.getOrDefault(emptyList())
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        log = RunLog(initial = saved) {
            logFile.writeText(Json.encodeToString(serializer, it))
            // Debuggable builds only: logcat is readable over adb there anyway. Same fields as the file, no event content.
            if (debuggable) it.lastOrNull()?.let { e -> Log.d("RunLog", "${e.macro} ${e.outcome} ${e.detail}") }
        }
        val checker = PermissionChecker { needed -> needed.firstOrNull { !permissions.isAllowed(it) } }
        engine = Engine(Runner(log, checker), CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }

    fun setEnabled(id: String, enabled: Boolean) {
        // Saving is refused when stored data is from a newer version; the error is already in repo.errors.
        if (runCatching { repo.setEnabled(id, enabled) }.isFailure) return
        EngineService.startIfNeeded(this)
    }
}

val Context.app get() = applicationContext as App
