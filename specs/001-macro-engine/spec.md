# Feature Specification: Macro Engine

**Feature Branch**: `001-macro-engine`
**Created**: 2026-10-26
**Status**: Implemented
**Input**: Converted from OpenSpec change `macro-engine`.

## Overview

### Why

The app has no code yet. Every trigger, action and constraint in the MVP (see `research/macrodroid-features.md`) needs a shared core to plug into: a macro model, a way to run macros when events occur, storage that survives restarts, and a background component that keeps triggers alive. Building the core first lets each feature change be a small plug-in.

### What Changes

- Define a macro as: a name, an enabled flag, one or more triggers (any one starts the macro), zero or more constraints (all must pass), and an ordered list of actions.
- Define extension points so a feature change adds one trigger, action or constraint type without touching the engine.
- Run a macro when one of its triggers fires: check constraints, then run actions in order. A failing action is logged and skipped; later actions still run.
- Store macros on the device and reload them after app restart and reboot.
- Run a foreground service with a persistent notification so triggers keep listening, and restart it after boot.
- Keep a capped run log of recent macro runs and action failures.
- Scaffold of the Android project itself (Gradle, Compose shell, targetSdk 28) is part of this change because nothing exists to build on. No user-facing macro editor UI beyond a minimal list/toggle screen to prove the engine on device.

Not in this change: any concrete trigger/action/constraint (one change each), variables and magic text, control flow (if/loop/wait), per-action constraints, import/export, a full macro editor.

### Capabilities

#### New Capabilities
- `macro-model`: macro structure, trigger/action/constraint extension points, and run semantics (OR triggers, AND constraints, sequential actions, failure handling).
- `macro-persistence`: saving, loading and enabling/disabling macros across restarts.
- `background-execution`: foreground service lifetime, boot restart, and the run log.

#### Modified Capabilities

N/A

### Impact

- New Android project at the repo root: Kotlin, Jetpack Compose, Gradle KTS, compileSdk latest, targetSdk 28, minSdk 26 (to confirm against the Pixel).
- Manifest: foreground-service and `RECEIVE_BOOT_COMPLETED` permissions, a service, a boot receiver.
- Dependency: a JSON serialization library (kotlinx.serialization) for storage.
- Defers the unverified targetSdk 28 risks on Android 16 (foreground service start from boot, notification permission) to on-device checks listed in `plan.md`.

## User Scenarios & Testing

### background-execution: Foreground service while macros are enabled

**Acceptance Scenarios**:
1. **Scenario: Enable first macro** — **When** a user enables a macro and no other macro is enabled **Then** the service starts and the notification appears
2. **Scenario: Disable last macro** — **When** a user disables the only enabled macro **Then** the service stops and the notification disappears

### background-execution: Triggers keep working with the app closed

**Acceptance Scenarios**:
1. **Scenario: Swipe away** — **When** a macro is enabled, the user swipes the app from recents, and the macro's trigger event occurs **Then** the macro runs

### background-execution: Restart after boot

**Acceptance Scenarios**:
1. **Scenario: Reboot with enabled macro** — **When** the device reboots with one macro enabled **Then** the service is running after boot without the user opening the app
2. **Scenario: Reboot with nothing enabled** — **When** the device reboots and no macro is enabled **Then** the service is not started

### background-execution: Notification shows engine state

**Acceptance Scenarios**:
1. **Scenario: Count shown** — **When** three macros are enabled **Then** the notification states three enabled macros

### background-execution: Run log

**Acceptance Scenarios**:
1. **Scenario: Log a run** — **When** a macro runs and one action fails **Then** the log has an entry with the macro name, the failed action, and the reason
2. **Scenario: Cap reached** — **When** the log holds its maximum entries and a new entry is added **Then** the oldest entry is removed

### background-execution: Battery optimization guidance

**Acceptance Scenarios**:
1. **Scenario: Optimization on** — **When** the app is subject to battery optimization and a macro is enabled **Then** the app shows a notice with a link to the system setting

### macro-model: Macro structure

**Acceptance Scenarios**:
1. **Scenario: Macro without a trigger is rejected** — **When** a macro is saved with no triggers **Then** the save is refused with an error naming the missing trigger
2. **Scenario: Macro with no actions is allowed** — **When** a macro with one trigger and no actions is saved **Then** the save succeeds and the macro can fire without effect

### macro-model: Triggers combine with OR

**Acceptance Scenarios**:
1. **Scenario: Either trigger starts the macro** — **When** a macro has triggers A and B and trigger B fires **Then** the macro runs once
2. **Scenario: Disabled macro ignores triggers** — **When** a disabled macro's trigger event occurs **Then** no run starts and nothing is logged as a failure

### macro-model: Constraints combine with AND

**Acceptance Scenarios**:
1. **Scenario: One constraint fails** — **When** a macro has two constraints and one returns false at trigger time **Then** no actions run and the run log records the macro as skipped by constraint
2. **Scenario: No constraints** — **When** a macro has no constraints and a trigger fires **Then** actions run

### macro-model: Sequential actions with failure isolation

**Acceptance Scenarios**:
1. **Scenario: Middle action fails** — **When** a macro has actions 1, 2, 3 and action 2 throws an error **Then** action 3 still runs and the run log records the failure of action 2 with its reason
2. **Scenario: Missing permission** — **When** an action needs a permission the user has not granted **Then** the action is skipped, the failure is logged naming the permission, and the macro continues

### macro-model: Extension points for feature types

**Acceptance Scenarios**:
1. **Scenario: New type is available** — **When** a new action type is registered **Then** macros can contain it, and it is saved and reloaded by type id
2. **Scenario: Unknown type on load** — **When** a stored macro references a type id that is not registered **Then** the macro loads as disabled with a recorded error, and other macros load normally

### macro-model: Triggers listen only while armed

**Acceptance Scenarios**:
1. **Scenario: Disable stops listening** — **When** a user disables a macro **Then** its triggers stop listening and no further runs start

### macro-model: Trigger event data

**Acceptance Scenarios**:
1. **Scenario: Event reaches actions** — **When** a trigger fires with a detail such as a sender name **Then** actions in that run can read that detail

### macro-persistence: Macros persist across restarts

**Acceptance Scenarios**:
1. **Scenario: Restart keeps macros** — **When** a user creates two macros, enables one, and the app is force-stopped and reopened **Then** both macros exist and only the enabled one is enabled

### macro-persistence: Changes are saved before reporting success

**Acceptance Scenarios**:
1. **Scenario: Process killed after edit** — **When** a user toggles a macro off and the process is killed immediately after the toggle completes **Then** the macro is still off on next start

### macro-persistence: Damaged data does not lose other macros

**Acceptance Scenarios**:
1. **Scenario: One corrupt macro** — **When** the stored data for one of three macros is unreadable **Then** the other two load and the app shows an error naming the unreadable one

### macro-persistence: Stored data carries a format version

**Acceptance Scenarios**:
1. **Scenario: Data from a newer version** — **When** the stored format version is higher than the app supports **Then** the app loads nothing, does not overwrite the data, and shows a message that the data is from a newer version

## Requirements

### Functional Requirements

- **FR-001** (background-execution, ADDED): **Foreground service while macros are enabled**. While at least one macro is enabled, the app SHALL run a foreground service with a visible persistent notification. When no macro is enabled, the service SHALL stop.
- **FR-002** (background-execution, ADDED): **Triggers keep working with the app closed**. With the service running, enabled macros SHALL keep firing after the app's screen is closed or swiped from recents.
- **FR-003** (background-execution, ADDED): **Restart after boot**. After the device finishes booting, the app SHALL restart the service if at least one macro is enabled.
- **FR-004** (background-execution, ADDED): **Notification shows engine state**. The persistent notification SHALL show how many macros are enabled and SHALL open the app when tapped.
- **FR-005** (background-execution, ADDED): **Run log**. The app SHALL keep a capped log of recent runs and failures, each with a time, macro name, outcome (ran, skipped by constraint, action failed) and a reason for any failure. The user SHALL be able to view it in the app. When the cap is reached the oldest entries SHALL be dropped.
- **FR-006** (background-execution, ADDED): **Battery optimization guidance**. The app SHALL show the user when battery optimization is on for the app and SHALL link to the system screen to turn it off.
- **FR-007** (macro-model, ADDED): **Macro structure**. A macro SHALL have a unique id, a name, an enabled flag, at least one trigger, zero or more constraints, and an ordered list of zero or more actions.
- **FR-008** (macro-model, ADDED): **Triggers combine with OR**. A macro SHALL run when any one of its triggers fires. Each firing SHALL start exactly one run.
- **FR-009** (macro-model, ADDED): **Constraints combine with AND**. Before running actions, the engine SHALL evaluate every constraint on the macro. Actions SHALL run only if all constraints pass.
- **FR-010** (macro-model, ADDED): **Sequential actions with failure isolation**. Actions SHALL run one at a time in list order. If an action fails, the engine SHALL record the failure and continue with the next action.
- **FR-011** (macro-model, ADDED): **Extension points for feature types**. The engine SHALL allow a trigger, action or constraint type to be added by registering it under a stable type id, without changing engine code. Each type SHALL declare the permissions or special access it needs.
- **FR-012** (macro-model, ADDED): **Triggers listen only while armed**. A trigger SHALL listen for its event only while its macro is enabled and the engine is running. Disabling a macro SHALL stop its triggers from listening.
- **FR-013** (macro-model, ADDED): **Trigger event data**. A trigger firing SHALL pass the engine an event that names the trigger and may carry text details. Constraints and actions of that run SHALL be able to read the event.
- **FR-014** (macro-persistence, ADDED): **Macros persist across restarts**. The app SHALL store every created or changed macro on the device and SHALL load the same macros, with the same enabled state, after the app process restarts or the device reboots.
- **FR-015** (macro-persistence, ADDED): **Changes are saved before reporting success**. A create, edit, delete or enable/disable action SHALL be written to storage before the app reports it as done.
- **FR-016** (macro-persistence, ADDED): **Damaged data does not lose other macros**. If stored data for one macro cannot be read, the app SHALL still load every other macro and SHALL tell the user which macro could not be loaded.
- **FR-017** (macro-persistence, ADDED): **Stored data carries a format version**. Stored data SHALL include a format version. The app SHALL refuse to overwrite data written by a newer version.

### Capabilities affected
- `background-execution`
- `macro-model`
- `macro-persistence`

## Success Criteria

N/A
