# Feature Specification: Battery Level Trigger

**Feature Branch**: `014-battery-level-trigger`
**Created**: 2026-11-08
**Status**: Implemented
**Input**: Converted from OpenSpec change `battery-level-trigger`.

## Overview

### Why

Battery level is one of the first picks in `research/macrodroid-features.md`: it needs no permission and proves a broadcast-driven trigger in the foreground service. Users want "when battery goes below 20%" style macros, with more than one comparison.

### What Changes

- Add a **Battery level** trigger with a comparison operator (less than, at most, equal to, at least, greater than), a percentage (0 to 100), and an optional charging filter (any, charging, not charging).
- The trigger fires when its condition turns from false to true (edge), not on every battery tick.
- The event carries `level` and `charging` details for later actions.
- Add its editor and category line.

Assumptions: arming the trigger (enabling the macro, boot) records the current state and does not fire, so a macro enabled at 15% with "below 20%" waits for the next crossing; "not equal to" is left out; the charging filter is part of the condition, so plugging in or out can fire it.

Out of scope: a Battery level constraint (same operators, later change), battery temperature, Power connected trigger, Battery saver state.

### Capabilities

New Capabilities
- `battery-level-trigger`: operators, threshold, charging filter, edge firing, event details, platform needs.

Modified Capabilities
- None.

### Impact

- New `trigger/BatteryLevelTrigger.kt`, `trigger/AndroidBattery.kt`, `trigger/BatteryLevelEditor.kt`; registration in `App.kt`; one line in `categoryOf`.
- No manifest change, no permission, no stored-format change beyond the new type's config.

### Purpose (battery-level-trigger)

Starts a macro when the battery level crosses a threshold the user sets, optionally only while charging or not charging.

## User Scenarios & Testing

### battery-level-trigger: Settings

**Acceptance Scenarios**:
1. **Scenario: Settings survive restart** — **When** a macro with a Battery level trigger "less than 20%, not charging" is saved and the app restarts **Then** the trigger still reads "less than 20%, not charging"
2. **Scenario: Percentage out of range** — **When** the user enters a percentage below 0 or above 100 or leaves it empty **Then** the editor shows a message asking for a number from 0 to 100 and the macro cannot be saved

### battery-level-trigger: Fires when the condition becomes true

**Acceptance Scenarios**:
1. **Scenario: Crossing below** — **When** the trigger is "less than 20%, any" and the level falls from 21% to 20% to 19% **Then** it fires once, at 19%
2. **Scenario: Staying below** — **When** the level then falls from 19% to 18% to 17% **Then** it does not fire again
3. **Scenario: Re-arms** — **When** the level rises to 20% and later falls to 19% again **Then** it fires again
4. **Scenario: Equal to** — **When** the trigger is "equal to 50%, any" and the level moves from 51% to 50% **Then** it fires once
5. **Scenario: Charging filter flips the condition** — **When** the trigger is "less than 20%, not charging", the level is 15% and the charger is plugged in and then unplugged **Then** it fires once, when the charger is unplugged

### battery-level-trigger: Arming does not fire

**Acceptance Scenarios**:
1. **Scenario: Enabled while already low** — **When** a macro with "less than 20%, any" is enabled at 15% **Then** the macro does not run until the level has risen to 20% or more and fallen below 20% again

### battery-level-trigger: Event details

**Acceptance Scenarios**:
1. **Scenario: Details available to actions** — **When** the trigger fires at 19% while not charging **Then** actions in that run can read `level` = `19` and `charging` = `false`

### battery-level-trigger: Listens only while armed

**Acceptance Scenarios**:
1. **Scenario: Disable stops listening** — **When** the only macro using a Battery level trigger is disabled and the level crosses its threshold **Then** nothing fires

### battery-level-trigger: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is installed and a Battery level macro is enabled **Then** no permission prompt and no extra setup step is asked for

### battery-level-trigger: Editor wording

**Acceptance Scenarios**:
1. **Scenario: Summary** — **When** a trigger is "at least 80%, charging" **Then** its summary reads "Battery is at least 80%, charging"

## Requirements

### Functional Requirements

- **FR-001** (battery-level-trigger, ADDED): **Settings**. A Battery level trigger SHALL have one comparison, one percentage from 0 to 100, and one charging filter. The comparison SHALL be one of: less than, at most, equal to, at least, greater than. The charging filter SHALL be one of: any, charging, not charging. All settings SHALL be saved and reloaded with the macro.
- **FR-002** (battery-level-trigger, ADDED): **Fires when the condition becomes true**. The trigger SHALL fire when its condition changes from not met to met, where the condition is the comparison of the battery percentage with the threshold AND the charging filter. It SHALL NOT fire again while the condition stays met, and SHALL fire again after the condition has become not met and then met again.
- **FR-003** (battery-level-trigger, ADDED): **Arming does not fire**. When the trigger is armed (macro enabled, app restart, device boot), it SHALL read the current level and charging state and SHALL NOT fire for a condition that is already met at that moment.
- **FR-004** (battery-level-trigger, ADDED): **Event details**. A firing SHALL pass the event the battery percentage as `level` and whether the device is charging as `charging` (`true` or `false`).
- **FR-005** (battery-level-trigger, ADDED): **Listens only while armed**. The trigger SHALL listen for battery changes only while armed and SHALL stop listening when disarmed.
- **FR-006** (battery-level-trigger, ADDED): **Platform requirements**. The Battery level trigger SHALL need no permission, no Accessibility service, no ADB or Shizuku grant and no old targetSdk. It relies on the foreground service to stay armed.
- **FR-007** (battery-level-trigger, ADDED): **Editor wording**. The editor SHALL show the comparison in everyday words ("is below", "is at most", "is exactly", "is at least", "is above"), and the summary line SHALL read like "Battery is below 20%, not charging". The comparison and charging filter SHALL be chosen with the shared choice components, with every option visible.

### Capabilities affected

- `battery-level-trigger`

## Success Criteria

N/A
