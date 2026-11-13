# Feature Specification: Settings Screen

**Feature Branch**: `017-settings-screen`
**Created**: 2026-11-08
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `settings-screen`.

## Overview

### Why

The app has no place for user preferences. The theme always follows the system, the engine always restarts after a reboot, the run log can only be exported, never emptied, and a sideloaded user cannot see which version they run or where updates come from.

### What Changes

- Add a **Settings** screen, as a fourth home tab next to Permissions, with the bottom bar like the other tabs.
- **Theme**: Auto (default, follows the system), Light or Dark. Applies at once, without a restart.
- **Start after reboot**: on by default (today's behavior). When off, the engine does not start by itself after the phone restarts; it starts the next time the user opens the app with a macro enabled.
- **Clear run log**: a button with an inline confirm step that empties the run log.
- **About**: the app version, links to the source code and to the releases page on GitHub, and the licence (Apache License 2.0).
- Settings are kept in app-private storage and, like all app data, are not backed up.

Assumptions: Settings is a tab, not a gear (user preference); the confirm for clearing is inline on the Settings screen, not a dialog, following the UI guide's "no dialogs" rule; "Start after reboot" covers the boot broadcast only, so an app update still restarts a running engine; the About links open the phone's browser and the app itself makes no network request.

Out of scope: pausing all macros (considered, not chosen), log size, language, export or import of macros, hiding the engine notification (Android does not allow it for a foreground service).

### Capabilities

New Capabilities
- `app-settings`: the Settings screen, how it is opened, and its settings (theme, start after reboot, clear run log, about).

Modified Capabilities
- `app-ui`: "Light and dark theme" follows the user's theme instead of always the system.
- `background-execution`: "Restart after boot" also depends on the "Start after reboot" setting.

### Impact

- New `ui/SettingsScreen.kt` and a small settings store (`SharedPreferences`); `ui/Theme.kt` (`AppTheme` takes the mode); `ui/Home.kt` (`Tab.Settings`); `MainActivity.kt` (tab route, theme state); `BootReceiver.kt` (reads the setting); `engine/Runner.kt` (`RunLog.clear()`); `docs/ui-guide.md`; tests.
- No manifest, permission or dependency change. The "Run log" requirement itself is not changed (clearing is a new requirement in `app-settings`), so this does not collide with `018-export-run-log`.

### Purpose (app-settings)

Gives users one screen for their own preferences: how the app looks, whether the engine starts after a reboot, emptying the run log, and which version they run and where it comes from.

## User Scenarios & Testing

### app-settings: Settings screen

**Acceptance Scenarios**:
1. **Scenario: Open settings** — **When** the user taps "Settings" in the bottom bar **Then** the Settings screen shows with the bottom bar and the Settings tab is marked selected
2. **Scenario: Settings survive restart** — **When** the user picks Dark and the app restarts **Then** the app opens in the dark theme and Settings shows Dark selected

### app-settings: Theme setting

**Acceptance Scenarios**:
1. **Scenario: Default** — **When** the user opens Settings for the first time **Then** Auto is selected
2. **Scenario: Pick a mode** — **When** the user picks Light while the system is in dark mode **Then** the app redraws in the light theme without restarting

### app-settings: Start after reboot setting

**Acceptance Scenarios**:
1. **Scenario: Default on** — **When** the user opens Settings for the first time **Then** "Start after reboot" is on

### app-settings: Clear run log

**Acceptance Scenarios**:
1. **Scenario: Confirm** — **When** the log holds 35 entries and the user taps "Clear run log" and then confirms **Then** the Logs tab says nothing has run yet, and after a restart the log is still empty
2. **Scenario: Cancel** — **When** the user taps "Clear run log" and then cancels **Then** the log keeps all its entries

### app-settings: About

**Acceptance Scenarios**:
1. **Scenario: Version shown** — **When** the user opens Settings on version 0.1.0 **Then** the About section reads version 0.1.0
2. **Scenario: Releases link** — **When** the user taps the releases link **Then** the browser opens the project's GitHub releases page

### app-ui: Light and dark theme

**Acceptance Scenarios**:
1. **Scenario: System switches to dark** — **When** the theme is Auto, the app is open and the user turns on system dark mode **Then** the app redraws in the dark theme without restarting and without losing what is on screen
2. **Scenario: Fixed mode ignores the system** — **When** the theme is Light and the user turns on system dark mode **Then** the app stays in the light theme
3. **Scenario: Readable in both themes** — **When** any screen is shown in light or dark theme **Then** body text meets a contrast ratio of at least 4.5:1 against its background

### background-execution: Restart after boot

**Acceptance Scenarios**:
1. **Scenario: Reboot with enabled macro** — **When** the device reboots with one macro enabled and "Start after reboot" on **Then** the service is running after boot without the user opening the app
2. **Scenario: Reboot with nothing enabled** — **When** the device reboots and no macro is enabled **Then** the service is not started
3. **Scenario: Start after reboot off** — **When** the device reboots with one macro enabled and "Start after reboot" off **Then** the service is not started until the user opens the app

## Requirements

### Functional Requirements

- **FR-001** (app-settings, ADDED): **Settings screen**. The app SHALL offer a Settings screen as the fourth home tab, "Settings", after "Permissions", with an icon and a text label in the bottom bar. Settings SHALL be kept in app-private storage and survive a restart.
- **FR-002** (app-settings, ADDED): **Theme setting**. Settings SHALL offer a theme with the choices Auto, Light and Dark, all visible at once, with Auto as the default. The choice SHALL apply at once, without a restart.
- **FR-003** (app-settings, ADDED): **Start after reboot setting**. Settings SHALL offer "Start after reboot" as an on/off switch, on by default.
- **FR-004** (app-settings, ADDED): **Clear run log**. Settings SHALL offer a "Clear run log" button. Tapping it SHALL first ask for confirmation on the same screen, stating how many entries will be removed; only on confirm SHALL the run log be emptied, in the app and in storage.
- **FR-005** (app-settings, ADDED): **About**. Settings SHALL show the app version and the licence (Apache License 2.0), and SHALL offer links that open the project's source code and its releases page in the browser. The app itself SHALL make no network request for this.
- **FR-006** (app-ui, MODIFIED): **Light and dark theme**. The app SHALL show the theme chosen in the theme setting: in Auto, a light theme when the system is in light mode and a dark theme when the system is in dark mode; in Light or Dark, that theme whatever the system says. It SHALL switch without a restart when the setting or, in Auto, the system changes. All text and icons SHALL stay readable in both themes.
- **FR-007** (background-execution, MODIFIED): **Restart after boot**. After the device finishes booting, the app SHALL restart the service if at least one macro is enabled and the "Start after reboot" setting is on.

### Capabilities affected

- `app-settings`
- `app-ui`
- `background-execution`

## Success Criteria

N/A
