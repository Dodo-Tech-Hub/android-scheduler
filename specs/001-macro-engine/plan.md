# Implementation Plan: Macro Engine

**Branch**: `001-macro-engine` | **Date**: 2026-10-26 | **Spec**: [spec.md](spec.md)

## Context

Greenfield: no code exists. Constraints come from the project context config and `research/macrodroid-features.md`: single app module, Kotlin + Compose, targetSdk 28, sideloaded, tested on a Pixel 8 Pro (SDK 36). The MVP features (Day/Time, Device Boot, Battery Level, Power Connected, Notification; Display Notification, Popup Message, Vibrate, Set Variable, Torch; Time of Day, Battery Level, Screen On/Off) each arrive as their own change and must plug into this engine.

See `spec.md` for motivation and the required behavior.

## Goals / Non-Goals

**Goals:**
- One small core that feature changes extend by registering a type.
- Engine logic testable on the JVM with no Android runtime.
- Reliable background operation on the Pixel.

**Non-Goals:**
- Variables, magic text, control flow, per-action constraints, import/export, a macro editor UI (only a list-and-toggle screen to prove the engine).
- Splitting into multiple Gradle modules.

## Decisions

**Application id is `io.github.dodotechhub.androidscheduler`.** The handoff plan's `io.github.dodotechhub.android-scheduler` contains a hyphen, which is not a valid Android application id segment. Dropping the hyphen is the smallest fix.

**Plain Kotlin core, Android at the edges.** The macro model, registry and runner are plain Kotlin classes with no Android imports. Each trigger/action/constraint type is a small class behind three interfaces (`Trigger`, `Action`, `Constraint`); Android code lives only in the concrete types, the service and storage. Reason: the run semantics in the spec (OR/AND/failure isolation) can be unit-tested on the JVM in seconds. Alternative: put logic in the service. Rejected: untestable without a device.

**Type registry keyed by string id.** Each type registers `id -> serializer + factory`. Stored macros reference types by id. An unknown id loads the macro disabled with an error (spec: unknown type on load). Alternative: sealed class hierarchy. Rejected: every feature change would edit one shared file.

**Triggers are armed and disarmed.** A trigger has `arm(onEvent)` and `disarm()`. The engine arms triggers of enabled macros when the service starts and disarms them when a macro is disabled or the service stops. A fired event is passed to the runner with a string map of details. Reason: matches the spec rule that triggers listen only while armed, and lets broadcast triggers register and unregister receivers.

**Runner is sequential on one coroutine dispatcher.** Each run starts in a coroutine; actions are `suspend` functions called in order, each wrapped in try/catch that records failure and continues. Constraints are evaluated first, all of them, and any false skips the run. Alternative: a thread per run. Rejected: no need yet, harder to reason about.

**Storage: one JSON file with a format version, via kotlinx.serialization.** Macros are small polymorphic trees, so a JSON file in app-private storage is the smallest thing that works. Each macro is parsed independently so one bad macro does not block the rest. Writes go to a temp file and are renamed, so an interrupted write cannot corrupt the stored file. Alternative: Room. Rejected: schema migrations for every new type, no benefit at this size. Revisit if macros reach thousands.

**Foreground service owns the engine.** The service starts when the first macro is enabled, stops when the last is disabled, and a boot receiver restarts it. At targetSdk 28 no `foregroundServiceType` is needed. The persistent notification shows the enabled count and opens the app.

**Run log: capped in-memory ring buffer, mirrored to a small file.** Cap is 500 entries. Kept in memory for the UI; written so it survives service restarts. Alternative: logcat only. Rejected: the user cannot read logcat on the phone.

**Minimal UI: one list screen.** Shows macros with a toggle, the run log, and the battery optimization notice. No editor. Test macros are created by a debug-only seed in the first feature change. Alternative: build the editor now. Rejected: biggest chunk of work, and it needs feature types to edit.

## Risks / Trade-offs

- **Foreground service start from boot on Android 16 with targetSdk 28** may be blocked or delayed → verify on the Pixel in this change's verify step; if blocked, fall back to starting the service from the app launch and document the limitation. **Status: boot start on Android 16 not yet tested; task 4.2 stays open.**
- **Notification permission on Android 13+** may hide the persistent notification when targetSdk is low → verify on device; a hidden foreground notification still keeps the service alive but the user cannot see it. Surface a notice in the app if notifications are off.
- **Battery optimization / vendor kills** can stop the service → guidance notice (spec) is a mitigation, not a guarantee.
- **targetSdk 28 on SDK 36** may produce install warnings (Play Protect) → accepted for sideload; confirm the debug APK installs via `adb install`.
- **JSON file is rewritten whole on every change** → fine for tens of macros; revisit if it grows.
