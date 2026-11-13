# Feature Specification: Macro Editor

**Feature Branch**: `006-macro-editor`
**Created**: 2026-10-29
**Status**: Implemented
**Input**: Converted from OpenSpec change `macro-editor`.

## Overview

### Why

The app can run, store and list macros, but a user cannot create or change one: today macros come only from debug seed buttons. Without an editor the app has no use for a normal user, and every later trigger, action or constraint type has nowhere to put its settings screen.

### What Changes

- Add a macro screen: create a macro, edit its name, triggers, constraints and actions, save it, and delete it. Opened from the macro list (tap a row, or a "New macro" button).
- Add one settings screen per trigger and per action, opened from the macro screen.
- Add a per-type editor extension point, so a feature change adds its type's settings form next to its type registration. Ship forms for the two existing types: Day/Time trigger and Wi-Fi action.
- Add in-app navigation between the list, the macro screen and the item screens (no new dependency; the back button steps back one screen).
- Saving an enabled macro re-arms its triggers with the new settings.
- No constraint types exist yet. The macro screen shows a Constraints section that says so, and gains an "Add" control when the first constraint type registers.
- Actions run in list order, so each action row has move up and move down buttons.

Out of scope: drag-to-reorder, copy/duplicate macros, import/export, undo, variables, new trigger/action/constraint types.

### Capabilities

#### New Capabilities
- `macro-editor`: creating, editing, saving and deleting macros and their triggers, constraints and actions from the UI, and the extension point that gives each type its settings form.

#### Modified Capabilities

None. `app-ui`, `macro-model` and `macro-persistence` already state the rules the editor follows; it adds no requirement to them.

### Impact

- New code in `app/src/main/java/.../ui/` (macro and item screens, draft state, type editors) and a small navigation state in `MainActivity.kt`. `MacroRow` gains an open-macro tap.
- `App.kt` registers the Day/Time and Wi-Fi editors beside their types.
- `docs/ui-guide.md` and `AGENTS.md` gain a line on adding an editor for a new type.
- Permissions: none added. No Accessibility, ADB or Shizuku need. Works at targetSdk 28. The settings an editor shows (for example "Needs Alarms & reminders access") reuse the existing `alarmsBlocked` flag; no new access is requested.
- No change to the stored format (`FORMAT_VERSION` stays 1).

## User Scenarios & Testing

### macro-editor: Create and open a macro

**Acceptance Scenarios**:
1. **Scenario: New macro** — **When** the user taps "New macro" **Then** an empty macro screen opens with a name field, and nothing is stored until the user saves
2. **Scenario: Open existing macro** — **When** the user taps the row of a macro named "Night mode" **Then** the macro screen opens showing that macro's name, triggers, constraints and actions
3. **Scenario: Switch does not open** — **When** the user taps the enabled switch on a row **Then** the macro turns on or off and the macro screen does not open

### macro-editor: Macro screen content

**Acceptance Scenarios**:
1. **Scenario: Summaries** — **When** a macro has a Day/Time trigger at 22:00 on weekdays and a Wi-Fi action set to turn off **Then** the trigger row reads like "22:00 · Mon, Tue, Wed, Thu, Fri" and the action row reads like "Turn off Wi-Fi"
2. **Scenario: No constraint types yet** — **When** no constraint type is available in the app **Then** the Constraints section says that no constraints are available yet and offers no Add control

### macro-editor: Add, edit, remove and order items

**Acceptance Scenarios**:
1. **Scenario: Add by type** — **When** the user taps "Add action" and picks Wi-Fi **Then** a Wi-Fi action with its default mode appears in the Actions section and its settings screen opens
2. **Scenario: Move an action** — **When** a macro has actions A then B and the user taps "Move down" on A **Then** the list shows B then A, and after saving the macro runs B first
3. **Scenario: Remove an item** — **When** the user taps "Remove" on an action **Then** it leaves the list at once and the change is kept in the draft until the user saves

### macro-editor: Type picker follows the choice rules

**Acceptance Scenarios**:
1. **Scenario: Few types** — **When** two action types are available and the user taps "Add action" **Then** both are shown and one tap picks a type

### macro-editor: Settings screen per item

**Acceptance Scenarios**:
1. **Scenario: Day/Time settings** — **When** the user opens a Day/Time trigger **Then** the time and all seven weekdays are on one screen, and tapping a weekday toggles it
2. **Scenario: Wi-Fi settings** — **When** the user opens a Wi-Fi action **Then** the modes "Turn on", "Turn off" and "Toggle" are visible and one tap selects a mode

### macro-editor: Invalid settings are blocked with a next step

**Acceptance Scenarios**:
1. **Scenario: No weekday** — **When** the user clears the last selected weekday on a Day/Time trigger **Then** the screen shows "Pick at least one day" and the macro cannot be saved until a day is picked
2. **Scenario: No trigger** — **When** the user taps Save on a new macro with no trigger **Then** nothing is stored and the screen shows "Add at least one trigger"

### macro-editor: Save keeps or discards the draft

**Acceptance Scenarios**:
1. **Scenario: Save new macro** — **When** the user names a macro, adds a trigger and taps Save **Then** the macro is stored, off, and the list shows it
2. **Scenario: Back discards** — **When** the user changes a macro's name and presses back without saving **Then** the stored macro keeps its old name
3. **Scenario: Storage refuses** — **When** Save is refused because stored data is from a newer app version **Then** the screen stays open with the draft and says the data is from a newer version

### macro-editor: Saving re-arms an enabled macro

**Acceptance Scenarios**:
1. **Scenario: Change the time** — **When** an enabled macro's Day/Time trigger is changed from 22:00 to 23:00 and saved **Then** the trigger fires at 23:00 and no longer at 22:00

### macro-editor: Delete a macro from its screen

**Acceptance Scenarios**:
1. **Scenario: Delete** — **When** the user taps "Delete macro Night mode" on its screen **Then** the macro is gone from the list and its triggers no longer fire

### macro-editor: Macros with a load error stay safe

**Acceptance Scenarios**:
1. **Scenario: Unknown action type** — **When** the user opens a macro that has an action of a type this app version does not know **Then** the screen shows that the type is unknown, the item has no settings form, and saving keeps the item as it was

### macro-editor: Per-type editor hook

**Acceptance Scenarios**:
1. **Scenario: New type appears** — **When** a new action type registers with a settings form **Then** it appears in the "Add action" picker and its form opens from the macro screen

### macro-editor: Editor follows the UI guide

**Acceptance Scenarios**:
1. **Scenario: Spoken label** — **When** a screen reader focuses the remove button of a Wi-Fi action **Then** it reads "Remove action Wi-Fi"

## Requirements

### Functional Requirements

- **FR-001** (macro-editor, ADDED): **Create and open a macro**. The macro list SHALL offer a way to create a new macro, and tapping a macro row SHALL open that macro on its own screen. The enabled switch and delete button on the row SHALL keep working without opening the macro.
- **FR-002** (macro-editor, ADDED): **Macro screen content**. The macro screen SHALL show, on one scrollable screen, the macro name, its triggers, its constraints and its actions in labelled sections. Each section SHALL list its items with the item's category icon and a one-line summary of its settings.
- **FR-003** (macro-editor, ADDED): **Add, edit, remove and order items**. The user SHALL be able to add a trigger, constraint or action by choosing a type, open an item to change its settings, remove an item, and move an action up or down. A newly added item SHALL start with that type's default settings. Actions SHALL run in the order shown.
- **FR-004** (macro-editor, ADDED): **Type picker follows the choice rules**. Choosing a type to add SHALL show all types at once when there are four or fewer, and SHALL use a combo box when there are more. The picker SHALL list only types registered in the app.
- **FR-005** (macro-editor, ADDED): **Settings screen per item**. Each trigger, constraint and action SHALL open on its own screen that holds all of its settings, with a back button that returns to the macro screen with the changes kept in the draft. The Day/Time trigger SHALL offer a time and seven weekday toggles. The Wi-Fi action SHALL offer its three modes.
- **FR-006** (macro-editor, ADDED): **Invalid settings are blocked with a next step**. An item screen SHALL refuse a setting combination its type cannot run, and SHALL say what to change. A macro SHALL NOT be saved while any item is invalid or while it has no trigger, and the screen SHALL say what is missing.
- **FR-007** (macro-editor, ADDED): **Save keeps or discards the draft**. Edits SHALL be held as a draft and written to storage only when the user taps Save. Leaving the macro screen with the back button SHALL discard the draft. After Save the stored macro SHALL be the edited one, with the same id and the same enabled state it had.
- **FR-008** (macro-editor, ADDED): **Saving re-arms an enabled macro**. Saving a macro that is enabled SHALL make its triggers listen with the new settings and stop the old ones.
- **FR-009** (macro-editor, ADDED): **Delete a macro from its screen**. The macro screen of a stored macro SHALL offer Delete. Deleting SHALL remove the macro from storage and stop its triggers.
- **FR-010** (macro-editor, ADDED): **Macros with a load error stay safe**. A macro that loaded with an error (such as an unknown type) SHALL open with the error shown and SHALL stay off. The editor SHALL keep its unknown items unchanged unless the user removes them.
- **FR-011** (macro-editor, ADDED): **Per-type editor hook**. A trigger, constraint or action type SHALL be able to supply its label, default settings, a summary line, a settings form and a validity check when it registers, without changing editor code. A type without a form SHALL still be listed and removable.
- **FR-012** (macro-editor, ADDED): **Editor follows the UI guide**. Every editor screen SHALL meet the `app-ui` requirements: both themes, inline choices, one screen per object, category icons, friendly wording, 48 dp touch targets and spoken labels that name the action and the item.

### Capabilities affected
- `macro-editor`

## Success Criteria

N/A
