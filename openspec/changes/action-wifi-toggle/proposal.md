# Proposal

## Why

Turning Wi-Fi on or off from a macro is one of the first automations the user needs (for example, Wi-Fi off at night). It is also the test of the project's main bet: that targeting SDK 28 keeps `WifiManager.setWifiEnabled` working on new Android without a helper app, root or Shizuku.

## What Changes

- Add a Wi-Fi action type with three modes: turn on, turn off, toggle.
- The action confirms the result: it succeeds only when Wi-Fi reaches the requested state, and fails with a reason otherwise.
- First task is an on-device spike on the Pixel 8 Pro (SDK 36). If the system refuses the change at targetSdk 28, implementation stops and this change is revised before any further work.
- Add a debug-only way to run the action directly, since the app has no macro editor.

Depends on `macro-engine`. Uses `trigger-day-time` for the end-to-end check if it has landed.

## Capabilities

### New Capabilities
- `wifi-action`: the Wi-Fi action type, its modes, how it confirms the result, and how it reports failure.

### Modified Capabilities
- None. The action registers through the extension point defined by `macro-model`.

## Impact

- New action type registered under a stable type id.
- Manifest adds `CHANGE_WIFI_STATE` and `ACCESS_WIFI_STATE` (install-time permissions, no user prompt).
- If the spike fails, the project-level decision in `AGENTS.md` (targetSdk 28 instead of a helper) must be revisited.
