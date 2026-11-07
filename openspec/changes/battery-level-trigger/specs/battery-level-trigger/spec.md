# Spec Delta

## Purpose

Starts a macro when the battery level crosses a threshold the user sets, optionally only while charging or not charging.

## ADDED Requirements

### Requirement: Settings
A Battery level trigger SHALL have one comparison, one percentage from 0 to 100, and one charging filter. The comparison SHALL be one of: less than, at most, equal to, at least, greater than. The charging filter SHALL be one of: any, charging, not charging. All settings SHALL be saved and reloaded with the macro.

#### Scenario: Settings survive restart
- **WHEN** a macro with a Battery level trigger "less than 20%, not charging" is saved and the app restarts
- **THEN** the trigger still reads "less than 20%, not charging"

#### Scenario: Percentage out of range
- **WHEN** the user enters a percentage below 0 or above 100 or leaves it empty
- **THEN** the editor shows a message asking for a number from 0 to 100 and the macro cannot be saved

### Requirement: Fires when the condition becomes true
The trigger SHALL fire when its condition changes from not met to met, where the condition is the comparison of the battery percentage with the threshold AND the charging filter. It SHALL NOT fire again while the condition stays met, and SHALL fire again after the condition has become not met and then met again.

#### Scenario: Crossing below
- **WHEN** the trigger is "less than 20%, any" and the level falls from 21% to 20% to 19%
- **THEN** it fires once, at 19%

#### Scenario: Staying below
- **WHEN** the level then falls from 19% to 18% to 17%
- **THEN** it does not fire again

#### Scenario: Re-arms
- **WHEN** the level rises to 20% and later falls to 19% again
- **THEN** it fires again

#### Scenario: Equal to
- **WHEN** the trigger is "equal to 50%, any" and the level moves from 51% to 50%
- **THEN** it fires once

#### Scenario: Charging filter flips the condition
- **WHEN** the trigger is "less than 20%, not charging", the level is 15% and the charger is plugged in and then unplugged
- **THEN** it fires once, when the charger is unplugged

### Requirement: Arming does not fire
When the trigger is armed (macro enabled, app restart, device boot), it SHALL read the current level and charging state and SHALL NOT fire for a condition that is already met at that moment.

#### Scenario: Enabled while already low
- **WHEN** a macro with "less than 20%, any" is enabled at 15%
- **THEN** the macro does not run until the level has risen to 20% or more and fallen below 20% again

### Requirement: Event details
A firing SHALL pass the event the battery percentage as `level` and whether the device is charging as `charging` (`true` or `false`).

#### Scenario: Details available to actions
- **WHEN** the trigger fires at 19% while not charging
- **THEN** actions in that run can read `level` = `19` and `charging` = `false`

### Requirement: Listens only while armed
The trigger SHALL listen for battery changes only while armed and SHALL stop listening when disarmed.

#### Scenario: Disable stops listening
- **WHEN** the only macro using a Battery level trigger is disabled and the level crosses its threshold
- **THEN** nothing fires

### Requirement: Platform requirements
The Battery level trigger SHALL need no permission, no Accessibility service, no ADB or Shizuku grant and no old targetSdk. It relies on the foreground service to stay armed.

#### Scenario: Fresh install
- **WHEN** the app is installed and a Battery level macro is enabled
- **THEN** no permission prompt and no extra setup step is asked for

### Requirement: Editor wording
The editor SHALL show the comparison in everyday words ("is below", "is at most", "is exactly", "is at least", "is above"), and the summary line SHALL read like "Battery is below 20%, not charging". The comparison and charging filter SHALL be chosen with the shared choice components, with every option visible.

#### Scenario: Summary
- **WHEN** a trigger is "at least 80%, charging"
- **THEN** its summary reads "Battery is at least 80%, charging"
