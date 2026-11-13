# Tasks: Settings Screen

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Store and theme

- [x] 1.1 Add `AppSettings` (SharedPreferences "settings": `theme_mode` AUTO/LIGHT/DARK default AUTO, `start_after_reboot` default true, unknown values fall back to defaults, `themeMode` as `StateFlow`) and create it on `App`. Verify a Robolectric test: defaults, write then read back, unknown value falls back.
- [x] 1.2 Make `AppTheme` take a mode (default AUTO) and `MainActivity` pass the collected `themeMode`. Verify `ThemeTest`: LIGHT gives the light background with the system in dark mode, DARK the dark one in light mode, AUTO follows the system.

## 2. Screen and navigation

- [x] 2.1 Add `Tab.Settings` (Settings icon) after Permissions and route it in `MainActivity`; no gear. Verify `HomeTest` shows the Settings label and selects it.
- [x] 2.2 Add `SettingsScreen` with Appearance (ChoiceRow Auto/Light/Dark), Macros ("Start after reboot" switch with explanation), Run log (clear with inline confirm stating the count; disabled when empty), About (version, "Apache License 2.0", "Source code" and "Releases" links). Verify UI tests: mode choice calls back, switch toggles, clear needs confirm and cancel keeps entries, version text shows.
- [x] 2.3 Add `RunLog.clear()` (empties and calls `onChange`). Verify `RunLogTest`: entries gone and the saved list is empty.
- [x] 2.4 Not needed after the move to Spec Kit (no merged capability spec files). Original intent: "Three home tabs" becomes "Four home tabs" (Settings added).

## 3. Boot

- [x] 3.1 `BootReceiver` starts the engine on `BOOT_COMPLETED` only when `start_after_reboot` is on; `MY_PACKAGE_REPLACED` and time changes unchanged; `MainActivity.onCreate` calls `EngineService.startIfNeeded` so opening the app starts it. Verify a Robolectric test of the receiver with the setting on and off (engine start called or not).

## 4. Docs and checks

- [x] 4.1 Update `docs/ui-guide.md` (Settings tab, Settings screen, inline confirm pattern). Run `./gradlew testDebugUnitTest assembleDebug` and check spec consistency. Verify both pass.
- [ ] 4.2 Pixel: switch Auto/Light/Dark and see it apply at once, also against the system mode; clear the log (confirm and cancel); open both About links; reboot with "Start after reboot" off and check the engine notification is absent, then on and present. Note results here. TalkBack deferred until the phone is at hand.
