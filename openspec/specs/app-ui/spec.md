# app-ui Specification

## Purpose

Defines the look and interaction rules every screen of the app must meet, so the app stays consistent, quick to use with few taps, friendly in tone, and usable with accessibility services.

## Requirements

### Requirement: Light and dark theme
The app SHALL show a light theme when the system is in light mode and a dark theme when the system is in dark mode, and SHALL switch without a restart when the system setting changes. All text and icons SHALL stay readable in both themes.

#### Scenario: System switches to dark
- **WHEN** the app is open and the user turns on system dark mode
- **THEN** the app redraws in the dark theme without restarting and without losing what is on screen

#### Scenario: Readable in both themes
- **WHEN** any screen is shown in light or dark theme
- **THEN** body text meets a contrast ratio of at least 4.5:1 against its background

### Requirement: Inline choices for short option sets
A single-choice setting with four or fewer options, and a multi-choice setting with seven or fewer options, SHALL show all options on screen at once, so each pick is a single tap and no menu opens.

#### Scenario: Wi-Fi mode
- **WHEN** the user edits a Wi-Fi action with modes "turn on", "turn off" and "toggle"
- **THEN** all three modes are visible and one tap selects a mode

#### Scenario: Weekdays
- **WHEN** the user edits a Day/Time trigger
- **THEN** all seven weekdays are visible as toggles and each tap selects or clears one day

### Requirement: Combo box for long option sets
A setting with more than four options SHALL use a combo box: the user can type to filter the options and pick one, and the current value stays visible in the field. A plain drop-down menu that only opens a list SHALL NOT be used.

#### Scenario: Filter by typing
- **WHEN** the user types "bat" into the field for choosing a trigger type
- **THEN** the list shows only types whose names contain "bat", such as Battery Level, and one tap picks a result

### Requirement: One screen per parent object
All settings of one macro, trigger, action or constraint SHALL be on that object's screen, grouped in labelled sections on a single vertical scroll. Editing a setting SHALL NOT require opening another screen or dialog, except for a system picker such as the time picker.

#### Scenario: Day/Time trigger settings
- **WHEN** the user opens a Day/Time trigger
- **THEN** the time and the weekdays are on the same scrollable screen

#### Scenario: Macro overview
- **WHEN** the user opens a macro
- **THEN** its name, enabled switch, triggers, constraints and actions are on one scrollable screen

### Requirement: Category identity
Each trigger, action and constraint category SHALL have its own icon and color, shown wherever an item of that category appears in a list.

#### Scenario: Same category, same look
- **WHEN** a Day/Time trigger appears in the macro list and in the macro screen
- **THEN** it shows the same icon and color in both places

### Requirement: Friendly wording
Labels, messages and errors SHALL use plain everyday words in sentence case, and errors SHALL say what to do next.

#### Scenario: Error tells the next step
- **WHEN** a macro cannot run because exact alarms are blocked
- **THEN** the message names the missing access and offers a button to open the setting

### Requirement: Minimum touch target
Every tappable control SHALL have a touch target of at least 48 x 48 dp, even when the visible control is smaller.

#### Scenario: Small icon button
- **WHEN** a screen shows an icon button whose icon is 24 dp
- **THEN** its tappable area is at least 48 x 48 dp

### Requirement: Content descriptions
Every icon-only control and every image that carries meaning SHALL have a content description that a screen reader announces. Decorative images SHALL be hidden from the screen reader.

#### Scenario: TalkBack on icon button
- **WHEN** TalkBack focuses the delete icon on a macro row
- **THEN** it announces a description naming the action and the macro, such as "Delete macro Night mode"

#### Scenario: Decorative image
- **WHEN** TalkBack moves through a screen with a decorative illustration
- **THEN** the illustration is skipped
