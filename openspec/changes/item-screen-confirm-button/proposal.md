# Proposal

## Why

The screen for one trigger, constraint or action has only a back arrow. Edits are kept in the macro's draft as the user types, so going back "confirms" them, but nothing on the screen says so. The macro screen above it has a visible "Save" button; the item screen has nothing, which can leave users unsure whether their change counted.

## What Changes

- The item screen gets a check icon button at the top right of the top bar, spoken "Done".
- Tapping it does what back does today: it returns to the macro screen with the edits kept in the draft. Nothing is written to storage until the macro is saved.
- The back arrow stays.

Assumptions: the check is always enabled, also while the item is invalid (the problem text stays on screen and the macro still cannot be saved, as the existing "Invalid settings are blocked" requirement says); an item type with no editor shows the check too, since it also returns to the macro screen; the label is "Done", not "Save", because it does not save the macro.

Out of scope: a Discard or Cancel action on the item screen, changing how drafts or saving work, changing the macro screen's "Save".

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `macro-editor`: "Settings screen per item" now also requires a Done button on the item screen.

## Impact

- `ui/MacroScreens.kt` (`ItemScreen` passes an `actions` slot to `ObjectScreen`), `docs/ui-guide.md`, one UI test.
- No change to `EditorViewModel`, drafts, storage or the manifest.
