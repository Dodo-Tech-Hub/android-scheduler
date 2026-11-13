# Tasks: Export Run Log

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Ran entry shows its trigger

- [x] 1.1 `Runner` adds the `RAN` entry with `event.trigger` as detail; `outcomeText` renders a RAN detail as "Ran: triggered by <detail>" and keeps "Ran" for a blank detail. Verify `RunnerTest` (ran entry detail equals the trigger id) and `HomeTest` (with and without detail).
- [x] 1.2 Extend `RunLogContentTest`: a ran entry from an event with sender and text holds neither. Verify the test passes.
- [x] 1.3 Add `describeFailure(e)` and use it in the `Runner` catch so failures read `<typeId>: <description>: <ExceptionClass>`; `ActionFailure` keeps its fixed reason. Make `AndroidSms` keep the exception class instead of the bare generic result. Verify `ActionFailureLogTest`/`RunnerTest`: `SecurityException` with a number in its message logs the description and class and not the number; an `ActionFailure` logs only its reason; SMS send error logs the class.

## 2. Export

- [x] 2.1 Add `runLogLines(entries)` (JSON lines, oldest first, empty string for no entries). Verify a unit test: order, one line per entry, each line parses back to its entry, empty list gives an empty string, no event content in the output.
- [x] 2.2 Add the Export icon button to `LogScreen` (content description, 48 dp target) and the `CreateDocument` launcher in `MainActivity`; on result write the lines with `"wt"`, do nothing on a null URI, show a short message on a write failure. Verify on the Pixel: export, open the file, one line per entry; cancel the picker, nothing written; no permission prompt. Result: Pixel debug build. Export saved a file to Downloads (35 JSON lines, one per entry, parsed back); backing out of the picker showed nothing and wrote no file; no permission prompt. File name checked by unit test, new name not yet seen on the device.

## 3. Debug mirror

- [x] 3.1 In the `onChange` callback in `App.kt`, log the newest entry to logcat when the app is debuggable. Verify `adb logcat -s RunLog` shows a line on a debug build after a run; confirm no `Log` call runs when the debuggable flag is off (code read or unit test of the guard). Result: Pixel debug build, `adb logcat -s RunLog` showed `TEST battery notification RAN battery_level`; the guard reads `FLAG_DEBUGGABLE` so a release build writes nothing (code read only, not run on a release build).

## 4. Docs and checks

- [x] 4.1 Update `docs/ui-guide.md` if it lists Logs screen controls. Verify `./gradlew test assembleDebug` passes and the spec consistency check is clean.
