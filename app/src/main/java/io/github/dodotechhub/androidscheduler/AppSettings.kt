package io.github.dodotechhub.androidscheduler

import android.content.Context
import io.github.dodotechhub.androidscheduler.ui.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** User preferences in app-private storage (excluded from backup with the rest of the app data). */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val theme = MutableStateFlow(readTheme())

    /** Observed by the UI so a change redraws at once. */
    val themeMode: StateFlow<ThemeMode> = theme

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        theme.value = mode
    }

    var startAfterReboot: Boolean
        get() = prefs.getBoolean(KEY_BOOT, true)
        set(value) = prefs.edit().putBoolean(KEY_BOOT, value).apply()

    private fun readTheme() = ThemeMode.values().firstOrNull { it.name == prefs.getString(KEY_THEME, null) } ?: ThemeMode.AUTO

    companion object {
        private const val KEY_THEME = "theme_mode"
        private const val KEY_BOOT = "start_after_reboot"
    }
}
