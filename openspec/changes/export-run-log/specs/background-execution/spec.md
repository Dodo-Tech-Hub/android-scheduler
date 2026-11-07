## MODIFIED Requirements

### Requirement: Run log
The app SHALL keep a capped log of recent runs and failures, each with a time, macro name, outcome (ran, skipped by constraint, action failed) and a reason for any failure. An action failure entry SHALL give a plain-language description of the failure followed by the class name of the exception that caused it, and SHALL NOT include the exception's message. A ran entry SHALL also name the trigger that started it by its type name. The user SHALL be able to view it in the app. When the cap is reached the oldest entries SHALL be dropped.

#### Scenario: Log a run
- **WHEN** a macro runs and one action fails
- **THEN** the log has an entry with the macro name, the failed action, and the reason

#### Scenario: Unexpected exception in an action
- **WHEN** an action throws a `SecurityException` whose message contains a phone number
- **THEN** the entry reads the action, a plain description such as "Permission refused by the system", and `SecurityException`, and does not contain the phone number

#### Scenario: Action explains its own failure
- **WHEN** an action fails with its own fixed reason
- **THEN** the entry shows that reason as the description

#### Scenario: Log shows the trigger of a run
- **WHEN** a macro runs because its battery trigger fired
- **THEN** the ran entry shows the macro name and that it was triggered by the battery trigger

#### Scenario: Entry from before this change
- **WHEN** the log holds a ran entry with no trigger recorded
- **THEN** the Logs tab shows it as "Ran" without an error

#### Scenario: Cap reached
- **WHEN** the log holds its maximum entries and a new entry is added
- **THEN** the oldest entry is removed

## ADDED Requirements

### Requirement: Run log export
The Logs tab SHALL offer an Export action that writes the whole stored log, oldest first, as JSON lines (one entry per line with time, macro name, outcome and detail) to a file the user picks with the system document picker. The app SHALL write nothing until the user has picked a destination, and SHALL NOT need a storage permission for it.

#### Scenario: Export
- **WHEN** the user taps Export and picks a destination
- **THEN** the file holds one JSON line per stored entry, oldest first

#### Scenario: Picker cancelled
- **WHEN** the user taps Export and leaves the picker without choosing
- **THEN** no file is written and the Logs tab is unchanged

#### Scenario: Empty log
- **WHEN** the log is empty and the user exports it
- **THEN** the file is created empty and the app shows no error

### Requirement: Debug logcat mirror
In a debuggable build the app SHALL also write each new run log entry to logcat. In a release build it SHALL NOT write run log entries to logcat.

#### Scenario: Debug build
- **WHEN** a macro runs in a debuggable build
- **THEN** `adb logcat` shows a line with the macro name and outcome

#### Scenario: Release build
- **WHEN** a macro runs in a release build
- **THEN** logcat holds no run log entry from the app
