# Implementation Plan: Item Screen Confirm Button

**Branch**: `012-item-screen-confirm-button` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `ItemScreen` (`ui/MacroScreens.kt`) builds `ObjectScreen(title, onBack) { ... }`. `ObjectScreen` already takes an `actions: RowScope` slot for the top bar; `MacroScreen` uses it for its text "Save" button, and `LogScreen` uses it for the export icon.
- `MainActivity` passes `vm::back` as `onBack`. Edits go to the draft through `onChange` on every keystroke, so leaving the screen by any route keeps them.
- `AppIconButton` (48 dp, required content description) is the shared icon button.

## Goals / Non-Goals

**Goals:**
- A visible control that tells users where to confirm an item edit.

**Non-Goals:**
- Cancel or discard on the item screen; any change to drafts or saving.

## Decisions

**1. Reuse `onBack` for the check.** `ItemScreen` passes `actions = { AppIconButton(Icons.Filled.Check, "Done", onBack) }`. Why: the draft already holds the edits, so "confirm" and "back" are the same operation; no new callback, no view-model change. Alternative: a separate `onDone`. Rejected: nothing would differ today.

**2. Core `Icons.Filled.Check`.** Already in the core icon set the project uses (the Permissions tab uses it for "Allowed"), so no extended-icons dependency.

**3. Label "Done", icon only.** The macro screen's text "Save" stays; an icon avoids two text buttons that read alike but differ in effect (Done keeps the draft, Save writes storage). The spoken label carries the meaning for TalkBack.

**4. Always enabled.** Disabling it while invalid would trap a user who wants to leave; the existing invalid-item rules already stop the macro from being saved.

## Security

- Entry points: none. No exported component, intent filter or manifest change.
- Permissions and special access: none.
- Data stored or logged: none new. The button only navigates; the draft and storage behave as before.

## Risks / Trade-offs

- [Users may read the check as "save the macro"] → the spoken label is "Done"; the macro screen keeps its "Save" text button and the draft rule is unchanged.
- [Two controls (back arrow and check) do the same thing] → intended; the check is the discoverable one, the arrow is the platform habit.
