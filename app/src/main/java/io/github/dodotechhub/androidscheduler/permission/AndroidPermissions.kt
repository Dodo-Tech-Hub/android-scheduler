package io.github.dodotechhub.androidscheduler.permission

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import io.github.dodotechhub.androidscheduler.trigger.AlarmScheduler

const val ID_SEND_SMS = Manifest.permission.SEND_SMS
const val ID_PHONE_STATE = Manifest.permission.READ_PHONE_STATE
const val ID_NOTIFICATIONS = Manifest.permission.POST_NOTIFICATIONS
const val ID_EXACT_ALARMS = "special.exact_alarms"
const val ID_UNRESTRICTED_BATTERY = "special.unrestricted_battery"

fun appDetailsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))

class PrefsAskedStore(context: Context) : AskedStore {
    private val prefs = context.getSharedPreferences("permission_asked", Context.MODE_PRIVATE)
    override fun wasAsked(name: String) = prefs.getBoolean(name, false)
    override fun markAsked(name: String) = prefs.edit().putBoolean(name, true).apply()
}

/** Registered by the SMS action's feature, not part of the base list. */
fun smsPermissionInfo(context: Context) = PermissionInfo(
    ID_SEND_SMS, "Send text messages", "Lets macros send text messages", RequestKind.Runtime(listOf(Manifest.permission.SEND_SMS)),
) { context.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED }

/** Not needed by any action, so it is never requested on enable; without it the SMS action sends only one short text. */
fun phoneStatePermissionInfo(context: Context) = PermissionInfo(
    ID_PHONE_STATE, "Read phone state", "Needed to send text messages longer than one text", RequestKind.Runtime(listOf(Manifest.permission.READ_PHONE_STATE)),
) { context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED }

/** The three entries the app ships with. Features that need more register their own. */
fun registerBasePermissions(catalog: PermissionCatalog, context: Context, alarms: AlarmScheduler) {
    val nm = context.getSystemService(NotificationManager::class.java)
    val pm = context.getSystemService(PowerManager::class.java)
    val notificationSettings = {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }

    catalog.register(PermissionInfo(
        ID_NOTIFICATIONS, "Notifications", "Lets macros show notifications",
        // Below targetSdk 33 the system shows no dialog and keeps answering "denied", so send the user to settings.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && context.applicationInfo.targetSdkVersion >= Build.VERSION_CODES.TIRAMISU) RequestKind.Runtime(listOf(Manifest.permission.POST_NOTIFICATIONS), notificationSettings)
        else RequestKind.Settings(notificationSettings),
    ) { nm.areNotificationsEnabled() })

    catalog.register(PermissionInfo(
        ID_EXACT_ALARMS, "Alarms & reminders", "Lets Day and time macros run at the exact minute",
        RequestKind.Settings {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
            } else appDetailsIntent(context)
        },
    ) { alarms.canScheduleExact() })

    catalog.register(PermissionInfo(
        ID_UNRESTRICTED_BATTERY, "Unrestricted battery use", "Keeps macros running in the background",
        RequestKind.Settings { Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) },
    ) { pm.isIgnoringBatteryOptimizations(context.packageName) })
}
