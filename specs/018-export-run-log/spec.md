# Feature Specification: Export Run Log

**Feature Branch**: `018-export-run-log`
**Created**: 2026-11-08
**Status**: Implemented
**Input**: Converted from OpenSpec change `export-run-log`.

## Overview

### Why

The run log is already stored in the app-private file `files/runlog.json` (capped at 500 entries), but the only way to read it is the Logs tab, and a successful run shows only "Ran" with no hint of what started it. When a failure needs diagnosing (for example an SMS run that failed with `SecurityException`), the user cannot hand the log to anyone.

### What Changes

- Add an **Export** button on the Logs tab. It opens the system "save as" picker (`ACTION_CREATE_DOCUMENT`) and writes the log as JSON lines (one entry per line, same fields as the stored log). No permission, no manifest entry, nothing written until the user picks a place.
- A **Ran** entry records which trigger started it (the trigger's type id), so the Logs tab reads "Ran: triggered by <type>" instead of "Ran".
- A failed action's entry reads `<action>: <general description>: <exception class>` (for example `sms: Permission refused by the system: SecurityException`), so the log says both what went wrong in plain words and the exception that caused it. Only the exception's class name is recorded, never its message.
- In a debuggable build only, mirror each new entry to logcat so a developer can follow runs over `adb`.
- The export and the logcat mirror carry exactly what the stored log carries: no message text, numbers, sender or notification text.

Assumptions: "beat format" in the request means "better format"; "triggered" is satisfied by "Ran: triggered by <type id>" next to the macro name (no friendly trigger names exist yet, so the type id is shown as is); old entries with an empty detail keep showing plain "Ran"; export covers the whole stored log, not a filtered range.

Assumption: "actual exception" means the exception class name only; exception messages can echo event content (a message body or a number), so they stay out of the log. A failure the action itself explains with a fixed reason keeps that reason.

Out of scope: changing how the log is stored, sharing through the share sheet or `FileProvider`, import, clearing the log, friendly trigger names.

### Capabilities

New Capabilities
None.

Modified Capabilities
- `background-execution`: "Run log" also records the trigger for a ran entry; new requirement for exporting the log.
- `app-security`: "No event content in the run log" also covers the export file and the logcat mirror.

### Impact

- `engine/Runner.kt` (the `RAN` entry gets a detail), `ui/Home.kt` (`outcomeText`, Export button on `LogScreen`), `MainActivity.kt` (document launcher and file write), a small log-to-lines function, `docs/ui-guide.md` if the Logs screen changes are listed there.
- No stored-format change: `detail` already exists on `LogEntry`.
- No dependency, manifest or permission change.

## User Scenarios & Testing

### app-security: No event content in the run log

**Acceptance Scenarios**:
1. **Scenario: Run with event details** — **When** a macro runs from an event carrying a sender name and message text **Then** the run log entry contains neither the sender name nor the message text
2. **Scenario: Export after such a run** — **When** the log is exported after that run **Then** the export file contains neither the sender name nor the message text
3. **Scenario: Debug mirror after such a run** — **When** the same run happens in a debuggable build **Then** the logcat line contains neither the sender name nor the message text

### background-execution: Run log

**Acceptance Scenarios**:
1. **Scenario: Log a run** — **When** a macro runs and one action fails **Then** the log has an entry with the macro name, the failed action, and the reason
2. **Scenario: Unexpected exception in an action** — **When** an action throws a `SecurityException` whose message contains a phone number **Then** the entry reads the action, a plain description such as "Permission refused by the system", and `SecurityException`, and does not contain the phone number
3. **Scenario: Action explains its own failure** — **When** an action fails with its own fixed reason **Then** the entry shows that reason as the description
4. **Scenario: Log shows the trigger of a run** — **When** a macro runs because its battery trigger fired **Then** the ran entry shows the macro name and that it was triggered by the battery trigger
5. **Scenario: Entry from before this change** — **When** the log holds a ran entry with no trigger recorded **Then** the Logs tab shows it as "Ran" without an error
6. **Scenario: Cap reached** — **When** the log holds its maximum entries and a new entry is added **Then** the oldest entry is removed

### background-execution: Run log export

**Acceptance Scenarios**:
1. **Scenario: Export** — **When** the user taps Export and picks a destination **Then** the file holds one JSON line per stored entry, oldest first
2. **Scenario: Picker cancelled** — **When** the user taps Export and leaves the picker without choosing **Then** no file is written and the Logs tab is unchanged
3. **Scenario: Empty log** — **When** the log is empty and the user exports it **Then** the file is created empty and the app shows no error

### background-execution: Debug logcat mirror

**Acceptance Scenarios**:
1. **Scenario: Debug build** — **When** a macro runs in a debuggable build **Then** `adb logcat` shows a line with the macro name and outcome
2. **Scenario: Release build** — **When** a macro runs in a release build **Then** logcat holds no run log entry from the app

## Requirements

### Functional Requirements

- **FR-001** (app-security, MODIFIED): **No event content in the run log**. The run log, its export file and any logcat mirror of it SHALL record the macro name, the trigger, constraint and action type names, the outcome and a failure reason, and SHALL NOT record text content carried by events, such as message bodies, notification text, phone numbers or sender details.
- **FR-002** (background-execution, MODIFIED): **Run log**. The app SHALL keep a capped log of recent runs and failures, each with a time, macro name, outcome (ran, skipped by constraint, action failed) and a reason for any failure. An action failure entry SHALL give a plain-language description of the failure followed by the class name of the exception that caused it, and SHALL NOT include the exception's message. A ran entry SHALL also name the trigger that started it by its type name. The user SHALL be able to view it in the app. When the cap is reached the oldest entries SHALL be dropped.
- **FR-003** (background-execution, ADDED): **Run log export**. The Logs tab SHALL offer an Export action that writes the whole stored log, oldest first, as JSON lines (one entry per line with time, macro name, outcome and detail) to a file the user picks with the system document picker. The app SHALL write nothing until the user has picked a destination, and SHALL NOT need a storage permission for it.
- **FR-004** (background-execution, ADDED): **Debug logcat mirror**. In a debuggable build the app SHALL also write each new run log entry to logcat. In a release build it SHALL NOT write run log entries to logcat.

### Capabilities affected

- `app-security`
- `background-execution`

## Success Criteria

N/A
