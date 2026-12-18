# Feature Specification: Duplicate Macro

**Feature Branch**: `019-duplicate-macro`

**Created**: 2026-12-18

**Status**: Draft

**Input**: User description: "Add a Duplicate button on each macro entry in the macro list, to copy that macro."

## Overview

### Why

To make a macro that differs slightly from an existing one (another time, another day), the user has to rebuild every trigger, action and constraint by hand. A one-tap copy on the macro list saves that work.

### What Changes

- Each macro row offers **Duplicate** next to **Delete**.
- Placement follows the window width class. Medium or Expanded width (600 dp or more, e.g. tablet, foldable open, phone landscape): Duplicate and Delete are inline icon buttons. Compact width (under 600 dp, e.g. phone portrait): Duplicate and Delete move into one "More options" (three-dot) menu. The enable switch stays inline in both cases.
- Duplicate creates the copy at once, with no editor in between. The copy sits directly below the original, is named "<name> (copy)", has the same triggers, actions and constraints, and starts turned off.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Duplicate a macro (Priority: P1)

The user copies an existing macro to use as the starting point for a similar one.

**Why this priority**: This is the feature.

**Independent Test**: On any width, duplicate a macro and check the copy's name, position, content and off state, then restart the app and check again.

**Acceptance Scenarios**:

1. **Given** a macro "Morning Wi-Fi" that is turned on, **When** the user taps Duplicate on its row, **Then** a macro "Morning Wi-Fi (copy)" appears directly below it, turned off, with the same triggers, actions and constraints, and a snackbar says "Duplicated Morning Wi-Fi"
2. **Given** "Morning Wi-Fi (copy)" already exists, **When** the user duplicates "Morning Wi-Fi" again, **Then** the new copy is named "Morning Wi-Fi (copy 2)"; a third gives "(copy 3)", and so on
3. **Given** a copy was just made, **When** the user opens it and changes a setting, **Then** the original macro is unchanged
4. **Given** a copy was made, **When** the app is closed and reopened, **Then** the copy is still there, in the same place, turned off
5. **Given** a copy, **When** the user turns it on, **Then** it runs on its own triggers independently of the original, and its run history starts empty

---

### User Story 2 - Row actions fit the window (Priority: P1)

The row's secondary actions take less room on narrow screens so the macro name stays readable.

**Why this priority**: Adding a third control to the row on a phone in portrait would squeeze the name.

**Independent Test**: Show the macro list at Compact width and at Medium width and check which controls are inline.

**Acceptance Scenarios**:

1. **Given** a Compact width window, **When** the macro list shows, **Then** each row shows the switch and one "More options" button, and no inline Duplicate or Delete button
2. **Given** a Compact width window, **When** the user taps "More options" on a row, **Then** a menu offers "Duplicate" and "Delete" for that macro, and choosing one does the same as the inline button would
3. **Given** a Medium or Expanded width window, **When** the macro list shows, **Then** each row shows the switch, a Duplicate icon button and a Delete icon button, and no "More options" button
4. **Given** the device rotates or the window resizes across 600 dp, **When** the list redraws, **Then** the row switches layout to match the new width class
5. **Given** TalkBack is on, **When** focus reaches the row controls, **Then** they are announced "Duplicate macro <name>", "Delete macro <name>" and (Compact only) "More options for macro <name>"

---

### Edge Cases

- **Macro with a load error** (uses an unknown item type, cannot be turned on): Duplicate is offered. The copy keeps the same items and error, so it also stays off until the unknown items are removed. This lets the user fix a copy and keep the original.
- **Copy suffix already in the name**: duplicating "Alarm (copy)" gives "Alarm (copy) (copy)"; numbering only checks for an exact name clash.
- **Saving fails**: no copy appears, the list is unchanged, and the user sees an error message instead of the "Duplicated" snackbar.
- **Delete from the menu** keeps today's delete behavior (same confirmation or none, as today).
- **Fast repeated taps**: each tap makes one copy with the next free name; none share a name.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Each macro row MUST offer a Duplicate action for that macro, including macros with a load error.
- **FR-002**: At window width class Medium or Expanded (600 dp or more), the row MUST show Duplicate and Delete as inline icon buttons. At Compact width (under 600 dp) the row MUST instead show one "More options" button whose menu lists "Duplicate" then "Delete". The decision MUST depend only on the width class, not on measured free space. The enable switch MUST stay inline at every width.
- **FR-003**: Accessible labels MUST include the macro name: "Duplicate macro <name>", "Delete macro <name>", "More options for macro <name>". Each control MUST keep the existing 48 dp minimum touch target.
- **FR-004**: Duplicate MUST create and save the copy immediately, without opening the editor.
- **FR-005**: The copy MUST have a new unique id, the same triggers, actions and constraints with the same settings, and MUST start turned off whatever the original's state. A copy of a macro with a load error keeps that error.
- **FR-006**: The copy MUST be named "<original name> (copy)". If a macro with that exact name exists, it MUST use "(copy 2)", then "(copy 3)", the lowest free number.
- **FR-007**: The copy MUST be placed directly below the original in the list, and that order MUST survive an app restart.
- **FR-008**: Run log entries of the original MUST NOT be copied; the copy's history starts empty.
- **FR-009**: After a successful duplicate the app MUST show a snackbar "Duplicated <original name>". If saving fails, no copy is added and an error message is shown.
- **FR-010**: The copy is independent: editing, enabling or deleting either macro MUST NOT change the other.

### Key Entities

- **Macro**: id (text, unique, newly generated for the copy), name (free text, not required unique today; this feature only avoids clashes for the generated copy name), enabled flag, triggers, constraints, actions, optional load error. Stored as an ordered list.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user makes a working variant of an existing macro with one tap (wide window) or two taps (Compact window) before editing.
- **SC-002**: In 100% of duplicates the copy starts turned off, so no macro fires twice right after duplicating.
- **SC-003**: At Compact width, a row with a 30-character name shows the full first line of the name no shorter than it does today (adding Duplicate takes no extra inline space).
- **SC-004**: Every new control is reachable and correctly announced with TalkBack.

## Assumptions

- Width class uses the standard Material breakpoints (Compact < 600 dp, Medium 600-839 dp, Expanded >= 840 dp); Medium and Expanded behave the same here.
- Macro names are not unique today; the app only needs to pick a free copy name, not enforce uniqueness elsewhere.
- The snackbar has no Undo; the user can delete the copy. Add Undo later if users ask.
- Platform needs (constitution II): no new permission, no Accessibility, no ADB/Shizuku, no old-targetSdk dependency. No onboarding change (constitution III).
- Out of scope: duplicating from inside the macro editor, multi-select duplicate, copying a single trigger/action/constraint, renaming in a dialog at copy time.
