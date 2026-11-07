package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Groups follow research/macrodroid-features.md. Each has one icon and one color per theme, used wherever an item of that group is listed. */
enum class Category(val label: String, val icon: ImageVector, private val light: Color, private val dark: Color) {
    AudioMedia("Audio and media", Icons.Filled.PlayArrow, Color(0xFFAD1457), Color(0xFFF48FB1)),
    Connectivity("Connectivity", Icons.Filled.Wifi, Color(0xFF00695C), Color(0xFF80CBC4)),
    DevicePower("Device and power", Icons.Filled.BatteryFull, Color(0xFF5E35B1), Color(0xFFB39DDB)),
    LocationSensors("Location and sensors", Icons.Filled.LocationOn, Color(0xFF2E7D32), Color(0xFFA5D6A7)),
    Logic("Logic and flow", Icons.Filled.Refresh, Color(0xFF455A64), Color(0xFFB0BEC5)),
    NotificationsApps("Notifications and apps", Icons.Filled.Notifications, Color(0xFFBF360C), Color(0xFFFFAB91)),
    Telephony("Calls and messages", Icons.Filled.Sms, Color(0xFF1565C0), Color(0xFF90CAF9)),
    TimeSchedule("Time and schedule", Icons.Filled.DateRange, Color(0xFF006064), Color(0xFF80DEEA)),
    UiOverlays("Screen and overlays", Icons.Filled.Menu, Color(0xFF8E24AA), Color(0xFFCE93D8)),
    Variables("Variables and modes", Icons.Filled.Build, Color(0xFF6B6114), Color(0xFFE6EE9C)),
    WebIntegrations("Web and services", Icons.Filled.Email, Color(0xFF3949AB), Color(0xFF9FA8DA));

    fun color(dark: Boolean) = if (dark) this.dark else light
}

/** Category of a registered type id. A new trigger/action/constraint type adds its line here; unknown and debug types read as Logic. */
fun categoryOf(typeId: String): Category = when (typeId) {
    "day_time" -> Category.TimeSchedule
    "wifi" -> Category.Connectivity
    "battery_level" -> Category.DevicePower
    "notification" -> Category.NotificationsApps
    "sms" -> Category.Telephony
    else -> Category.Logic
}
