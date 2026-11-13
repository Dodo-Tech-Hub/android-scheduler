# Implementation Plan: Action Wifi Toggle

**Branch**: `005-action-wifi-toggle` | **Date**: 2026-10-26 | **Spec**: [spec.md](spec.md)

## Context

Builds on `001-macro-engine`: actions are `suspend` functions, failures are isolated and logged, and each type declares its permissions. The app targets SDK 28 on a Pixel 8 Pro with SDK 36. `WifiManager.setWifiEnabled` is documented to always return false for apps targeting SDK 29 or higher; apps targeting 28 or lower are exempt. Whether Android 16 still honors that exemption is unverified, and the MacroDroid wiki says Android 10+ needs a helper app, root, Shizuku or UI automation (that note applies to Play-distributed apps forced to a high targetSdk). See `spec.md` for motivation and behavior.

## Goals / Non-Goals

**Goals:**
- Prove or disprove the targetSdk 28 bet on the Pixel before writing the action.
- A Wi-Fi action whose success means Wi-Fi actually changed.

**Non-Goals:**
- Fallbacks (Shizuku, root, helper APK, Accessibility UI clicks, opening the Wi-Fi settings panel). Chosen only if the spike fails, in a revised design.
- Connecting to a specific network, hotspot, airplane mode.

## Decisions

**Spike first, as a gate.** Task 1 adds a debug button that calls `setWifiEnabled(false)` then `setWifiEnabled(true)` and logs the return value and the resulting `wifiState`, run from the foreground and from the foreground service with the app swiped away. Pass = both calls return true and the state changes in both contexts, with no system dialog. Fail = stop, record the result here, and revise this change before task 2. Reason: the whole single-app plan rests on this call; building the action first would waste work if it fails.

**`WifiManager.setWifiEnabled` directly.** Smallest path at targetSdk 28. Needs `CHANGE_WIFI_STATE` and `ACCESS_WIFI_STATE`, both normal permissions granted at install, so the action declares no runtime permission. Alternative: `Settings.Panel.ACTION_WIFI`. Rejected as primary: it only opens a panel and needs the user's tap, so it cannot run unattended.

**Confirm by waiting for the state broadcast.** After the call returns true, the action suspends until `WIFI_STATE_CHANGED_ACTION` reports `WIFI_STATE_ENABLED` or `WIFI_STATE_DISABLED` matching the target, with a 10-second timeout (`withTimeout`). It reads `wifiState` first, so an already-matching state returns at once (spec: already in requested state). A false return fails immediately with "system refused Wi-Fi change". Alternative: trust the return value. Rejected: the call returns true before the radio changes, and a later refusal would go unreported.

**Toggle reads state at start.** `ENABLED` or `ENABLING` counts as on; `DISABLED` or `DISABLING` counts as off; `UNKNOWN` fails with a reason rather than guessing.

**Debug run button.** Release builds have no way to create this action yet. A debug-only button runs a Wi-Fi action through the engine's runner (so the run log path is exercised), and, if `004-trigger-day-time` has landed, a seed button creates "Day/Time in 2 min -> Wi-Fi off".

## Risks / Trade-offs

- **Android 16 refuses `setWifiEnabled` even at targetSdk 28** → spike passed on the Pixel 8 Pro (2026-10-29): `setWifiEnabled(false)` and `(true)` both returned true and `wifiState` went 3 → 1 → 3 (about 3 s each), from the open app and from the foreground service with the app swiped away and the screen locked (about 40 cycles, none refused). No system dialog was reported. Side effect: toggling Wi-Fi switches off Wireless debugging, so device tests over wireless `adb` need it re-enabled each time.
- **The call works only from the foreground** (background restrictions) → the spike tests the background path explicitly; the engine always runs inside the foreground service, which should count as foreground.
- **Future Android raises the minimum installable targetSdk above 28** → the whole approach breaks; tracked in `AGENTS.md`, out of scope here.
- **Wi-Fi scanning "always available" setting** keeps the radio partly active when off → not visible to the user's Wi-Fi state; no action needed.
