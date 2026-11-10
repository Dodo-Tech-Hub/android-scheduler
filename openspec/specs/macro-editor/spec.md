# macro-editor Specification

## Purpose

Lets a user create, change and delete macros, and set up each trigger, constraint and action of a macro, entirely from the app. Defines the hook that gives every trigger, action and constraint type its own settings form.

## Requirements

### Requirement: Create and open a macro
The macro list SHALL offer a way to create a new macro through the floating "+" button, and tapping a macro row SHALL open that macro on its own screen. The enabled switch and delete button on the row SHALL keep working without opening the macro.

#### Scenario: New macro
- **WHEN** the user taps the floating "+" button labelled "New macro"
- **THEN** an empty macro screen opens with a name field, and nothing is stored until the user saves

#### Scenario: Open existing macro
- **WHEN** the user taps the row of a macro named "Night mode"
- **THEN** the macro screen opens showing that macro's name, triggers, constraints and actions

#### Scenario: Switch does not open
- **WHEN** the user taps the enabled switch on a row
- **THEN** the macro turns on or off and the macro screen does not open

### Requirement: Macro screen content
The macro screen SHALL show, on one scrollable screen, the macro name, its triggers, its constraints and its actions in labelled sections. Each section SHALL list its items with the item's category icon and a one-line summary of its settings.

#### Scenario: Summaries
- **WHEN** a macro has a Day/Time trigger at 22:00 on weekdays and a Wi-Fi action set to turn off
- **THEN** the trigger row reads like "22:00 · Mon, Tue, Wed, Thu, Fri" and the action row reads like "Turn off Wi-Fi"

#### Scenario: No constraint types yet
- **WHEN** no constraint type is available in the app
- **THEN** the Constraints section says that no constraints are available yet and offers no Add control

### Requirement: Add, edit, remove and order items
The user SHALL be able to add a trigger, constraint or action by choosing a type, open an item to change its settings, remove an item, and move an action up or down. A newly added item SHALL start with that type's default settings. Actions SHALL run in the order shown.

#### Scenario: Add by type
- **WHEN** the user taps "Add action" and picks Wi-Fi
- **THEN** a Wi-Fi action with its default mode appears in the Actions section and its settings screen opens

#### Scenario: Move an action
- **WHEN** a macro has actions A then B and the user taps "Move down" on A
- **THEN** the list shows B then A, and after saving the macro runs B first

#### Scenario: Remove an item
- **WHEN** the user taps "Remove" on an action
- **THEN** it leaves the list at once and the change is kept in the draft until the user saves

### Requirement: Type picker follows the choice rules
Choosing a type to add SHALL show all types at once when there are four or fewer, and SHALL use a combo box when there are more. The picker SHALL list only types registered in the app.

#### Scenario: Few types
- **WHEN** two action types are available and the user taps "Add action"
- **THEN** both are shown and one tap picks a type

### Requirement: Settings screen per item
Each trigger, constraint and action SHALL open on its own screen that holds all of its settings, with a back button that returns to the macro screen with the changes kept in the draft. The Day/Time trigger SHALL offer a time and seven weekday toggles. The Wi-Fi action SHALL offer its three modes.

#### Scenario: Day/Time settings
- **WHEN** the user opens a Day/Time trigger
- **THEN** the time and all seven weekdays are on one screen, and tapping a weekday toggles it

#### Scenario: Wi-Fi settings
- **WHEN** the user opens a Wi-Fi action
- **THEN** the modes "Turn on", "Turn off" and "Toggle" are visible and one tap selects a mode

### Requirement: Invalid settings are blocked with a next step
An item screen SHALL refuse a setting combination its type cannot run, and SHALL say what to change. A macro SHALL NOT be saved while any item is invalid or while it has no trigger, and the screen SHALL say what is missing.

#### Scenario: No weekday
- **WHEN** the user clears the last selected weekday on a Day/Time trigger
- **THEN** the screen shows "Pick at least one day" and the macro cannot be saved until a day is picked

#### Scenario: No trigger
- **WHEN** the user taps Save on a new macro with no trigger
- **THEN** nothing is stored and the screen shows "Add at least one trigger"

### Requirement: Save keeps or discards the draft
Edits SHALL be held as a draft and written to storage only when the user taps Save. Leaving the macro screen with the back button SHALL discard the draft. After Save the stored macro SHALL be the edited one, with the same id and the same enabled state it had.

#### Scenario: Save new macro
- **WHEN** the user names a macro, adds a trigger and taps Save
- **THEN** the macro is stored, off, and the list shows it

#### Scenario: Back discards
- **WHEN** the user changes a macro's name and presses back without saving
- **THEN** the stored macro keeps its old name

#### Scenario: Storage refuses
- **WHEN** Save is refused because stored data is from a newer app version
- **THEN** the screen stays open with the draft and says the data is from a newer version

### Requirement: Saving re-arms an enabled macro
Saving a macro that is enabled SHALL make its triggers listen with the new settings and stop the old ones.

#### Scenario: Change the time
- **WHEN** an enabled macro's Day/Time trigger is changed from 22:00 to 23:00 and saved
- **THEN** the trigger fires at 23:00 and no longer at 22:00

### Requirement: Delete a macro from its screen
The macro screen of a stored macro SHALL offer Delete. Deleting SHALL remove the macro from storage and stop its triggers.

#### Scenario: Delete
- **WHEN** the user taps "Delete macro Night mode" on its screen
- **THEN** the macro is gone from the list and its triggers no longer fire

### Requirement: Macros with a load error stay safe
A macro that loaded with an error (such as an unknown type) SHALL open with the error shown and SHALL stay off. The editor SHALL keep its unknown items unchanged unless the user removes them.

#### Scenario: Unknown action type
- **WHEN** the user opens a macro that has an action of a type this app version does not know
- **THEN** the screen shows that the type is unknown, the item has no settings form, and saving keeps the item as it was

### Requirement: Per-type editor hook
A trigger, constraint or action type SHALL be able to supply its label, default settings, a summary line, a settings form and a validity check when it registers, without changing editor code. A type without a form SHALL still be listed and removable.

#### Scenario: New type appears
- **WHEN** a new action type registers with a settings form
- **THEN** it appears in the "Add action" picker and its form opens from the macro screen

### Requirement: Editor follows the UI guide
Every editor screen SHALL meet the `app-ui` requirements: both themes, inline choices, one screen per object, category icons, friendly wording, 48 dp touch targets and spoken labels that name the action and the item.

#### Scenario: Spoken label
- **WHEN** a screen reader focuses the remove button of a Wi-Fi action
- **THEN** it reads "Remove action Wi-Fi"
