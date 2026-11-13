# Tasks: Add Button Icons

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Buttons

- [x] 1.1 In `TypePicker`, render the inline case as rows of two (`chunked(2)`), each button equal width with the category icon (24 dp) left of a label of up to 2 lines, min height 48 dp, a half-width cell for an odd last button, and the existing `contentDescription` and click. Leave the dropdown path unchanged. Verify `MacroScreenTest`: the "Add action Wi-Fi" button still exists and clicks; with three types the first two share a row with equal widths and the third is lower at the same width; with five types no buttons show and the dropdown does.
- [x] 1.2 Update `docs/ui-guide.md` (add buttons: category icon, two columns, up to 4 types). Verify the guide matches the code.

## 2. Checks

- [x] 2.1 Run `./gradlew testDebugUnitTest assembleDebug` and check spec consistency. Verify both pass.
- [ ] 2.2 Pixel: open a macro, check the Triggers and Actions add buttons in light and dark theme and with the largest font size: icons and colors match the item rows, two columns, labels readable. Note results here. TalkBack is deferred until the phone is at hand.
