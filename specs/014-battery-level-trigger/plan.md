# Implementation Plan: Battery Level Trigger

**Branch**: `014-battery-level-trigger` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `Trigger` has `arm(onEvent)` and `disarm()`; `DayTimeTrigger` shows the pattern: an Android seam (`AlarmScheduler`) behind an interface, a `fromConfig` factory, a `TYPE` id, registration in `App.kt` and an `ItemEditor`.
- `ACTION_BATTERY_CHANGED` is sticky and cannot be declared in the manifest; it must be registered at runtime. `EngineService` already keeps the process alive while any macro is enabled, which is when triggers are armed.
- Choice components: `ChoiceRow` (up to 4 options) and `ComboBox` for longer sets. Five comparisons exceed `ChoiceRow`'s limit, so the comparison uses `ComboBox`; the charging filter has three options and uses `ChoiceRow`.

## Goals / Non-Goals

**Goals:**
- Fire once per crossing, testable without Android.
- No permission, no new manifest entry.

**Non-Goals:**
- A shared comparison type for a future constraint beyond one small enum; no generic expression engine.

## Decisions

**1. Pure edge logic in the trigger, Android behind `BatterySource`.** `BatterySource.start(onChange: (level: Int, charging: Boolean) -> Unit)` / `stop()`, implemented by `AndroidBattery` with a runtime-registered `ACTION_BATTERY_CHANGED` receiver (level = `level * 100 / scale`; charging = status is charging or full, or plugged). `BatteryLevelTrigger` keeps `lastMet: Boolean?`: first reading (the sticky one at registration) sets it without firing; later readings fire only on false-to-true. Why: unit tests drive a fake source with level sequences. Alternative: rely on the system's `ACTION_BATTERY_LOW` / `OKAY`. Rejected: fixed 15% threshold.

**2. `Comparison` enum** (`LESS`, `LESS_OR_EQUAL`, `EQUAL`, `GREATER_OR_EQUAL`, `GREATER`) with `test(level, threshold)`. Lives in the `trigger` package. A later Battery level constraint can reuse it; it is not generalized now.

**3. Config** `{ "op": "LESS", "percent": 20, "charging": "ANY" }`. Unknown or missing values in a saved config load as the defaults (LESS, 20, ANY) so an older or hand-edited file does not crash, matching how `wifiEditor` reads its config.

**4. Editor.** Comparison via `ComboBox` with friendly labels; percent via a numeric text field with `validate` returning "Enter a number from 0 to 100"; charging via `ChoiceRow` ("Any", "Charging", "Not charging"). Summary "Battery is below 20%, not charging".

**5. Category.** `categoryOf("battery_level") = DevicePower`.

**6. Event details** `level` and `charging`. Later actions read them (see `015-notification-action` for text substitution).

## Security

- Entry points: a runtime-registered, non-exported receiver for a system broadcast. No manifest receiver, no exported component, no intent filter added.
- Permissions and special access: none.
- Data stored or logged: the trigger config only (operator, percent, filter). Battery level is not written to the run log.

## Risks / Trade-offs

- [Receiver callbacks on the main thread fire for every 1% change] → the work per call is one comparison; fire hands off to the engine scope.
- [A rapidly flapping level around the threshold (for example "equal to 50%") fires repeatedly] → inherent in edge semantics; documented in the editor hint, no debounce added.
- [Armed trigger misses a crossing while the process is dead] → same limit as every trigger; the foreground service and boot receiver re-arm.
- [Charging state at "full" while plugged] → treated as charging.
