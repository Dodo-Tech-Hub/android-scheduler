# app-navigation Specification

## Purpose

Defines how the home of the app is laid out: which tabs there are, what each tab shows, how a user adds a macro from it, and that no test or debug tools ship in the app.

## Requirements

### Requirement: Two home tabs
The home of the app SHALL have two tabs in a bottom bar, "Macros" and "Logs", each with an icon and a text label, and the app SHALL open on "Macros". The bar SHALL show only on the two home screens, not on the macro or item screens.

#### Scenario: Open the app
- **WHEN** the app is opened
- **THEN** the Macros tab is selected and both tab labels are visible

#### Scenario: Switch tab
- **WHEN** the user taps "Logs"
- **THEN** the log screen shows and the Logs tab is marked selected

#### Scenario: Editing hides the bar
- **WHEN** the user opens a macro
- **THEN** the macro screen shows without the bottom bar

#### Scenario: Rotation keeps the tab
- **WHEN** the Logs tab is selected and the device is rotated
- **THEN** the Logs tab is still selected

### Requirement: Macros tab content
The Macros tab SHALL list the user's macros and nothing else test-related. It SHALL show the battery-optimization notice when macros are enabled and optimization is on, and the "Alarms & reminders" notice on a macro that cannot fire for that reason. With no macros it SHALL say so and point to the add button.

#### Scenario: No macros
- **WHEN** the user has no macros
- **THEN** the tab shows "No macros yet. Tap + to add one." and no debug controls

#### Scenario: Notices stay here
- **WHEN** macros are enabled and battery optimization is on
- **THEN** the battery notice shows on the Macros tab and not on the Logs tab

### Requirement: Floating add button
The Macros tab SHALL show a round button with a "+" symbol floating near the bottom right, above the tab bar, with the spoken label "New macro". It SHALL NOT cover the last macro row when the list is scrolled to the end, and it SHALL NOT show on the Logs tab.

#### Scenario: Add a macro
- **WHEN** the user taps the "+" button
- **THEN** an empty macro screen opens

#### Scenario: Last row reachable
- **WHEN** the list is scrolled to its end
- **THEN** the last macro row, including its switch and delete button, is fully visible and tappable above the button

#### Scenario: Not on Logs
- **WHEN** the Logs tab is selected
- **THEN** no "+" button is shown

### Requirement: Logs tab content
The Logs tab SHALL list run log entries newest first, each with the time, the macro name, a plain-language outcome and the reason when there is one. New entries SHALL appear while the tab is open. With no entries it SHALL say that nothing has run yet.

#### Scenario: Entries in order
- **WHEN** a macro ran at 07:00 and again at 08:00
- **THEN** the 08:00 entry is listed above the 07:00 entry

#### Scenario: Plain outcomes
- **WHEN** the log holds a successful run, a run skipped by a constraint and a run with a failed action
- **THEN** the entries read "Ran", "Skipped: a condition was not met" and "Action failed" followed by the recorded reason

#### Scenario: Live update
- **WHEN** the Logs tab is open and a macro runs
- **THEN** the new entry appears without leaving the tab

#### Scenario: Empty log
- **WHEN** nothing has run yet
- **THEN** the tab shows "Nothing has run yet."

### Requirement: No debug tools in the app
The app SHALL NOT include seed macros, debug trigger or action types, or test buttons on any screen, in any build type.

#### Scenario: Debug build
- **WHEN** the debug build is opened
- **THEN** no seed, spike or debug-timer control is shown and the add-action picker lists only real action types
