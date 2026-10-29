# wifi-action Specification

## Purpose

Lets a macro turn the device's Wi-Fi on, off, or flip its current state, and tells the user clearly when the system does not allow the change.

## Requirements

### Requirement: Action modes
A Wi-Fi action SHALL have exactly one mode: turn on, turn off, or toggle. The mode SHALL be saved and reloaded with the macro.

#### Scenario: Mode survives restart
- **WHEN** a macro with a Wi-Fi action in mode "turn off" is saved and the app restarts
- **THEN** the action is still in mode "turn off"

### Requirement: Turn on and turn off
In mode "turn on" or "turn off", the action SHALL set Wi-Fi to that state. If Wi-Fi is already in that state, the action SHALL succeed without changing anything.

#### Scenario: Turn off while on
- **WHEN** Wi-Fi is on and a macro runs a Wi-Fi action in mode "turn off"
- **THEN** Wi-Fi is off and the action succeeds

#### Scenario: Already in requested state
- **WHEN** Wi-Fi is off and a macro runs a Wi-Fi action in mode "turn off"
- **THEN** Wi-Fi stays off and the action succeeds

### Requirement: Toggle
In mode "toggle", the action SHALL set Wi-Fi to the opposite of its state at the moment the action starts.

#### Scenario: Toggle while on
- **WHEN** Wi-Fi is on and a macro runs a Wi-Fi action in mode "toggle"
- **THEN** Wi-Fi is off and the action succeeds

### Requirement: Result is confirmed
The action SHALL succeed only after Wi-Fi reaches the requested state. If the system refuses the change, or Wi-Fi does not reach the requested state within 10 seconds, the action SHALL fail with a reason, and the macro SHALL continue with its next action.

#### Scenario: System refuses
- **WHEN** a macro runs a Wi-Fi action and the system refuses the change
- **THEN** the run log records the Wi-Fi action as failed with the reason "system refused Wi-Fi change" and the next action runs

#### Scenario: State not reached in time
- **WHEN** the system accepts the change but Wi-Fi is not in the requested state after 10 seconds
- **THEN** the run log records the Wi-Fi action as failed with a timeout reason

### Requirement: No user prompt needed
The action SHALL work without any runtime permission prompt or special access grant from the user.

#### Scenario: Fresh install
- **WHEN** the app is newly installed and a macro with a Wi-Fi action runs from the background
- **THEN** Wi-Fi changes without any system dialog appearing

### Requirement: Platform requirements
The Wi-Fi action SHALL need the install-time permissions CHANGE_WIFI_STATE and ACCESS_WIFI_STATE, no Accessibility service and no ADB or Shizuku grant. It SHALL rely on the app targeting API 28, because later targets make the system ignore the call that changes Wi-Fi.

#### Scenario: Manifest
- **WHEN** the manifest is read
- **THEN** it declares CHANGE_WIFI_STATE and ACCESS_WIFI_STATE and the app's targetSdk is 28

#### Scenario: No extra setup
- **WHEN** a user enables a macro with a Wi-Fi action
- **THEN** no Accessibility, ADB or Shizuku step is asked for
