# Proposal

## Why

The app can run, store and list macros, but a user cannot create or change one: today macros come only from debug seed buttons. Without an editor the app has no use for a normal user, and every later trigger, action or constraint type has nowhere to put its settings screen.

## What Changes

- Add a macro screen: create a macro, edit its name, triggers, constraints and actions, save it, and delete it. Opened from the macro list (tap a row, or a "New macro" button).
- Add one settings screen per trigger and per action, opened from the macro screen.
- Add a per-type editor extension point, so a feature change adds its type's settings form next to its type registration. Ship forms for the two existing types: Day/Time trigger and Wi-Fi action.
- Add in-app navigation between the list, the macro screen and the item screens (no new dependency; the back button steps back one screen).
- Saving an enabled macro re-arms its triggers with the new settings.
- No constraint types exist yet. The macro screen shows a Constraints section that says so, and gains an "Add" control when the first constraint type registers.
- Actions run in list order, so each action row has move up and move down buttons.

Out of scope: drag-to-reorder, copy/duplicate macros, import/export, undo, variables, new trigger/action/constraint types.

## Capabilities

### New Capabilities
- `macro-editor`: creating, editing, saving and deleting macros and their triggers, constraints and actions from the UI, and the extension point that gives each type its settings form.

### Modified Capabilities

None. `app-ui`, `macro-model` and `macro-persistence` already state the rules the editor follows; it adds no requirement to them.

## Impact

- New code in `app/src/main/java/.../ui/` (macro and item screens, draft state, type editors) and a small navigation state in `MainActivity.kt`. `MacroRow` gains an open-macro tap.
- `App.kt` registers the Day/Time and Wi-Fi editors beside their types.
- `docs/ui-guide.md` and `AGENTS.md` gain a line on adding an editor for a new type.
- Permissions: none added. No Accessibility, ADB or Shizuku need. Works at targetSdk 28. The settings an editor shows (for example "Needs Alarms & reminders access") reuse the existing `alarmsBlocked` flag; no new access is requested.
- No change to the stored format (`FORMAT_VERSION` stays 1).
