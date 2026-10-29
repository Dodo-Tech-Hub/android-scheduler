# Proposal

## Why

The project rule says every trigger and action spec must state its required permission, Accessibility need, ADB/Shizuku need and old-targetSdk need. `day-time-trigger` and `wifi-action` state only parts of it, so a reader cannot tell from the specs what the Wi-Fi action costs the user or why targetSdk stays 28.

## What Changes

- Add a "Platform requirements" requirement to `day-time-trigger` and to `wifi-action` that states the four needs, each checkable on a device or in the manifest.
- No behavior change; the app already works this way.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `day-time-trigger`: adds a requirement stating its platform needs.
- `wifi-action`: adds a requirement stating its platform needs, including that it relies on targetSdk 28.

## Impact

Specs only. No code, manifest or dependency change.
