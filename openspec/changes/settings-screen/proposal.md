# Proposal

## Why

The app has no place for user preferences. The theme always follows the system, the engine always restarts after a reboot, the run log can only be exported, never emptied, and a sideloaded user cannot see which version they run or where updates come from.

## What Changes

- Add a **Settings** screen, as a fourth home tab next to Permissions, with the bottom bar like the other tabs.
- **Theme**: Auto (default, follows the system), Light or Dark. Applies at once, without a restart.
- **Start after reboot**: on by default (today's behavior). When off, the engine does not start by itself after the phone restarts; it starts the next time the user opens the app with a macro enabled.
- **Clear run log**: a button with an inline confirm step that empties the run log.
- **About**: the app version, links to the source code and to the releases page on GitHub, and the licence (Apache License 2.0).
- Settings are kept in app-private storage and, like all app data, are not backed up.

Assumptions: Settings is a tab, not a gear (user preference); the confirm for clearing is inline on the Settings screen, not a dialog, following the UI guide's "no dialogs" rule; "Start after reboot" covers the boot broadcast only, so an app update still restarts a running engine; the About links open the phone's browser and the app itself makes no network request.

Out of scope: pausing all macros (considered, not chosen), log size, language, export or import of macros, hiding the engine notification (Android does not allow it for a foreground service).

## Capabilities

### New Capabilities
- `app-settings`: the Settings screen, how it is opened, and its settings (theme, start after reboot, clear run log, about).

### Modified Capabilities
- `app-ui`: "Light and dark theme" follows the user's theme instead of always the system.
- `background-execution`: "Restart after boot" also depends on the "Start after reboot" setting.

## Impact

- New `ui/SettingsScreen.kt` and a small settings store (`SharedPreferences`); `ui/Theme.kt` (`AppTheme` takes the mode); `ui/Home.kt` (`Tab.Settings`); `MainActivity.kt` (tab route, theme state); `BootReceiver.kt` (reads the setting); `engine/Runner.kt` (`RunLog.clear()`); `docs/ui-guide.md`; tests.
- No manifest, permission or dependency change. The "Run log" requirement itself is not changed (clearing is a new requirement in `app-settings`), so this does not collide with `export-run-log`.
