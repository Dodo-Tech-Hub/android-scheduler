package io.github.dodotechhub.androidscheduler

import android.content.Context
import android.content.Intent
import io.github.dodotechhub.androidscheduler.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppSettingsTest {
    private val ctx: Context = RuntimeEnvironment.getApplication()

    @Test fun `defaults are auto and start after reboot`() {
        val s = AppSettings(ctx)
        assertEquals(ThemeMode.AUTO, s.themeMode.value)
        assertTrue(s.startAfterReboot)
    }

    @Test fun `values are written and read back`() {
        AppSettings(ctx).apply { setThemeMode(ThemeMode.DARK); startAfterReboot = false }
        val again = AppSettings(ctx)
        assertEquals(ThemeMode.DARK, again.themeMode.value)
        assertFalse(again.startAfterReboot)
    }

    @Test fun `unknown stored mode falls back to auto`() {
        ctx.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("theme_mode", "PURPLE").commit()
        assertEquals(ThemeMode.AUTO, AppSettings(ctx).themeMode.value)
    }

    @Test fun `boot honours the setting, an update always restarts`() {
        assertTrue(shouldStartEngine(Intent.ACTION_BOOT_COMPLETED, true))
        assertFalse(shouldStartEngine(Intent.ACTION_BOOT_COMPLETED, false))
        assertTrue(shouldStartEngine(Intent.ACTION_MY_PACKAGE_REPLACED, false))
        assertFalse(shouldStartEngine(Intent.ACTION_TIME_CHANGED, true))
    }
}
