# Feature Specification: UI Guidelines

**Feature Branch**: `003-ui-guidelines`
**Created**: 2026-10-26
**Status**: Implemented
**Input**: Converted from OpenSpec change `ui-guidelines`.

## Overview

### Why

Every feature change will add screens (macro list, run log, trigger/action/constraint settings, later an editor). Without shared rules each screen picks its own theme, controls and spacing, and the app drifts into something slow to use and hard to read. Setting the rules now, before the first real screen beyond the `001-macro-engine` list, keeps every later screen consistent at no extra cost.

### What Changes

- Light and dark theme that follows the system setting.
- Fewest-steps rule: choices are shown inline where they fit, and longer lists use a combo box (type to filter, pick in one step) instead of a plain drop-down menu.
- One scrollable screen per parent object: all settings of a macro, trigger, action or constraint sit on that object's screen, grouped in sections, instead of being split across sub-screens or dialogs.
- Friendly tone and density modelled on MacroDroid: each trigger, action and constraint category has its own icon and color, labels use plain everyday words, and lists use roomy, card-style rows.
- Accessibility: every tappable control has a touch target of at least 48 x 48 dp, and every icon-only control or meaningful image has a content description.
- A written guide, `docs/ui-guide.md`, that later changes follow, and shared Compose components that put the rules into practice.
- The `001-macro-engine` list screen is moved onto the theme and components.

Depends on `001-macro-engine` (project scaffold and list screen).

### Capabilities

#### New Capabilities
- `app-ui`: app-wide look and interaction rules that every screen must meet: theme, choice controls, per-object screen layout, category identity, and accessibility.

#### Modified Capabilities
- None.

### Impact

- New theme and shared component package in the app module; no new dependencies beyond Material 3 Compose, which the scaffold already uses.
- New `docs/ui-guide.md`, referenced from `AGENTS.md`.
- Every later change that adds UI is bound by `app-ui` and should list its scenarios in its own verification.

## User Scenarios & Testing

### app-ui: Light and dark theme

**Acceptance Scenarios**:
1. **Scenario: System switches to dark** — **When** the app is open and the user turns on system dark mode **Then** the app redraws in the dark theme without restarting and without losing what is on screen
2. **Scenario: Readable in both themes** — **When** any screen is shown in light or dark theme **Then** body text meets a contrast ratio of at least 4.5:1 against its background

### app-ui: Inline choices for short option sets

**Acceptance Scenarios**:
1. **Scenario: Wi-Fi mode** — **When** the user edits a Wi-Fi action with modes "turn on", "turn off" and "toggle" **Then** all three modes are visible and one tap selects a mode
2. **Scenario: Weekdays** — **When** the user edits a Day/Time trigger **Then** all seven weekdays are visible as toggles and each tap selects or clears one day

### app-ui: Combo box for long option sets

**Acceptance Scenarios**:
1. **Scenario: Filter by typing** — **When** the user types "bat" into the field for choosing a trigger type **Then** the list shows only types whose names contain "bat", such as Battery Level, and one tap picks a result

### app-ui: One screen per parent object

**Acceptance Scenarios**:
1. **Scenario: Day/Time trigger settings** — **When** the user opens a Day/Time trigger **Then** the time and the weekdays are on the same scrollable screen
2. **Scenario: Macro overview** — **When** the user opens a macro **Then** its name, enabled switch, triggers, constraints and actions are on one scrollable screen

### app-ui: Category identity

**Acceptance Scenarios**:
1. **Scenario: Same category, same look** — **When** a Day/Time trigger appears in the macro list and in the macro screen **Then** it shows the same icon and color in both places

### app-ui: Friendly wording

**Acceptance Scenarios**:
1. **Scenario: Error tells the next step** — **When** a macro cannot run because exact alarms are blocked **Then** the message names the missing access and offers a button to open the setting

### app-ui: Minimum touch target

**Acceptance Scenarios**:
1. **Scenario: Small icon button** — **When** a screen shows an icon button whose icon is 24 dp **Then** its tappable area is at least 48 x 48 dp

### app-ui: Content descriptions

**Acceptance Scenarios**:
1. **Scenario: TalkBack on icon button** — **When** TalkBack focuses the delete icon on a macro row **Then** it announces a description naming the action and the macro, such as "Delete macro Night mode"
2. **Scenario: Decorative image** — **When** TalkBack moves through a screen with a decorative illustration **Then** the illustration is skipped

## Requirements

### Functional Requirements

- **FR-001** (app-ui, ADDED): **Light and dark theme**. The app SHALL show a light theme when the system is in light mode and a dark theme when the system is in dark mode, and SHALL switch without a restart when the system setting changes. All text and icons SHALL stay readable in both themes.
- **FR-002** (app-ui, ADDED): **Inline choices for short option sets**. A single-choice setting with four or fewer options, and a multi-choice setting with seven or fewer options, SHALL show all options on screen at once, so each pick is a single tap and no menu opens.
- **FR-003** (app-ui, ADDED): **Combo box for long option sets**. A setting with more than four options SHALL use a combo box: the user can type to filter the options and pick one, and the current value stays visible in the field. A plain drop-down menu that only opens a list SHALL NOT be used.
- **FR-004** (app-ui, ADDED): **One screen per parent object**. All settings of one macro, trigger, action or constraint SHALL be on that object's screen, grouped in labelled sections on a single vertical scroll. Editing a setting SHALL NOT require opening another screen or dialog, except for a system picker such as the time picker.
- **FR-005** (app-ui, ADDED): **Category identity**. Each trigger, action and constraint category SHALL have its own icon and color, shown wherever an item of that category appears in a list.
- **FR-006** (app-ui, ADDED): **Friendly wording**. Labels, messages and errors SHALL use plain everyday words in sentence case, and errors SHALL say what to do next.
- **FR-007** (app-ui, ADDED): **Minimum touch target**. Every tappable control SHALL have a touch target of at least 48 x 48 dp, even when the visible control is smaller.
- **FR-008** (app-ui, ADDED): **Content descriptions**. Every icon-only control and every image that carries meaning SHALL have a content description that a screen reader announces. Decorative images SHALL be hidden from the screen reader.

### Capabilities affected
- `app-ui`

## Success Criteria

N/A
