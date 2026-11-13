# Implementation Plan: Settings Screen

**Branch**: `017-settings-screen` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `AppTheme` (`ui/Theme.kt`) picks colors from `isSystemInDarkTheme()`. The activity handles `uiMode` itself, so a theme change only needs a recomposition.
- Navigation is a `Dest` stack in `EditorViewModel` (`Macros`, `Edit`, `Item`); home tabs are `Tab` values shown under `Dest.Macros`. Each home screen is an `ObjectScreen` with an `actions` slot (Logs already uses it for "Export log").
- `BootReceiver` calls `EngineService.startIfNeeded` on `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED`.
- `RunLog` (in `engine/Runner.kt`) keeps entries and persists through `onChange`; it has no clear.
- The only preferences today are the permission "asked before" flags (`SharedPreferences`). `allowBackup="false"` already keeps app data out of backups. Version is `versionName` in `app/build.gradle.kts` (`0.1.0`); `BuildConfig` is not enabled. The repo is `github.com/Dodo-Tech-Hub/android-scheduler`, licence Apache 2.0.

## Goals / Non-Goals

**Goals:**
- One Settings screen with four items, live theme switching, persistence.

**Non-Goals:**
- Pause all macros, log size, language, macro import/export.

## Decisions

**1. `AppSettings` over one `SharedPreferences` file ("settings").** Keys `theme_mode` (`AUTO`/`LIGHT`/`DARK`) and `start_after_reboot` (boolean). It exposes `themeMode` as a `StateFlow` so the UI recomposes on change, and plain getters for `BootReceiver`. Lives on `App` like `alarmsBlocked`. Why: two values; DataStore would add a dependency for no gain. Unknown stored values fall back to the default.

**2. `AppTheme(mode)`.** `dark = when (mode) { AUTO -> isSystemInDarkTheme(); LIGHT -> false; DARK -> true }`. `MainActivity` collects `themeMode` and passes it. Why: one place decides; previews and tests call `AppTheme()` with the default `AUTO`, so they keep working.

**3. Navigation: a fourth `Tab.Settings`** (icon `Icons.Filled.Settings`) after Permissions, shown through `HomeBar` like the other tabs; no separate destination and no gear. Why: the user prefers it beside Permissions, and it needs no extra back handling.

**4. Settings screen layout** (`ui/SettingsScreen.kt`, an `ObjectScreen` with the home bottom bar): sections "Appearance" (theme as a `ChoiceRow` of three), "Macros" ("Start after reboot" switch row, with a one-line explanation), "Run log" (button), "About" (version, licence text, two text buttons "Source code" and "Releases").

**5. Clear with inline confirm.** First tap replaces the button with "Remove all N entries?" and two buttons, "Clear" and "Cancel". Why: the UI guide allows no dialogs except system pickers, and a destructive action still needs a second step. Clear calls `RunLog.clear()`, which empties the list and calls `onChange`, so the file is rewritten empty through the existing path. With an empty log the button is disabled with the note "The run log is empty".

**6. Boot.** `BootReceiver` checks `start_after_reboot` only for `BOOT_COMPLETED`; `MY_PACKAGE_REPLACED` keeps starting the engine so an update does not silently stop running macros. Time-change handling is unchanged. Today the engine starts only from `BootReceiver`, from enabling a macro (`App.setEnabled`) and from a fired alarm; opening the app does not start it. So `MainActivity.onCreate` also calls `EngineService.startIfNeeded`, which is what makes "starts again when the app is opened" true (it does nothing when no macro is enabled or the service already runs).

**7. About links.** `Intent(ACTION_VIEW, Uri.parse("https://github.com/Dodo-Tech-Hub/android-scheduler"))` and `.../releases`. Version from `packageManager.getPackageInfo(packageName, 0).versionName`. The licence is shown as a name only, with the source link leading to the full text.

## Security

- Entry points: none new. No exported component or intent filter; `BootReceiver` already exists and only gains a preference check. The About links are implicit `ACTION_VIEW` intents to fixed `https` URLs written in the code.
- Permissions and special access: none.
- Data stored or logged: two preference values in app-private `SharedPreferences` (theme mode, start after reboot), excluded from backup by `allowBackup="false"`. Clearing deletes run log entries; nothing new is logged. The app makes no network request.

## Risks / Trade-offs

- [With "Start after reboot" off, users may forget macros are not running after a restart] → the switch's explanation says macros start again when the app is opened; the engine notification is the visible sign that macros run.
- [A fixed Light or Dark mode leaves the status and navigation bars in system colors] → acceptable; check on the Pixel and fix only if text becomes unreadable.
- [Inline confirm is less familiar than a dialog] → it states the count and needs a second tap, which is the safety the dialog would give.
