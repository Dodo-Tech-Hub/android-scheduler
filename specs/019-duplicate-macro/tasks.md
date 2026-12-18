# Tasks: Duplicate Macro

**Input**: [spec.md](spec.md), [plan.md](plan.md). Paths below are under `app/src/{main,test}/java/io/github/dodotechhub/androidscheduler/`. Tests are requested (plan decisions 1-3).

## Phase 1: Foundational (engine, blocks US1)

- [ ] T001 Add top-level `copyName(name: String, taken: Set<String>): String` in `engine/Storage.kt` ("<name> (copy)", else lowest free "(copy N)", N >= 2, exact match only). Test in `engine/StorageTest.kt`: free name; "(copy)" taken gives "(copy 2)"; "(copy)" and "(copy 3)" taken gives "(copy 2)"; "Alarm (copy)" gives "Alarm (copy) (copy)".
- [ ] T002 Add `MacroStorage.copyOf(m, id, name)` (decode of encode with new id, name, `enabled = false`) and `MacroRepository.duplicate(id): Macro` (synchronized, `UUID.randomUUID()`, `copyName` over current names, insert at original index + 1, `commit`) in `engine/Storage.kt`. Test in `engine/StorageTest.kt`: copy of an enabled macro is off, new id, same type ids and configs, distinct item instances, placed right after the original, order kept after reloading a new `MacroRepository`; two duplicates give "(copy)" and "(copy 2)"; an unknown-type macro copies with its error and stays off.

## Phase 2: User Story 1 - Duplicate a macro (P1)

**Independent test**: tap Duplicate, see the copy below, off, with the snackbar; restart, it is still there.

- [ ] T003 [US1] Add `snackbarHost: @Composable () -> Unit = {}` to `ObjectScreen` in `ui/Screens.kt`, passed to `Scaffold`.
- [ ] T004 [US1] Add `onDuplicate: () -> Unit` to `MacroRow` (after `onOpen`) with the wide layout: `AppIconButton(Icons.Filled.ContentCopy, "Duplicate macro $name")` before Delete, in `ui/MacroRow.kt`. Update the positional calls in `ui/MacroRowTest.kt` and `ui/HomeTest.kt` (`rows()`), and add a test that the Duplicate button calls back and has a 48 dp target.
- [ ] T005 [US1] In `MacrosTab` (`MainActivity.kt`): `SnackbarHostState` + `rememberCoroutineScope`, pass `SnackbarHost` to `ObjectScreen`, wire `onDuplicate = runCatching { app.repo.duplicate(m.id) }` then show "Duplicated <name>" or "Could not duplicate <name>".

## Phase 3: User Story 2 - Row actions fit the window (P1)

**Independent test**: at 411 dp a row shows switch + More options; at 700 dp switch + Duplicate + Delete.

- [ ] T006 [US2] In `ui/MacroRow.kt`, add `private const val COMPACT_WIDTH_DP = 600`; when `LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP`, replace the two buttons with `AppIconButton(Icons.Filled.MoreVert, "More options for macro $name")` in a `Box` anchoring a `DropdownMenu` with "Duplicate" then "Delete" (each closes the menu, then calls back). Switch stays inline.
- [ ] T007 [US2] In `ui/MacroRowTest.kt`, set the class to `qualifiers = "w700dp-h891dp"` (existing tests keep inline buttons) and add tests with `@Config(qualifiers = "w411dp-h891dp")`: no inline Duplicate/Delete, "More options for macro Night mode" is 48 dp, menu shows "Duplicate" and "Delete" and each calls its callback; at 700 dp no More options button.
- [ ] T008 [P] [US2] Update `docs/ui-guide.md`: macro row actions (Duplicate, Delete inline at 600 dp and wider, else a More options menu), the overflow menu as the allowed exception to "No plain drop-down menus" (actions, not option sets), and snackbars for list confirmations via `ObjectScreen(snackbarHost = ...)`.

## Phase 4: Checks

- [ ] T009 Run `./gradlew test assembleDebug`. Verify both pass.
- [ ] T010 Owner, on the Pixel 8 Pro: portrait (menu) and landscape (inline), light and dark: duplicate an enabled macro (copy below, off, snackbar), duplicate again ("(copy 2)"), edit the copy and check the original, force-stop and reopen (order kept), TalkBack labels. Note results here.

## Dependencies

T001 -> T002 -> T005. T003, T004 before T005. T004 -> T006 -> T007 (same file). T008 any time. T009 after all code tasks; T010 last. MVP: Phases 1-2 (wide layout only); Phase 3 is needed before release since phones are Compact.
