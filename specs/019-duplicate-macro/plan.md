# Implementation Plan: Duplicate Macro

**Branch**: `019-duplicate-macro` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Context

- `MacroRow` (`ui/MacroRow.kt`) ends with the enable `Switch` and `AppIconButton(Delete, "Delete macro <name>")`. It is called once, from `MacrosTab` in `MainActivity.kt` (delete is `runCatching { app.repo.delete(m.id) }`, no confirmation), and positionally in `MacroRowTest`.
- `MacroRepository` (`engine/Storage.kt`) holds the ordered list; every change goes through `commit()`, which saves to disk before updating the flow, so a failed save leaves the list unchanged. Calls are `synchronized`.
- `Macro` holds live `Trigger`/`Action`/`Constraint` instances (a trigger is armed in place). A copy must not share them: it needs fresh instances built from `typeId` + `config`, which `MacroStorage.encode`/`decode` already do, unknown types included (`StorageTest` covers the round trip of an unknown type).
- `decode` derives `error` from unknown types and forces `enabled = false` when there is one.
- The run log stores the macro name (`LogEntry.macro`), not the id, so a copy with a new name has no history (FR-008) with no extra work.
- No snackbar exists yet; `ObjectScreen`'s `Scaffold` has no `snackbarHost`. `material-icons-extended` is present (`ContentCopy`, `MoreVert`).
- No window-size-class library is in `app/build.gradle.kts` (no version catalog in this repo).

**Technical context**: Kotlin, Jetpack Compose Material 3 (BOM 2025.06.00), JSON file storage via kotlinx-serialization. Tests: JUnit 4 + Robolectric (`sdk = [28]`) + Compose `createComposeRule`; screen width set with `@Config(qualifiers = "w411dp-h891dp")` as in `PermissionsScreenTest`. No new dependency.

## Constitution Check

- I targetSdk 28: unchanged. II Platform needs: none (no new trigger/action/constraint). III Onboarding: unaffected. IV Security: below. V Device check: T010. Pass.

## Goals / Non-Goals

**Goals:** one-tap copy below the original, off, with a free "(copy N)" name; row actions sized by width class.

**Non-Goals:** Undo, rename at copy time, duplicate from the editor, a delete confirmation.

## Decisions

**1. Copy name is a pure function.** `copyName(name, taken: Set<String>)` in `engine/Storage.kt`: `"$name (copy)"` if free, else `"$name (copy N)"` for the lowest free N >= 2. Exact-match only, so `"Alarm (copy)"` gives `"Alarm (copy) (copy)"`.

**2. Copy via the storage round trip.** `MacroStorage.copyOf(m, id, name)` = `decode(encode(m) + id/name/enabled=false)`. Why: fresh item instances, the same settings, and the load error recomputed with the new name, all from existing code. Alternative: a `Macro.copy` sharing item objects. Rejected: two macros would arm one trigger instance.

**3. `MacroRepository.duplicate(id): Macro`.** Inside `synchronized`: find the original's index, build the copy with `UUID.randomUUID()` and `copyName` over current names, `commit` the list with the copy inserted at index + 1. Order is the stored order, so it survives a restart. Fast taps run one after another, each seeing the previous copy's name.

**4. Width check without a library.** `LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP` (600) inside `MacroRow`. It is the window width (split screen and rotation recompose it), it matches the Material breakpoint, and Robolectric qualifiers can set it. Rejected: `material3-window-size-class` (a dependency for one comparison) and `BoxWithConstraints` (measures free space, which FR-002 rules out).

**5. Row.** `MacroRow` gets `onDuplicate`. Wide: `AppIconButton(ContentCopy, "Duplicate macro <name>")` then Delete. Compact: `AppIconButton(MoreVert, "More options for macro <name>")` anchoring a Material `DropdownMenu` with "Duplicate" then "Delete". The switch stays inline. `docs/ui-guide.md` says "No plain drop-down menus" for option sets; an overflow menu of actions is a different control, and the guide is updated to say so.

**6. Snackbar.** `ObjectScreen` gets `snackbarHost: @Composable () -> Unit = {}` passed to `Scaffold`. `MacrosTab` holds a `SnackbarHostState`; `onDuplicate` runs `runCatching { app.repo.duplicate(m.id) }` and shows "Duplicated <name>" or "Could not duplicate <name>".

## Security

- Entry points: none new. No exported component, intent filter or manifest change.
- Permissions and special access: none. The copy starts off, so it cannot fire or request permissions until the user turns it on.
- Data stored or logged: one more macro in the existing macros file, same format. Nothing logged.

## Risks / Trade-offs

- [Save runs on the main thread] → same as delete and toggle today; the file is small.
- [A copy of an errored macro carries an error text naming the copy] → recomputed by `decode`, so it matches what a restart would show.
- [Menu items say "Duplicate"/"Delete" without the name] → the menu opens from a button announced with the name; matches spec US2.
