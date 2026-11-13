# Implementation Plan: Main Screen Tabs

**Branch**: `009-main-screen-tabs` | **Date**: 2026-11-06 | **Spec**: [spec.md](spec.md)

## Context

- `MainActivity.Screen()` is one `ObjectScreen("Macros")` holding the notices, macro rows, nine debug buttons and the log (polled once a second). `Root` switches between the list, the macro screen and item screens through `EditorViewModel.stack`.
- `ObjectScreen` wraps a `Scaffold` with a top bar and a `LazyColumn`; it has no bottom bar or floating button slot.
- Debug types (`debug.timer`, `debug.noop`, `debug.wifi_spike`) are registered only on debuggable builds and used by nothing else. See spec.md for scope.

## Goals / Non-Goals

**Goals:**
- Two root screens that share a bottom bar, with the tab kept across rotation.
- Delete the debug code, not just hide it.

**Non-Goals:**
- A navigation library, log filtering or clearing, tablet layouts.

## Decisions

**1. Tab is state in `EditorViewModel`, next to the screen stack.** Add `Tab { Macros, Logs }` and `var tab`; `Dest.Macros` renders whichever tab is selected. Why: the view model already survives rotation and owns navigation; no `navigation-compose`. Alternative: a second `NavHost`. Rejected for two tabs.

**2. `ObjectScreen` gets `bottomBar` and `floatingActionButton` slots** (both default to nothing), passed straight to `Scaffold`. Why: Scaffold already insets content for both, so the list's own padding only needs extra bottom space for the button. Alternative: a new scaffold composable for the home. Rejected: two params are smaller than a second component.

**3. Bottom bar is Material 3 `NavigationBar` with two `NavigationBarItem`s**, each with an icon and a label, using core icons only (no `material-icons-extended` dependency). Macros uses `Icons.Filled.Menu` and Logs uses `Icons.Filled.Info`; if either is missing or reads badly on the Pixel, swap for another core icon and record the choice in `docs/ui-guide.md`.

**4. Floating button is `FloatingActionButton` (round) with `Icons.Filled.Add` and content description "New macro"**, shown only on the Macros tab. The list adds about 88 dp bottom content padding so the last row clears it. The shape is the Material 3 default; the 56 dp size meets the 48 dp touch rule.

**5. Logs screen is its own composable** (`LogScreen(entries)`), fed by the existing `RunLog.entries`, newest first. The once-a-second poll stays (the log is not observable) but moves into the Logs tab only, so the Macros tab no longer recomposes every second. Outcome wording lives in one function mapping `Outcome` to "Ran", "Skipped: a condition was not met", "Action failed"; a reason is appended after a colon when present. Alternative: make `RunLog` expose a `StateFlow`. Cleaner but touches the engine for a one-second poll; left as a later change.

**6. Debug removal is a deletion.** Delete `DebugTypes.kt`, the `registerDebugTypes` call and its now-unused `FLAG_DEBUGGABLE` check in `App.kt`, and the nine buttons in `MainActivity`. Existing macros that used a debug type load as unknown, off, and removable (already covered by `macro-editor`). Alternative: keep the types behind a hidden developer screen. Rejected: nothing needs them now, and a spec rule says none ship.

**7. Back behavior.** Back on either home tab exits the app (the default). Only the macro and item screens intercept Back, as today.

## Security

- Entry points: none added. No exported component, intent filter or deep link. Removing the debug types also removes debug-only run-log writes.
- Permissions and special access: none added or removed.
- Data stored or logged: unchanged format. The Logs tab only displays existing entries, which by `app-security` hold no event content; the outcome wording is fixed text plus the already-recorded reason.

## Risks / Trade-offs

- [Floating button covers the last row] → bottom content padding; a Robolectric test scrolls to the end and taps the last row's switch.
- [Core icons may look generic for tabs] → acceptable; revisit if an extended icon set is added later.
- [One-second poll on the Logs tab] → same cost as today and only while the tab shows.
- [Dev devices with debug macros see "unknown type"] → removable in the editor; no data loss path.
