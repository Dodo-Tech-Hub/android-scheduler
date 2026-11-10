# Proposal

## Why

On the macro screen the buttons that add a trigger, action or constraint are plain text buttons that wrap in a ragged row. The macro list rows above them already show a colored category icon, so the add buttons look unfinished next to them and are harder to tell apart at a glance.

## What Changes

- Each add button shows the type's category icon (the same icon and color the item row uses once added) to the left of its label.
- The buttons sit in two equal-width columns. A lone last button takes one column, not the full row. A label may wrap to two lines.
- Applies when a kind has 4 or fewer types (the current inline case). With more types the existing dropdown stays.
- Spoken labels do not change ("Add action Wi-Fi"); the icon is decorative.

Assumptions: two columns (chosen over three-column tiles and the old flowing row after a layout comparison at phone width: about 165 dp per button fits icon plus a label, about 105 dp does not); the dropdown shown above 4 types gets no icons in this change; buttons keep the 48 dp minimum height.

Out of scope: icons inside the dropdown options, new icons or colors (the category set is reused), changing which types exist, the item rows.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `app-ui`: "Category identity" now also covers the add buttons on the macro screen.

## Impact

- `ui/MacroScreens.kt` (`TypePicker`), `docs/ui-guide.md`, new UI tests in `MacroScreenTest`.
- No change to `Category`, `categoryOf`, editors, drafts, storage or the manifest.
