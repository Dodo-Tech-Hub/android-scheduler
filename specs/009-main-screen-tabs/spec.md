# Feature Specification: Main Screen Tabs

**Feature Branch**: `009-main-screen-tabs`
**Created**: 2026-11-06
**Status**: Implemented
**Input**: Converted from OpenSpec change `main-screen-tabs`.

## Overview

### Why

The home screen is one long list: macros, then a pile of debug buttons (seed macros, Wi-Fi spikes), then the run log. It is hard to scan, shows test tools to every user, and "New macro" is a plain button at the top that scrolls away.

### What Changes

- Split the home screen into two tabs with a bottom bar: **Macros** (the user's macros) and **Logs** (the run log).
- Replace the "New macro" button with a round floating "+" button near the bottom right of the Macros tab.
- Remove the debug macros and tools from the app: the debug buttons on the home screen, and the debug trigger and action types behind them.
- Move the log out of the macro list into its own screen, newest first, with plain-language outcomes and an empty state.
- Keep the battery-optimization and "Alarms & reminders" notices on the Macros tab, where they apply.

Assumptions: the tab bar shows only on the two home screens (the editor screens stay full screen); Back on the Logs tab leaves the app like on the Macros tab; the log is read-only (no clear button).

Out of scope: clearing or filtering the log, searching macros, new onboarding.

### Capabilities

#### New Capabilities
- `app-navigation`: the two home tabs, what each shows, the floating add button, and the rule that no test or debug tools are in the app.

#### Modified Capabilities
- `macro-editor`: "Create and open a macro" now names the floating "+" button instead of a "New macro" button.

### Impact

- `MainActivity.kt` (home screen split, debug buttons removed), `ui/Screens.kt` (`ObjectScreen` gains a bottom bar and a floating button slot), a new log screen composable, and `App.kt`.
- `DebugTypes.kt` is deleted, with its registration in `App.kt`.
- Macros saved earlier with a debug type (only on dev devices) load as "unknown type" and can be removed in the editor.
- Docs: `docs/ui-guide.md` gets the layout and FAB rules.
- No permissions, manifest or stored-format change.

### Purpose (app-navigation)

Defines how the home of the app is laid out: which tabs there are, what each tab shows, how a user adds a macro from it, and that no test or debug tools ship in the app.

## User Scenarios & Testing

### app-navigation: Two home tabs

**Acceptance Scenarios**:
1. **Scenario: Open the app** — **When** the app is opened **Then** the Macros tab is selected and both tab labels are visible
2. **Scenario: Switch tab** — **When** the user taps "Logs" **Then** the log screen shows and the Logs tab is marked selected
3. **Scenario: Editing hides the bar** — **When** the user opens a macro **Then** the macro screen shows without the bottom bar
4. **Scenario: Rotation keeps the tab** — **When** the Logs tab is selected and the device is rotated **Then** the Logs tab is still selected

### app-navigation: Macros tab content

**Acceptance Scenarios**:
1. **Scenario: No macros** — **When** the user has no macros **Then** the tab shows "No macros yet. Tap + to add one." and no debug controls
2. **Scenario: Notices stay here** — **When** macros are enabled and battery optimization is on **Then** the battery notice shows on the Macros tab and not on the Logs tab

### app-navigation: Floating add button

**Acceptance Scenarios**:
1. **Scenario: Add a macro** — **When** the user taps the "+" button **Then** an empty macro screen opens
2. **Scenario: Last row reachable** — **When** the list is scrolled to its end **Then** the last macro row, including its switch and delete button, is fully visible and tappable above the button
3. **Scenario: Not on Logs** — **When** the Logs tab is selected **Then** no "+" button is shown

### app-navigation: Logs tab content

**Acceptance Scenarios**:
1. **Scenario: Entries in order** — **When** a macro ran at 07:00 and again at 08:00 **Then** the 08:00 entry is listed above the 07:00 entry
2. **Scenario: Plain outcomes** — **When** the log holds a successful run, a run skipped by a constraint and a run with a failed action **Then** the entries read "Ran", "Skipped: a condition was not met" and "Action failed" followed by the recorded reason
3. **Scenario: Live update** — **When** the Logs tab is open and a macro runs **Then** the new entry appears without leaving the tab
4. **Scenario: Empty log** — **When** nothing has run yet **Then** the tab shows "Nothing has run yet."

### app-navigation: No debug tools in the app

**Acceptance Scenarios**:
1. **Scenario: Debug build** — **When** the debug build is opened **Then** no seed, spike or debug-timer control is shown and the add-action picker lists only real action types

### macro-editor: Create and open a macro

**Acceptance Scenarios**:
1. **Scenario: New macro** — **When** the user taps the floating "+" button labelled "New macro" **Then** an empty macro screen opens with a name field, and nothing is stored until the user saves
2. **Scenario: Open existing macro** — **When** the user taps the row of a macro named "Night mode" **Then** the macro screen opens showing that macro's name, triggers, constraints and actions
3. **Scenario: Switch does not open** — **When** the user taps the enabled switch on a row **Then** the macro turns on or off and the macro screen does not open

## Requirements

### Functional Requirements

- **FR-001** (app-navigation, ADDED): **Two home tabs**. The home of the app SHALL have two tabs in a bottom bar, "Macros" and "Logs", each with an icon and a text label, and the app SHALL open on "Macros". The bar SHALL show only on the two home screens, not on the macro or item screens.
- **FR-002** (app-navigation, ADDED): **Macros tab content**. The Macros tab SHALL list the user's macros and nothing else test-related. It SHALL show the battery-optimization notice when macros are enabled and optimization is on, and the "Alarms & reminders" notice on a macro that cannot fire for that reason. With no macros it SHALL say so and point to the add button.
- **FR-003** (app-navigation, ADDED): **Floating add button**. The Macros tab SHALL show a round button with a "+" symbol floating near the bottom right, above the tab bar, with the spoken label "New macro". It SHALL NOT cover the last macro row when the list is scrolled to the end, and it SHALL NOT show on the Logs tab.
- **FR-004** (app-navigation, ADDED): **Logs tab content**. The Logs tab SHALL list run log entries newest first, each with the time, the macro name, a plain-language outcome and the reason when there is one. New entries SHALL appear while the tab is open. With no entries it SHALL say that nothing has run yet.
- **FR-005** (app-navigation, ADDED): **No debug tools in the app**. The app SHALL NOT include seed macros, debug trigger or action types, or test buttons on any screen, in any build type.
- **FR-006** (macro-editor, MODIFIED): **Create and open a macro**. The macro list SHALL offer a way to create a new macro through the floating "+" button, and tapping a macro row SHALL open that macro on its own screen. The enabled switch and delete button on the row SHALL keep working without opening the macro.

### Capabilities affected
- `app-navigation`
- `macro-editor`

## Success Criteria

N/A
