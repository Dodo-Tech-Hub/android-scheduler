# Spec Delta

## RENAMED Requirements

- FROM: `### Requirement: Two home tabs`
- TO: `### Requirement: Three home tabs`

## MODIFIED Requirements

### Requirement: Three home tabs
The home of the app SHALL have three tabs in a bottom bar, "Macros", "Logs" and "Permissions", each with an icon and a text label, and the app SHALL open on "Macros". The bar SHALL show only on the three home screens, not on the macro or item screens.

#### Scenario: Open the app
- **WHEN** the app is opened
- **THEN** the Macros tab is selected and all three tab labels are visible

#### Scenario: Switch tab
- **WHEN** the user taps "Logs"
- **THEN** the log screen shows and the Logs tab is marked selected

#### Scenario: Open Permissions
- **WHEN** the user taps "Permissions"
- **THEN** the permission list shows and the Permissions tab is marked selected

#### Scenario: Editing hides the bar
- **WHEN** the user opens a macro
- **THEN** the macro screen shows without the bottom bar

#### Scenario: Rotation keeps the tab
- **WHEN** the Permissions tab is selected and the device is rotated
- **THEN** the Permissions tab is still selected

### Requirement: Floating add button
The Macros tab SHALL show a round button with a "+" symbol floating near the bottom right, above the tab bar, with the spoken label "New macro". It SHALL NOT cover the last macro row when the list is scrolled to the end, and it SHALL NOT show on the Logs or Permissions tabs.

#### Scenario: Add a macro
- **WHEN** the user taps the "+" button
- **THEN** an empty macro screen opens

#### Scenario: Last row reachable
- **WHEN** the list is scrolled to its end
- **THEN** the last macro row, including its switch and delete button, is fully visible and tappable above the button

#### Scenario: Not on Logs
- **WHEN** the Logs tab is selected
- **THEN** no "+" button is shown

#### Scenario: Not on Permissions
- **WHEN** the Permissions tab is selected
- **THEN** no "+" button is shown
