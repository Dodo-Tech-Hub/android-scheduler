# Proposal

## Why

The app has no code yet. Every trigger, action and constraint in the MVP (see `research/macrodroid-features.md`) needs a shared core to plug into: a macro model, a way to run macros when events occur, storage that survives restarts, and a background component that keeps triggers alive. Building the core first lets each feature change be a small plug-in.

## What Changes

- Define a macro as: a name, an enabled flag, one or more triggers (any one starts the macro), zero or more constraints (all must pass), and an ordered list of actions.
- Define extension points so a feature change adds one trigger, action or constraint type without touching the engine.
- Run a macro when one of its triggers fires: check constraints, then run actions in order. A failing action is logged and skipped; later actions still run.
- Store macros on the device and reload them after app restart and reboot.
- Run a foreground service with a persistent notification so triggers keep listening, and restart it after boot.
- Keep a capped run log of recent macro runs and action failures.
- Scaffold of the Android project itself (Gradle, Compose shell, targetSdk 28) is part of this change because nothing exists to build on. No user-facing macro editor UI beyond a minimal list/toggle screen to prove the engine on device.

Not in this change: any concrete trigger/action/constraint (one change each), variables and magic text, control flow (if/loop/wait), per-action constraints, import/export, a full macro editor.

## Capabilities

### New Capabilities
- `macro-model`: macro structure, trigger/action/constraint extension points, and run semantics (OR triggers, AND constraints, sequential actions, failure handling).
- `macro-persistence`: saving, loading and enabling/disabling macros across restarts.
- `background-execution`: foreground service lifetime, boot restart, and the run log.

### Modified Capabilities

## Impact

- New Android project at the repo root: Kotlin, Jetpack Compose, Gradle KTS, compileSdk latest, targetSdk 28, minSdk 26 (to confirm against the Pixel).
- Manifest: foreground-service and `RECEIVE_BOOT_COMPLETED` permissions, a service, a boot receiver.
- Dependency: a JSON serialization library (kotlinx.serialization) for storage.
- Defers the unverified targetSdk 28 risks on Android 16 (foreground service start from boot, notification permission) to on-device checks listed in design.md.
