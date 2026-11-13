# Feature Specification: Trigger Day Time

**Feature Branch**: `004-trigger-day-time`
**Created**: 2026-10-26
**Status**: Implemented
**Input**: Converted from OpenSpec change `trigger-day-time`.

## Overview

### Why

Running a macro at a set time on set days is the core use case of a scheduler app, and the user needs it first. The `001-macro-engine` change defines how triggers plug in but ships no real trigger, so nothing can fire yet except a debug fake.

### What Changes

- Add a Day/Time trigger type: one time of day (hour and minute) plus a set of weekdays. It fires once at that local time on each selected day.
- The trigger uses device local time and follows time zone and clock changes.
- A firing missed while the device was off is not delivered late.
- The trigger passes the fire time and weekday to the run as event details.
- Add a debug-only way to create a Day/Time test macro, since the app has no macro editor yet.

Depends on `001-macro-engine` (trigger interface, registry, service, run log).

### Capabilities

#### New Capabilities
- `day-time-trigger`: the Day/Time trigger type, its settings, when it fires, and how it handles time changes and missed times.

#### Modified Capabilities
- None. The trigger registers through the extension point defined by `macro-model`.

### Impact

- New trigger type registered under a stable type id.
- Uses the system alarm service for exact wake-ups; may need the "Alarms & reminders" special access on Android 12+ (to verify at targetSdk 28 on the Pixel).
- New receiver in the manifest for alarm and time/time-zone change broadcasts.
- Debug build gets a button to seed a test macro.

## User Scenarios & Testing

### day-time-trigger: Trigger settings

**Acceptance Scenarios**:
1. **Scenario: No weekday selected** — **When** a macro is saved with a Day/Time trigger that has no weekday **Then** the save is refused with an error naming the missing weekday
2. **Scenario: Settings survive restart** — **When** a macro with a Day/Time trigger set to 07:30 on Monday and Friday is saved and the app restarts **Then** the trigger still has 07:30 on Monday and Friday

### day-time-trigger: Fires at the set time on selected days

**Acceptance Scenarios**:
1. **Scenario: Selected day** — **When** the trigger is set to 07:00 on Monday and the local time reaches Monday 07:00 **Then** the macro runs once between 07:00 and 07:01
2. **Scenario: Unselected day** — **When** the trigger is set to 07:00 on Monday and the local time reaches Tuesday 07:00 **Then** the macro does not run
3. **Scenario: Device idle** — **When** the screen has been off and the device unplugged for an hour before the set time **Then** the macro still runs within one minute of the set time

### day-time-trigger: Follows local time changes

**Acceptance Scenarios**:
1. **Scenario: Time zone change** — **When** the trigger is set to 09:00 and the device time zone changes before 09:00 **Then** the macro runs at 09:00 in the new time zone
2. **Scenario: Clock set forward past the time** — **When** the trigger is set to 09:00 and the user sets the clock from 08:50 to 09:10 **Then** the macro does not run for that day and next runs at the following selected day's 09:00

### day-time-trigger: Daylight saving transitions

**Acceptance Scenarios**:
1. **Scenario: Time skipped by DST** — **When** the trigger is set to 02:30 on a selected day where local time jumps from 02:00 to 03:00 **Then** the macro runs once at 03:30 local time that day
2. **Scenario: Time repeated by DST** — **When** the trigger is set to 01:30 on a selected day where 01:30 occurs twice **Then** the macro runs once

### day-time-trigger: Missed times are not delivered late

**Acceptance Scenarios**:
1. **Scenario: Device off at set time** — **When** the trigger is set to 07:00 daily and the device is off from 06:50 to 07:20 **Then** the macro does not run at 07:20 and runs at 07:00 the next day

### day-time-trigger: Event details

**Acceptance Scenarios**:
1. **Scenario: Details available to actions** — **When** the trigger fires for Monday 07:00 **Then** actions in that run can read the time `07:00` and the weekday `Monday`

### day-time-trigger: Exact alarm access

**Acceptance Scenarios**:
1. **Scenario: Access denied** — **When** exact alarms are blocked for the app and a macro with a Day/Time trigger is enabled **Then** the macro shows an error naming "Alarms & reminders" and the run log does not record late runs

## Requirements

### Functional Requirements

- **FR-001** (day-time-trigger, ADDED): **Trigger settings**. A Day/Time trigger SHALL have a time of day (hour 0-23, minute 0-59) and a set of one or more weekdays. A trigger with no weekday selected SHALL be refused on save.
- **FR-002** (day-time-trigger, ADDED): **Fires at the set time on selected days**. While armed, the trigger SHALL fire once at the set local time on each selected weekday, within one minute of that time, including when the device is idle or the screen is off. It SHALL NOT fire on unselected days.
- **FR-003** (day-time-trigger, ADDED): **Follows local time changes**. The trigger SHALL use the device's current local time. When the time zone or clock changes, the next fire SHALL be recalculated against the new local time.
- **FR-004** (day-time-trigger, ADDED): **Daylight saving transitions**. When the set time does not exist on a day because clocks jump forward, the trigger SHALL fire once that day, at the set time shifted forward by the length of the gap. When the set time occurs twice because clocks fall back, the trigger SHALL fire once, at the first occurrence.
- **FR-005** (day-time-trigger, ADDED): **Missed times are not delivered late**. If the device is off or the trigger is not armed at the set time, the trigger SHALL NOT fire for that time later. It SHALL fire at the next selected time after it is armed again.
- **FR-006** (day-time-trigger, ADDED): **Event details**. A firing SHALL pass the event the scheduled local time (HH:mm) and the weekday name as details.
- **FR-007** (day-time-trigger, ADDED): **Exact alarm access**. If the system blocks exact alarms for the app, the trigger SHALL declare the "Alarms & reminders" special access as missing, and the app SHALL show an error naming it on the macro instead of firing at an inexact time.

### Capabilities affected
- `day-time-trigger`

## Success Criteria

N/A
