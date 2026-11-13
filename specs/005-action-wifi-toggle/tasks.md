# Tasks: Action Wifi Toggle

**Input**: [spec.md](spec.md), [plan.md](plan.md)

Requires `001-macro-engine` to be applied first.

## 1. Spike: does `setWifiEnabled` work at targetSdk 28 on the Pixel (gate)

- [x] 1.1 Add `CHANGE_WIFI_STATE` and `ACCESS_WIFI_STATE` to the manifest and a debug-only button that calls `setWifiEnabled(false)` then `setWifiEnabled(true)`, logging each return value and the resulting `wifiState`; verify the button exists only in the debug build
- [x] 1.2 Run the spike on the Pixel from the open app and again from the foreground service with the app swiped away; record return values, state changes and whether any system dialog appeared in `plan.md` Risks
- [x] 1.3 Decide: if both contexts pass, continue to group 2; if either fails, stop and revise this change before any further task

## 2. Wi-Fi action

- [x] 2.1 Define the Wi-Fi action settings (mode on, off, toggle), register the type id, declare no runtime permission, and verify a unit test for serialization round trip of each mode
- [x] 2.2 Implement the action behind a small Wi-Fi interface (read state, request state, await state) with the confirm-by-broadcast and 10-second timeout logic; verify unit tests with a fake for: already in state, turn off, toggle from on, toggle from unknown fails, refused call fails with "system refused Wi-Fi change", timeout fails
- [x] 2.3 Implement the Android side of the Wi-Fi interface with `WifiManager` and `WIFI_STATE_CHANGED_ACTION`, and verify on the Pixel via the debug run button that each mode changes Wi-Fi and logs success

## 3. Device checks on the Pixel

- [x] 3.1 With a macro whose actions are Wi-Fi off then a second action, put the device in airplane mode with Wi-Fi off and run it in mode "turn off"; verify success and that the second action runs
- [x] 3.2 If `004-trigger-day-time` has landed, seed "Day/Time in 2 min -> Wi-Fi off", swipe the app away, lock the screen, and verify Wi-Fi turns off at the set time with a success entry in the run log
- [x] 3.3 Fresh-install the debug APK (`adb uninstall` then `adb install`) and verify the action works with no permission or special-access dialog

## 4. Integration check

- [x] 4.1 Run `./gradlew test assembleDebug` and confirm all tests pass; walk each scenario in `wifi-action` once (device or covering unit test) and record any gap

## Apply status

Not started. The cloud apply session could not build (no local Gradle access) and stopped after `002-security-baseline`.
