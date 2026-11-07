# Proposal

## Why

Battery level is one of the first picks in `research/macrodroid-features.md`: it needs no permission and proves a broadcast-driven trigger in the foreground service. Users want "when battery goes below 20%" style macros, with more than one comparison.

## What Changes

- Add a **Battery level** trigger with a comparison operator (less than, at most, equal to, at least, greater than), a percentage (0 to 100), and an optional charging filter (any, charging, not charging).
- The trigger fires when its condition turns from false to true (edge), not on every battery tick.
- The event carries `level` and `charging` details for later actions.
- Add its editor and category line.

Assumptions: arming the trigger (enabling the macro, boot) records the current state and does not fire, so a macro enabled at 15% with "below 20%" waits for the next crossing; "not equal to" is left out; the charging filter is part of the condition, so plugging in or out can fire it.

Out of scope: a Battery level constraint (same operators, later change), battery temperature, Power connected trigger, Battery saver state.

## Capabilities

### New Capabilities
- `battery-level-trigger`: operators, threshold, charging filter, edge firing, event details, platform needs.

### Modified Capabilities
- None.

## Impact

- New `trigger/BatteryLevelTrigger.kt`, `trigger/AndroidBattery.kt`, `trigger/BatteryLevelEditor.kt`; registration in `App.kt`; one line in `categoryOf`.
- No manifest change, no permission, no stored-format change beyond the new type's config.
