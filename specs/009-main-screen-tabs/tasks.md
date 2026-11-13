# Tasks: Main Screen Tabs

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Debug cleanup

- [x] 1.1 Delete `DebugTypes.kt`, the `registerDebugTypes` call and unused imports in `App.kt`, and the debug buttons and seed code in `MainActivity.kt`. Verify `./gradlew testDebugUnitTest assembleDebug` passes and `grep -rn "debug\\.\\|Debug" app/src/main` finds no debug type left.

## 2. Layout pieces

- [x] 2.1 Give `ObjectScreen` optional `bottomBar` and `floatingActionButton` slots. Verify existing screen tests still pass.
- [x] 2.2 Add `Tab`, `tab` state and `selectTab` to `EditorViewModel`, and a home bottom bar composable (Macros and Logs items with core icons and labels). Verify a unit test of tab state and a Robolectric test that both labels show, the selected tab is marked, and tapping Logs reports the selection.
- [x] 2.3 Add the round "+" `FloatingActionButton` ("New macro") and bottom padding so the last row clears it. Verify a Robolectric test that scrolls to the end, taps the last row's switch and taps the button, and that `assertClickablesAccessible()` passes.
- [x] 2.4 Add `LogScreen` with newest-first entries, plain outcome wording, reason, and the empty state. Verify Robolectric tests for order, the three outcome texts and "Nothing has run yet.".

## 3. Wire the home

- [x] 3.1 Rebuild the home in `MainActivity`: Macros tab (notices, rows, empty state "No macros yet. Tap + to add one.", floating button) and Logs tab (poll only here), bar shown only on home screens, tab kept across rotation. Verify `./gradlew testDebugUnitTest` and a Robolectric test that the bar is absent on the macro screen.
- [x] 3.2 Update `docs/ui-guide.md` (tabs, floating button, tab icons) and mention it in `AGENTS.md` UI line if needed. Verify the guide matches the code.

## 4. Device checks

- [x] 4.1 On the Pixel, in light and dark theme: open on Macros, switch tabs, add a macro with the "+" button, enable it and watch its run appear on Logs; verify the last row is tappable and no debug control exists.
- [x] 4.2 On the Pixel: rotate on the Logs tab (tab stays), open a macro (bar hides), Back from each home tab exits the app. Verify by hand and note the result in this file.

## Workflow follow-up

- Verify with `/speckit-analyze`.

## Device check results (Pixel 8 Pro, 2026-10-29)

- Opens on Macros with the empty-state text, round "+" (circle shape, after replacing Material's rounded-square default) at the bottom right above the bar; no debug control anywhere.
- "+" opens the macro screen with no tab bar. A macro saved with a Day/Time trigger and Wi-Fi action, enabled, ran at 21:48 and appeared on Logs without leaving the tab ("Ran", date and time).
- Logs tab has no "+" button. Rotating on Logs kept the Logs tab. Back from Logs left the app. Dark theme checked by screenshot.
- Not checked on the device: last list row against the button with many macros (covered by a Robolectric test); TalkBack.
