# Implementation Plan: Trigger Day Time

**Branch**: `004-trigger-day-time` | **Date**: 2026-10-26 | **Spec**: [spec.md](spec.md)

## Context

Builds on `001-macro-engine`: triggers implement `arm(onEvent)` / `disarm()`, register by type id, and the foreground service arms them. App targets SDK 28 and runs on a Pixel 8 Pro with SDK 36. No macro editor exists. See `spec.md` for motivation and behavior.

## Goals / Non-Goals

**Goals:**
- Fire within one minute of the set time, in Doze, with the app swiped away.
- Next-fire calculation as pure Kotlin, unit-tested on the JVM.

**Non-Goals:**
- Multiple times per trigger (a macro can hold several Day/Time triggers; OR semantics cover it).
- Day-of-month, intervals, sunrise/sunset, calendar triggers.
- Editor UI for the trigger.

## Decisions

**Exact alarm per armed trigger via `AlarmManager.setExactAndAllowWhileIdle(RTC_WAKEUP, …)`.** Only exact-while-idle alarms meet the one-minute rule in Doze. Alternative: `setAlarmClock`. Rejected for now: shows an alarm icon in the status bar and is meant for user-visible alarms; keep as fallback if the Pixel delays the idle alarm. Alternative: WorkManager. Rejected: inexact, can be late by many minutes.

**One alarm at a time per trigger, re-armed after each fire.** On arm, compute the next fire instant and set one alarm. On fire, emit the event, then compute and set the next one. `PendingIntent` request code derives from macro id + trigger index, so re-arming replaces instead of stacking, and disarm cancels it.

**Next-fire calculation with `java.time`.** `nextFire(now: ZonedDateTime, time: LocalTime, days: Set<DayOfWeek>): ZonedDateTime` walks forward from today up to 7 days and picks the first selected day whose `ZonedDateTime.of(date, time, zone)` is strictly after `now`. `ZonedDateTime.of` already resolves DST: a time in a gap shifts forward by the gap length, a time in an overlap takes the earlier offset. This matches the spec without extra code. The function is pure, so all spec scenarios (DST, unselected day, clock jump) become JVM unit tests with fixed zones such as `Europe/Berlin`.

**Re-arm on `TIME_SET` and `TIMEZONE_CHANGED`.** A manifest receiver for these broadcasts tells the engine to disarm and re-arm Day/Time triggers, which recalculates from the new local time. Both broadcasts are on the implicit-broadcast exemption list, so a manifest receiver works. A clock jumped past the set time simply yields the next day, which is the spec's "no late delivery" rule.

**No catch-up after boot.** After boot the engine re-arms triggers (from `001-macro-engine`), and `nextFire` only looks forward from now. Missed times are dropped by construction.

**Alarm receiver goes through the service.** The alarm `PendingIntent` targets a broadcast receiver that forwards to the running engine; if the service is not running (killed), the receiver starts it, which re-arms and fires. To avoid a double fire, the receiver passes the scheduled instant and the trigger fires only if that instant matches its current schedule.

**Exact alarm access check.** On API 31+, call `AlarmManager.canScheduleExactAlarms()`. At targetSdk 28 this is expected to return true without the grant; if it returns false, the trigger reports the "Alarms & reminders" access as missing through the engine's permission declaration, and the macro shows the error. Link to `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` from the error.

**Debug seed.** A debug-only button on the list screen creates "Test Day/Time" with a trigger at now + 2 minutes on today's weekday and no actions. The run log entry proves the fire. Built with `BuildConfig.DEBUG` so it is absent in release.

## Risks / Trade-offs

- **Pixel defers `setExactAndAllowWhileIdle` in deep Doze** (it is rate-limited to about once per 9 minutes per app) → fine for one schedule; many Day/Time macros firing close together may slip. Mitigation: switch to `setAlarmClock` if the on-device Doze test misses the one-minute window.
- **Exact alarms at targetSdk 28 on Android 16** → verified on the Pixel 8 Pro (2026-10-29): the alarm is accepted with `exactAllowReason=compat` and fires without the "Alarms & reminders" grant, so the access error path does not trigger on this device. The seed button is gated on `FLAG_DEBUGGABLE` (debug types registered only for debuggable builds), not `BuildConfig.DEBUG`; release manifests carry no `debuggable`, so it is absent there.
- **Alarm lost on app update** (alarms are cleared when the package is replaced) → re-arm on `MY_PACKAGE_REPLACED` in the same receiver as boot.
- **Run log timing** depends on the engine's clock; tests use an injected clock.
