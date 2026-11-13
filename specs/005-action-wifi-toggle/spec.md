# Feature Specification: Action Wifi Toggle

**Feature Branch**: `005-action-wifi-toggle`
**Created**: 2026-10-26
**Status**: Implemented
**Input**: Converted from OpenSpec change `action-wifi-toggle`.

## Overview

### Why

Turning Wi-Fi on or off from a macro is one of the first automations the user needs (for example, Wi-Fi off at night). It is also the test of the project's main bet: that targeting SDK 28 keeps `WifiManager.setWifiEnabled` working on new Android without a helper app, root or Shizuku.

### What Changes

- Add a Wi-Fi action type with three modes: turn on, turn off, toggle.
- The action confirms the result: it succeeds only when Wi-Fi reaches the requested state, and fails with a reason otherwise.
- First task is an on-device spike on the Pixel 8 Pro (SDK 36). If the system refuses the change at targetSdk 28, implementation stops and this change is revised before any further work.
- Add a debug-only way to run the action directly, since the app has no macro editor.

Depends on `001-macro-engine`. Uses `004-trigger-day-time` for the end-to-end check if it has landed.

### Capabilities

#### New Capabilities
- `wifi-action`: the Wi-Fi action type, its modes, how it confirms the result, and how it reports failure.

#### Modified Capabilities
- None. The action registers through the extension point defined by `macro-model`.

### Impact

- New action type registered under a stable type id.
- Manifest adds `CHANGE_WIFI_STATE` and `ACCESS_WIFI_STATE` (install-time permissions, no user prompt).
- If the spike fails, the project-level decision in `AGENTS.md` (targetSdk 28 instead of a helper) must be revisited.

## User Scenarios & Testing

### wifi-action: Action modes

**Acceptance Scenarios**:
1. **Scenario: Mode survives restart** — **When** a macro with a Wi-Fi action in mode "turn off" is saved and the app restarts **Then** the action is still in mode "turn off"

### wifi-action: Turn on and turn off

**Acceptance Scenarios**:
1. **Scenario: Turn off while on** — **When** Wi-Fi is on and a macro runs a Wi-Fi action in mode "turn off" **Then** Wi-Fi is off and the action succeeds
2. **Scenario: Already in requested state** — **When** Wi-Fi is off and a macro runs a Wi-Fi action in mode "turn off" **Then** Wi-Fi stays off and the action succeeds

### wifi-action: Toggle

**Acceptance Scenarios**:
1. **Scenario: Toggle while on** — **When** Wi-Fi is on and a macro runs a Wi-Fi action in mode "toggle" **Then** Wi-Fi is off and the action succeeds

### wifi-action: Result is confirmed

**Acceptance Scenarios**:
1. **Scenario: System refuses** — **When** a macro runs a Wi-Fi action and the system refuses the change **Then** the run log records the Wi-Fi action as failed with the reason "system refused Wi-Fi change" and the next action runs
2. **Scenario: State not reached in time** — **When** the system accepts the change but Wi-Fi is not in the requested state after 10 seconds **Then** the run log records the Wi-Fi action as failed with a timeout reason

### wifi-action: No user prompt needed

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is newly installed and a macro with a Wi-Fi action runs from the background **Then** Wi-Fi changes without any system dialog appearing

## Requirements

### Functional Requirements

- **FR-001** (wifi-action, ADDED): **Action modes**. A Wi-Fi action SHALL have exactly one mode: turn on, turn off, or toggle. The mode SHALL be saved and reloaded with the macro.
- **FR-002** (wifi-action, ADDED): **Turn on and turn off**. In mode "turn on" or "turn off", the action SHALL set Wi-Fi to that state. If Wi-Fi is already in that state, the action SHALL succeed without changing anything.
- **FR-003** (wifi-action, ADDED): **Toggle**. In mode "toggle", the action SHALL set Wi-Fi to the opposite of its state at the moment the action starts.
- **FR-004** (wifi-action, ADDED): **Result is confirmed**. The action SHALL succeed only after Wi-Fi reaches the requested state. If the system refuses the change, or Wi-Fi does not reach the requested state within 10 seconds, the action SHALL fail with a reason, and the macro SHALL continue with its next action.
- **FR-005** (wifi-action, ADDED): **No user prompt needed**. The action SHALL work without any runtime permission prompt or special access grant from the user.

### Capabilities affected
- `wifi-action`

## Success Criteria

N/A
