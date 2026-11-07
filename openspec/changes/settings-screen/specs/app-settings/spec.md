## Purpose

Gives users one screen for their own preferences: how the app looks, whether the engine starts after a reboot, emptying the run log, and which version they run and where it comes from.

## ADDED Requirements

### Requirement: Settings screen
The app SHALL offer a Settings screen as the fourth home tab, "Settings", after "Permissions", with an icon and a text label in the bottom bar. Settings SHALL be kept in app-private storage and survive a restart.

#### Scenario: Open settings
- **WHEN** the user taps "Settings" in the bottom bar
- **THEN** the Settings screen shows with the bottom bar and the Settings tab is marked selected

#### Scenario: Settings survive restart
- **WHEN** the user picks Dark and the app restarts
- **THEN** the app opens in the dark theme and Settings shows Dark selected

### Requirement: Theme setting
Settings SHALL offer a theme with the choices Auto, Light and Dark, all visible at once, with Auto as the default. The choice SHALL apply at once, without a restart.

#### Scenario: Default
- **WHEN** the user opens Settings for the first time
- **THEN** Auto is selected

#### Scenario: Pick a mode
- **WHEN** the user picks Light while the system is in dark mode
- **THEN** the app redraws in the light theme without restarting

### Requirement: Start after reboot setting
Settings SHALL offer "Start after reboot" as an on/off switch, on by default.

#### Scenario: Default on
- **WHEN** the user opens Settings for the first time
- **THEN** "Start after reboot" is on

### Requirement: Clear run log
Settings SHALL offer a "Clear run log" button. Tapping it SHALL first ask for confirmation on the same screen, stating how many entries will be removed; only on confirm SHALL the run log be emptied, in the app and in storage.

#### Scenario: Confirm
- **WHEN** the log holds 35 entries and the user taps "Clear run log" and then confirms
- **THEN** the Logs tab says nothing has run yet, and after a restart the log is still empty

#### Scenario: Cancel
- **WHEN** the user taps "Clear run log" and then cancels
- **THEN** the log keeps all its entries

### Requirement: About
Settings SHALL show the app version and the licence (Apache License 2.0), and SHALL offer links that open the project's source code and its releases page in the browser. The app itself SHALL make no network request for this.

#### Scenario: Version shown
- **WHEN** the user opens Settings on version 0.1.0
- **THEN** the About section reads version 0.1.0

#### Scenario: Releases link
- **WHEN** the user taps the releases link
- **THEN** the browser opens the project's GitHub releases page
