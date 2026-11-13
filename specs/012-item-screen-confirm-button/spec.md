# Feature Specification: Item Screen Confirm Button

**Feature Branch**: `012-item-screen-confirm-button`
**Created**: 2026-11-08
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `item-screen-confirm-button`.

## Overview

### Why

The screen for one trigger, constraint or action has only a back arrow. Edits are kept in the macro's draft as the user types, so going back "confirms" them, but nothing on the screen says so. The macro screen above it has a visible "Save" button; the item screen has nothing, which can leave users unsure whether their change counted.

### What Changes

- The item screen gets a check icon button at the top right of the top bar, spoken "Done".
- Tapping it does what back does today: it returns to the macro screen with the edits kept in the draft. Nothing is written to storage until the macro is saved.
- The back arrow stays.

Assumptions: the check is always enabled, also while the item is invalid (the problem text stays on screen and the macro still cannot be saved, as the existing "Invalid settings are blocked" requirement says); an item type with no editor shows the check too, since it also returns to the macro screen; the label is "Done", not "Save", because it does not save the macro.

Out of scope: a Discard or Cancel action on the item screen, changing how drafts or saving work, changing the macro screen's "Save".

### Capabilities

#### New Capabilities
None.

#### Modified Capabilities
- `macro-editor`: "Settings screen per item" now also requires a Done button on the item screen.

### Impact

- `ui/MacroScreens.kt` (`ItemScreen` passes an `actions` slot to `ObjectScreen`), `docs/ui-guide.md`, one UI test.
- No change to `EditorViewModel`, drafts, storage or the manifest.

## User Scenarios & Testing

### macro-editor: Settings screen per item

**Acceptance Scenarios**:
1. **Scenario: Day/Time settings** — **When** the user opens a Day/Time trigger **Then** the time and all seven weekdays are on one screen, and tapping a weekday toggles it
2. **Scenario: Wi-Fi settings** — **When** the user opens a Wi-Fi action **Then** the modes "Turn on", "Turn off" and "Toggle" are visible and one tap selects a mode
3. **Scenario: Confirm with the check button** — **When** the user changes a setting on an item screen and taps the check button **Then** the macro screen shows with the change kept in the draft and nothing stored until the macro is saved
4. **Scenario: Check button visible and spoken** — **When** an item screen is open **Then** a check icon shows at the top right and TalkBack announces it as "Done"
5. **Scenario: Check while invalid** — **When** an item has a setting combination its type cannot run and the user taps the check button **Then** the macro screen shows, the item is still marked invalid there, and the macro cannot be saved

## Requirements

### Functional Requirements

- **FR-001** (macro-editor, MODIFIED): **Settings screen per item**. Each trigger, constraint and action SHALL open on its own screen that holds all of its settings, with a back button that returns to the macro screen with the changes kept in the draft, and a check button labelled "Done" at the top right that does the same, so the user can see where to confirm. The Day/Time trigger SHALL offer a time and seven weekday toggles. The Wi-Fi action SHALL offer its three modes.

### Capabilities affected
- `macro-editor`

## Success Criteria

N/A
