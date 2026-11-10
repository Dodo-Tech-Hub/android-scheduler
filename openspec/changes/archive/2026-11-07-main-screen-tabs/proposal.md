# Proposal

## Why

The home screen is one long list: macros, then a pile of debug buttons (seed macros, Wi-Fi spikes), then the run log. It is hard to scan, shows test tools to every user, and "New macro" is a plain button at the top that scrolls away.

## What Changes

- Split the home screen into two tabs with a bottom bar: **Macros** (the user's macros) and **Logs** (the run log).
- Replace the "New macro" button with a round floating "+" button near the bottom right of the Macros tab.
- Remove the debug macros and tools from the app: the debug buttons on the home screen, and the debug trigger and action types behind them.
- Move the log out of the macro list into its own screen, newest first, with plain-language outcomes and an empty state.
- Keep the battery-optimization and "Alarms & reminders" notices on the Macros tab, where they apply.

Assumptions: the tab bar shows only on the two home screens (the editor screens stay full screen); Back on the Logs tab leaves the app like on the Macros tab; the log is read-only (no clear button).

Out of scope: clearing or filtering the log, searching macros, new onboarding.

## Capabilities

### New Capabilities
- `app-navigation`: the two home tabs, what each shows, the floating add button, and the rule that no test or debug tools are in the app.

### Modified Capabilities
- `macro-editor`: "Create and open a macro" now names the floating "+" button instead of a "New macro" button.

## Impact

- `MainActivity.kt` (home screen split, debug buttons removed), `ui/Screens.kt` (`ObjectScreen` gains a bottom bar and a floating button slot), a new log screen composable, and `App.kt`.
- `DebugTypes.kt` is deleted, with its registration in `App.kt`.
- Macros saved earlier with a debug type (only on dev devices) load as "unknown type" and can be removed in the editor.
- Docs: `docs/ui-guide.md` gets the layout and FAB rules.
- No permissions, manifest or stored-format change.
