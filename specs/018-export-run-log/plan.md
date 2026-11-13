# Implementation Plan: Export Run Log

**Branch**: `018-export-run-log` | **Date**: 2026-11-08 | **Spec**: [spec.md](spec.md)

## Context

- `RunLog` (in `engine/Runner.kt`) keeps up to 500 `LogEntry(time, macro, outcome, detail)` and calls `onChange` on each add; `App.kt` persists the list to `files/runlog.json` (whole-file rewrite). `allowBackup="false"` already keeps it out of backups.
- `Runner` adds `RAN` with an empty detail at the end of a run; `Event.trigger` holds the trigger type id.
- `outcomeText` (ui/Home.kt) renders "Ran" or "<outcome>: <detail>". `LogsTab` in `MainActivity.kt` polls `app.log.entries`. `MainActivity` already registers one `ActivityResultLauncher`.
- Verified on the Pixel: the stored file is readable over `adb shell run-as` on a debug build.

## Goals / Non-Goals

**Goals:**
- Get the log out of the app on a user action, without a permission.
- Make a ran entry say what started it.

**Non-Goals:**
- Changing storage, sharing through other apps, importing, clearing.

## Decisions

**1. Export through `ACTION_CREATE_DOCUMENT` (`ActivityResultContracts.CreateDocument("application/x-ndjson")`, suggested name `scheduler-run-log-yyyyMMdd-HHmmss.jsonl` from the local time, so repeated exports do not collide).** The activity registers the launcher beside the existing one; on result it opens the URI with `contentResolver.openOutputStream(uri, "wt")` and writes the lines. Why: no manifest entry, no `FileProvider`, no permission; the user picks the place. Alternative: `ACTION_SEND` with a `FileProvider`. Rejected: adds an exported-adjacent component and a manifest entry for the same result.

**2. File format: JSON lines from a pure function `runLogLines(entries): String`.** It reuses `LogEntry.serializer()` with `Json.encodeToString` per entry, joined by `\n`, oldest first. Why: same fields as the stored file, unit-testable without Android, greppable. A cancelled picker returns a null URI: do nothing. A failed write shows a short message ("Could not save the log"), no detail.

**3. Ran entry detail = `event.trigger`.** `Runner` adds `LogEntry(..., Outcome.RAN, event.trigger)`. `outcomeText` renders RAN with a detail as "Ran: triggered by <detail>"; blank detail keeps "Ran", which covers entries stored before this change. Why: `detail` already exists, so no migration; the trigger type id is a fixed type name, not event content. Trade-off: the id (for example `battery.level`) shows as is until friendly trigger names exist.

**4. Debug logcat mirror in the `onChange` callback in `App.kt`.** When `applicationInfo.flags and FLAG_DEBUGGABLE != 0`, log the newest entry with `Log.d("RunLog", "<macro> <outcome> <detail>")`. Why: `FLAG_DEBUGGABLE` needs no `buildFeatures.buildConfig` change and is false in release. Only the last entry is logged, not the whole list.

**5. Export button placement.** An Export action in the Logs screen's top area next to the title, as an icon button with a content description "Export log" and a 48 dp target, per `docs/ui-guide.md`. Why: it acts on the whole log, not one card.

**6. Failure format `<typeId>: <description>: <ExceptionClass>`.** `Runner` already catches action exceptions and logs `"${a.typeId}: $why"`. A small `describeFailure(e)` maps known classes to a plain description (`SecurityException` -> "Permission refused by the system", `IOException` -> "Network or file problem", anything else -> "Unexpected error") and the entry appends `e::class.simpleName`. An `ActionFailure` keeps its own fixed reason as the description and adds no class name. Exception messages are never logged: they can carry event content (`RunLogContentTest` already guards this). `AndroidSms` currently turns any `RuntimeException` into the generic result and drops the class, so it must pass the class name on (as an `ActionFailure` reason carrying the class) to keep the format for SMS failures. Why: the 17:50 `sms: SecurityException` case showed that the class alone, without a description, is hard to read and that wrapped exceptions lose it.

## Security

- Entry points: none new. No exported component, no intent filter. The document picker is a system UI that returns a URI for one file the user chose; the app writes to it once.
- Permissions and special access: none.
- Data stored or logged: the export file holds exactly what `runlog.json` holds (macro name, outcome, type names, reason); the user decides where it goes and it leaves the app's private storage then. The logcat mirror exists only in debuggable builds, where logcat is already readable over `adb`. No message text, numbers or sender go to either (see the `app-security` requirement in spec.md); `RunLogContentTest` is extended to cover the export lines.

## Risks / Trade-offs

- [Users may save the file to shared storage or send it on] → it holds no event content by design; the Export label says it contains the run history.
- [Trigger type id is not friendly wording] → accepted; revisit with friendly trigger names.
- [`FLAG_DEBUGGABLE` is true for any debuggable build, not only gradle debug] → intended: that is the case where logcat is readable anyway.
