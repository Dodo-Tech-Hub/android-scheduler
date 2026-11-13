# Tasks: Battery Level Trigger

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Trigger logic

- [x] 1.1 Add `Comparison` and `BatterySource`, and `BatteryLevelTrigger` with config, edge firing, arm-without-fire and event details. Verify `BatteryLevelTriggerTest` with a fake source: crossing once, staying below, re-arm, equal to, charging flip, enable-while-low does not fire, disarm stops, config round trip and defaults for bad config.
- [x] 1.2 Add `AndroidBattery` (runtime `ACTION_BATTERY_CHANGED` receiver, percent and charging calculation, unregister on stop). Verify the percent and charging calculation with a unit test over sample intents/extras (scale 100, scale other than 100, full while plugged).

## 2. Editor and registration

- [x] 2.1 Add `batteryLevelEditor()` (comparison `ComboBox`, percent field with validation, charging `ChoiceRow`, summary). Verify `BatteryLevelEditorTest`: summary text, validation message for empty, -1 and 101, round trip of config.
- [x] 2.2 Register the trigger and editor in `App.kt` and add `"battery_level" -> Category.DevicePower` to `categoryOf`. Verify `CategoryTest`, `EditorRegistryTest` and `./gradlew testDebugUnitTest assembleDebug` pass.

## 3. Device checks (Pixel 8 Pro)

- [x] 3.1 Create a macro "Battery below 80%, not charging" with a Wi-Fi toggle action; unplug and let the level drop (or use `adb shell dumpsys battery set level 79` after `unplug`), and confirm one run in Logs. Reset with `adb shell dumpsys battery reset`.
  - Result (Pixel, 2026-11-07): fired once, run log RAN. First run crashed on an unescaped `}` in the placeholder regex (ICU rejects it); fixed.
- [x] 3.2 Confirm it does not fire again at 78, fires again after the level is set back above and below, and does not fire when enabled while already below. Note results in this file.
  - Result (Pixel 8 Pro, 2026-11-07): no re-fire at 68, fires again after 95 then 60. "Enabled while already below" not run on device (unit-tested).

## Workflow follow-up

- Check the change against its spec. Independent of the other three changes.
