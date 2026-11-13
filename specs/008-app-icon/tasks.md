# Tasks: App Icon

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## 1. Branch

- [x] 1.1 Create `feature/app-icon` from `main` and carry over only the icon files (`docs/icon.svg`, `ic_launcher_foreground.xml`, `mipmap-anydpi/ic_launcher.xml`, `ic_launcher_background.xml`, manifest `android:icon`) and this change folder, leaving the `009-main-screen-tabs` work out. Verify `git status` on the branch lists no `009-main-screen-tabs` files.

## 2. Launcher and themed icon

- [x] 2.1 Confirm `docs/icon.svg` and `ic_launcher_foreground.xml` hold the same paths, scale and offsets, and contain no preview guide (red dotted circle). Verify `grep -n "ff3b30\|dasharray" docs/icon.svg app/src/main/res/drawable/ic_launcher_foreground.xml` finds nothing.
- [x] 2.2 Add `<monochrome android:drawable="@drawable/ic_launcher_foreground"/>` to `mipmap-anydpi/ic_launcher.xml`. Verify `./gradlew assembleDebug` passes and `aapt2 dump badging` on the APK lists the `mipmap-anydpi` icon.

## 3. Notification icon

- [x] 3.1 Add `res/drawable/ic_notification.xml`: 24dp white vector of the mark scaled to fill the viewport, with the same path data as the master. Verify `./gradlew assembleDebug` passes.
- [x] 3.2 Point `EngineService` `setSmallIcon` to `R.drawable.ic_notification`. Verify `./gradlew testDebugUnitTest` passes.

## 4. Repository assets

- [x] 4.1 Export `docs/icon-512.png` from `docs/icon.svg` with `qlmanage -t -s 512 -o docs docs/icon.svg` and rename the output. Verify `sips -g pixelWidth -g pixelHeight docs/icon-512.png` reports 512x512 and the image shows no guide circle.
- [x] 4.2 Add the logo to the top of `README.md` (`<img src="docs/icon.svg" width="96">`) and the PNG export command to `docs/RELEASING.md`. Verify both files render in a Markdown preview with the logo visible.

## 5. Device checks (Pixel 8 Pro)

- [ ] 5.1 Install the debug APK and check: launcher icon shows with the circle mask and nothing is cut off; with themed icons on, the icon follows the theme color; the app launch splash shows the mark. Record the result in this task.
- [ ] 5.2 Enable one macro and check the status bar shows the whip-clock silhouette; if the gear blurs, simplify it in `ic_notification.xml` only and recheck. Record the result in this task.

## Workflow follow-up

- Commit on `feature/app-icon` after approval, open a PR, then verify the implementation against the spec.
