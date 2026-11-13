# Feature Specification: Spec Platform Needs

**Feature Branch**: `007-spec-platform-needs`
**Created**: 2026-10-29
**Status**: Implemented
**Input**: Converted from OpenSpec change `spec-platform-needs`.

## Overview

### Why

The project rule says every trigger and action spec must state its required permission, Accessibility need, ADB/Shizuku need and old-targetSdk need. `day-time-trigger` and `wifi-action` state only parts of it, so a reader cannot tell from the specs what the Wi-Fi action costs the user or why targetSdk stays 28.

### What Changes

- Add a "Platform requirements" requirement to `day-time-trigger` and to `wifi-action` that states the four needs, each checkable on a device or in the manifest.
- No behavior change; the app already works this way.

### Capabilities

#### New Capabilities

None.

#### Modified Capabilities
- `day-time-trigger`: adds a requirement stating its platform needs.
- `wifi-action`: adds a requirement stating its platform needs, including that it relies on targetSdk 28.

### Impact

Specs only. No code, manifest or dependency change.

## User Scenarios & Testing

### day-time-trigger: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: Fresh install** — **When** the app is installed and a Day/Time macro is enabled **Then** no permission prompt and no Accessibility or ADB step is needed for the trigger to fire
2. **Scenario: Exact alarms at the current target** — **When** the app targets API 28 and a Day/Time macro is enabled on a device that has not granted "Alarms & reminders" **Then** the trigger still schedules exact alarms and the system records the allow reason as compatibility

### wifi-action: Platform requirements

**Acceptance Scenarios**:
1. **Scenario: Manifest** — **When** the manifest is read **Then** it declares CHANGE_WIFI_STATE and ACCESS_WIFI_STATE and the app's targetSdk is 28
2. **Scenario: No extra setup** — **When** a user enables a macro with a Wi-Fi action **Then** no Accessibility, ADB or Shizuku step is asked for

## Requirements

### Functional Requirements

- **FR-001** (day-time-trigger, ADDED): **Platform requirements**. The Day/Time trigger SHALL need no install-time permission, no Accessibility service and no ADB or Shizuku grant. Its only special access is "Alarms & reminders". At targetSdk 28 the system allows exact alarms without a user grant; a higher target would need the app to declare that access.
- **FR-002** (wifi-action, ADDED): **Platform requirements**. The Wi-Fi action SHALL need the install-time permissions CHANGE_WIFI_STATE and ACCESS_WIFI_STATE, no Accessibility service and no ADB or Shizuku grant. It SHALL rely on the app targeting API 28, because later targets make the system ignore the call that changes Wi-Fi.

### Capabilities affected
- `day-time-trigger`
- `wifi-action`

## Success Criteria

N/A
