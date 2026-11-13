# Tasks: Item Screen Confirm Button

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Item screen button

- [x] 1.1 In `ItemScreen`, pass `actions = { AppIconButton(Icons.Filled.Check, "Done", onBack) }` to `ObjectScreen`. Verify a Compose UI test in `MacroScreenTest`: the node with content description "Done" exists on an item screen and a click calls the back callback once; it is also present for an item whose type has no editor.
- [x] 1.2 Update `docs/ui-guide.md` (item screens: check button at top right, spoken "Done", does what back does). Verify the guide matches the code.

## 2. Checks

- [x] 2.1 Run `./gradlew testDebugUnitTest assembleDebug` and check spec consistency. Verify both pass.
- [ ] 2.2 Pixel: open a trigger and an action, change a setting, tap the check: the macro screen shows the change; the Save button is still needed to store it. Check light and dark theme. Note results here. TalkBack ("Done") is deferred until the phone is at hand.
