# Proposal

## Why

Running a macro at a set time on set days is the core use case of a scheduler app, and the user needs it first. The `macro-engine` change defines how triggers plug in but ships no real trigger, so nothing can fire yet except a debug fake.

## What Changes

- Add a Day/Time trigger type: one time of day (hour and minute) plus a set of weekdays. It fires once at that local time on each selected day.
- The trigger uses device local time and follows time zone and clock changes.
- A firing missed while the device was off is not delivered late.
- The trigger passes the fire time and weekday to the run as event details.
- Add a debug-only way to create a Day/Time test macro, since the app has no macro editor yet.

Depends on `macro-engine` (trigger interface, registry, service, run log).

## Capabilities

### New Capabilities
- `day-time-trigger`: the Day/Time trigger type, its settings, when it fires, and how it handles time changes and missed times.

### Modified Capabilities
- None. The trigger registers through the extension point defined by `macro-model`.

## Impact

- New trigger type registered under a stable type id.
- Uses the system alarm service for exact wake-ups; may need the "Alarms & reminders" special access on Android 12+ (to verify at targetSdk 28 on the Pixel).
- New receiver in the manifest for alarm and time/time-zone change broadcasts.
- Debug build gets a button to seed a test macro.
