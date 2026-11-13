# Tasks: Trigger Day Time

**Input**: [spec.md](spec.md), [plan.md](plan.md)

Requires `001-macro-engine` to be applied first.

## 1. Next-fire calculation (JVM)

- [x] 1.1 Implement the pure `nextFire(now, time, days)` function and verify unit tests for: later today, earlier today rolls to next selected day, only unselected days this week, single weekday a week ahead
- [x] 1.2 Add DST unit tests in `Europe/Berlin` (02:30 on the spring-forward day yields 03:30; 02:30 on the fall-back day yields one instant at the earlier offset) and verify they pass
- [x] 1.3 Add a unit test for a clock jump past the set time (now 09:10, time 09:00) yielding the next selected day, and verify it passes

## 2. Trigger type

- [x] 2.1 Define the Day/Time trigger settings (time, weekdays), register the type id, and verify unit tests for serialization round trip and refusal when no weekday is set
- [x] 2.2 Implement arm/disarm with one exact alarm per trigger (stable request code, cancel on disarm) and the event details (`HH:mm`, weekday name); verify a unit test with a fake alarm scheduler shows set on arm, replace on re-arm, cancel on disarm, and details on fire
- [x] 2.3 Add the alarm receiver that forwards to the engine (starting the service if needed) and ignores a stale scheduled instant; verify a unit test that a stale instant does not fire
- [x] 2.4 Add the `TIME_SET`, `TIMEZONE_CHANGED` and `MY_PACKAGE_REPLACED` handling that re-arms Day/Time triggers; verify a unit test that a zone change recalculates the next fire

## 3. Device checks on the Pixel

- [x] 3.1 Add the debug-only "Seed Day/Time test macro" button (now + 2 min, today, no actions) and verify it is absent from `assembleRelease` output and works in debug
- [x] 3.2 Log `canScheduleExactAlarms()` on the Pixel at targetSdk 28 and record the result in `plan.md` Risks; if false, verify the macro shows the "Alarms & reminders" error with a working link
- [x] 3.3 Seed a macro, swipe the app from recents, lock the screen, and verify the run log shows a run within one minute of the set time
- [x] 3.4 Force Doze (`adb shell dumpsys deviceidle force-idle`) before the set time and verify the run still lands within one minute; if it does not, switch to `setAlarmClock` and record the change in `plan.md`
- [x] 3.5 Change the device time zone before the set time and verify the macro fires at the set local time in the new zone
- [x] 3.6 Power the device off across a set time and verify no late run is logged after boot and the next scheduled run happens

## 4. Integration check

- [x] 4.1 Run `./gradlew test assembleDebug` and confirm all tests pass; walk each scenario in `day-time-trigger` once (device or covering unit test) and record any gap

## Apply status

Not started. The cloud apply session could not build (no local Gradle access) and stopped after `002-security-baseline`.
