# background-execution Specification

## Purpose

Keeps enabled macros working when the app is closed or the device restarts, shows the user that the engine is running, and records recent runs so they can see what happened.

## Requirements

### Requirement: Foreground service while macros are enabled
While at least one macro is enabled, the app SHALL run a foreground service with a visible persistent notification. When no macro is enabled, the service SHALL stop.

#### Scenario: Enable first macro
- **WHEN** a user enables a macro and no other macro is enabled
- **THEN** the service starts and the notification appears

#### Scenario: Disable last macro
- **WHEN** a user disables the only enabled macro
- **THEN** the service stops and the notification disappears

### Requirement: Triggers keep working with the app closed
With the service running, enabled macros SHALL keep firing after the app's screen is closed or swiped from recents.

#### Scenario: Swipe away
- **WHEN** a macro is enabled, the user swipes the app from recents, and the macro's trigger event occurs
- **THEN** the macro runs

### Requirement: Restart after boot
After the device finishes booting, the app SHALL restart the service if at least one macro is enabled.

#### Scenario: Reboot with enabled macro
- **WHEN** the device reboots with one macro enabled
- **THEN** the service is running after boot without the user opening the app

#### Scenario: Reboot with nothing enabled
- **WHEN** the device reboots and no macro is enabled
- **THEN** the service is not started

### Requirement: Notification shows engine state
The persistent notification SHALL show how many macros are enabled and SHALL open the app when tapped.

#### Scenario: Count shown
- **WHEN** three macros are enabled
- **THEN** the notification states three enabled macros

### Requirement: Run log
The app SHALL keep a capped log of recent runs and failures, each with a time, macro name, outcome (ran, skipped by constraint, action failed) and a reason for any failure. The user SHALL be able to view it in the app. When the cap is reached the oldest entries SHALL be dropped.

#### Scenario: Log a run
- **WHEN** a macro runs and one action fails
- **THEN** the log has an entry with the macro name, the failed action, and the reason

#### Scenario: Cap reached
- **WHEN** the log holds its maximum entries and a new entry is added
- **THEN** the oldest entry is removed

### Requirement: Battery optimization guidance
The app SHALL show the user when battery optimization is on for the app and SHALL link to the system screen to turn it off.

#### Scenario: Optimization on
- **WHEN** the app is subject to battery optimization and a macro is enabled
- **THEN** the app shows a notice with a link to the system setting
