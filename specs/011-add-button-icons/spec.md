# Feature Specification: Add Button Icons

**Feature Branch**: `011-add-button-icons`
**Created**: 2026-11-08
**Status**: Implemented, verification pending
**Input**: Converted from OpenSpec change `add-button-icons`.

## Overview

### Why

On the macro screen the buttons that add a trigger, action or constraint are plain text buttons that wrap in a ragged row. The macro list rows above them already show a colored category icon, so the add buttons look unfinished next to them and are harder to tell apart at a glance.

### What Changes

- Each add button shows the type's category icon (the same icon and color the item row uses once added) to the left of its label.
- The buttons sit in two equal-width columns. A lone last button takes one column, not the full row. A label may wrap to two lines.
- Applies when a kind has 4 or fewer types (the current inline case). With more types the existing dropdown stays.
- Spoken labels do not change ("Add action Wi-Fi"); the icon is decorative.

Assumptions: two columns (chosen over three-column tiles and the old flowing row after a layout comparison at phone width: about 165 dp per button fits icon plus a label, about 105 dp does not); the dropdown shown above 4 types gets no icons in this change; buttons keep the 48 dp minimum height.

Out of scope: icons inside the dropdown options, new icons or colors (the category set is reused), changing which types exist, the item rows.

### Capabilities

#### New Capabilities
None.

#### Modified Capabilities
- `app-ui`: "Category identity" now also covers the add buttons on the macro screen.

### Impact

- `ui/MacroScreens.kt` (`TypePicker`), `docs/ui-guide.md`, new UI tests in `MacroScreenTest`.
- No change to `Category`, `categoryOf`, editors, drafts, storage or the manifest.

## User Scenarios & Testing

### app-ui: Category identity

**Acceptance Scenarios**:
1. **Scenario: Same category, same look** — **When** a Day/Time trigger appears in the macro list and in the macro screen **Then** it shows the same icon and color in both places
2. **Scenario: Add button shows the category icon** — **When** the macro screen offers "Wi-Fi" as an action to add **Then** its button shows the Wi-Fi action's category icon next to the label and is still announced as "Add action Wi-Fi"
3. **Scenario: Two columns** — **When** a kind offers three types to add **Then** the first two buttons share a row with equal widths and the third sits alone below, at the same width as one column
4. **Scenario: Many types** — **When** a kind offers more than 4 types **Then** the types are chosen from the existing dropdown, not from buttons

## Requirements

### Functional Requirements

- **FR-001** (app-ui, MODIFIED): **Category identity**. Each trigger, action and constraint category SHALL have its own icon and color, shown wherever an item of that category appears in a list and on the button that adds an item of that category. When a kind has 4 or fewer types, the add buttons SHALL be laid out in two equal-width columns.

### Capabilities affected
- `app-ui`

## Success Criteria

N/A
