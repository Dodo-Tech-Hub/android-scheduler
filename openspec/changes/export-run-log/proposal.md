# Proposal

## Why

The run log is already stored in the app-private file `files/runlog.json` (capped at 500 entries), but the only way to read it is the Logs tab, and a successful run shows only "Ran" with no hint of what started it. When a failure needs diagnosing (for example an SMS run that failed with `SecurityException`), the user cannot hand the log to anyone.

## What Changes

- Add an **Export** button on the Logs tab. It opens the system "save as" picker (`ACTION_CREATE_DOCUMENT`) and writes the log as JSON lines (one entry per line, same fields as the stored log). No permission, no manifest entry, nothing written until the user picks a place.
- A **Ran** entry records which trigger started it (the trigger's type id), so the Logs tab reads "Ran: triggered by <type>" instead of "Ran".
- A failed action's entry reads `<action>: <general description>: <exception class>` (for example `sms: Permission refused by the system: SecurityException`), so the log says both what went wrong in plain words and the exception that caused it. Only the exception's class name is recorded, never its message.
- In a debuggable build only, mirror each new entry to logcat so a developer can follow runs over `adb`.
- The export and the logcat mirror carry exactly what the stored log carries: no message text, numbers, sender or notification text.

Assumptions: "beat format" in the request means "better format"; "triggered" is satisfied by "Ran: triggered by <type id>" next to the macro name (no friendly trigger names exist yet, so the type id is shown as is); old entries with an empty detail keep showing plain "Ran"; export covers the whole stored log, not a filtered range.

Assumption: "actual exception" means the exception class name only; exception messages can echo event content (a message body or a number), so they stay out of the log. A failure the action itself explains with a fixed reason keeps that reason.

Out of scope: changing how the log is stored, sharing through the share sheet or `FileProvider`, import, clearing the log, friendly trigger names.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `background-execution`: "Run log" also records the trigger for a ran entry; new requirement for exporting the log.
- `app-security`: "No event content in the run log" also covers the export file and the logcat mirror.

## Impact

- `engine/Runner.kt` (the `RAN` entry gets a detail), `ui/Home.kt` (`outcomeText`, Export button on `LogScreen`), `MainActivity.kt` (document launcher and file write), a small log-to-lines function, `docs/ui-guide.md` if the Logs screen changes are listed there.
- No stored-format change: `detail` already exists on `LogEntry`.
- No dependency, manifest or permission change.
