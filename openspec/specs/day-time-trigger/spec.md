# day-time-trigger Specification

## Purpose

Lets a macro start at a chosen time of day on chosen weekdays, using the device's local time, so users can schedule automations like "every weekday at 07:00".

## Requirements

### Requirement: Trigger settings
A Day/Time trigger SHALL have a time of day (hour 0-23, minute 0-59) and a set of one or more weekdays. A trigger with no weekday selected SHALL be refused on save.

#### Scenario: No weekday selected
- **WHEN** a macro is saved with a Day/Time trigger that has no weekday
- **THEN** the save is refused with an error naming the missing weekday

#### Scenario: Settings survive restart
- **WHEN** a macro with a Day/Time trigger set to 07:30 on Monday and Friday is saved and the app restarts
- **THEN** the trigger still has 07:30 on Monday and Friday

### Requirement: Fires at the set time on selected days
While armed, the trigger SHALL fire once at the set local time on each selected weekday, within one minute of that time, including when the device is idle or the screen is off. It SHALL NOT fire on unselected days.

#### Scenario: Selected day
- **WHEN** the trigger is set to 07:00 on Monday and the local time reaches Monday 07:00
- **THEN** the macro runs once between 07:00 and 07:01

#### Scenario: Unselected day
- **WHEN** the trigger is set to 07:00 on Monday and the local time reaches Tuesday 07:00
- **THEN** the macro does not run

#### Scenario: Device idle
- **WHEN** the screen has been off and the device unplugged for an hour before the set time
- **THEN** the macro still runs within one minute of the set time

### Requirement: Follows local time changes
The trigger SHALL use the device's current local time. When the time zone or clock changes, the next fire SHALL be recalculated against the new local time.

#### Scenario: Time zone change
- **WHEN** the trigger is set to 09:00 and the device time zone changes before 09:00
- **THEN** the macro runs at 09:00 in the new time zone

#### Scenario: Clock set forward past the time
- **WHEN** the trigger is set to 09:00 and the user sets the clock from 08:50 to 09:10
- **THEN** the macro does not run for that day and next runs at the following selected day's 09:00

### Requirement: Daylight saving transitions
When the set time does not exist on a day because clocks jump forward, the trigger SHALL fire once that day, at the set time shifted forward by the length of the gap. When the set time occurs twice because clocks fall back, the trigger SHALL fire once, at the first occurrence.

#### Scenario: Time skipped by DST
- **WHEN** the trigger is set to 02:30 on a selected day where local time jumps from 02:00 to 03:00
- **THEN** the macro runs once at 03:30 local time that day

#### Scenario: Time repeated by DST
- **WHEN** the trigger is set to 01:30 on a selected day where 01:30 occurs twice
- **THEN** the macro runs once

### Requirement: Missed times are not delivered late
If the device is off or the trigger is not armed at the set time, the trigger SHALL NOT fire for that time later. It SHALL fire at the next selected time after it is armed again.

#### Scenario: Device off at set time
- **WHEN** the trigger is set to 07:00 daily and the device is off from 06:50 to 07:20
- **THEN** the macro does not run at 07:20 and runs at 07:00 the next day

### Requirement: Event details
A firing SHALL pass the event the scheduled local time (HH:mm) and the weekday name as details.

#### Scenario: Details available to actions
- **WHEN** the trigger fires for Monday 07:00
- **THEN** actions in that run can read the time `07:00` and the weekday `Monday`

### Requirement: Exact alarm access
If the system blocks exact alarms for the app, the trigger SHALL declare the "Alarms & reminders" special access as missing, and the app SHALL show an error naming it on the macro instead of firing at an inexact time.

#### Scenario: Access denied
- **WHEN** exact alarms are blocked for the app and a macro with a Day/Time trigger is enabled
- **THEN** the macro shows an error naming "Alarms & reminders" and the run log does not record late runs

### Requirement: Platform requirements
The Day/Time trigger SHALL need no install-time permission, no Accessibility service and no ADB or Shizuku grant. Its only special access is "Alarms & reminders". At targetSdk 28 the system allows exact alarms without a user grant; a higher target would need the app to declare that access.

#### Scenario: Fresh install
- **WHEN** the app is installed and a Day/Time macro is enabled
- **THEN** no permission prompt and no Accessibility or ADB step is needed for the trigger to fire

#### Scenario: Exact alarms at the current target
- **WHEN** the app targets API 28 and a Day/Time macro is enabled on a device that has not granted "Alarms & reminders"
- **THEN** the trigger still schedules exact alarms and the system records the allow reason as compatibility
