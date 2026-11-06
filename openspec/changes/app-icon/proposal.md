# Proposal

## Why

The app has no icon of its own: the launcher shows the default Android icon and the engine notification borrows the stock `android.R.drawable.ic_popup_reminder`. Users who sideload the APK cannot pick the app out on the home screen or in the status bar, and the GitHub page has no logo. A whip-and-alarm-clock mark is now drawn (`docs/icon.svg`) and needs to be applied everywhere the app shows itself.

## What Changes

- Add an adaptive launcher icon: off-white whip whose lash loops into an alarm clock with legs, bells and a gear, on a `#1A1A1A` background. The vector source is `docs/icon.svg`, with no preview guides (the red dotted safe-zone circle was a preview aid only).
- Add a monochrome layer so Android 13+ themed icons tint the mark like other apps.
- Replace the stock notification small icon with a white silhouette of the same mark.
- Show the logo at the top of `README.md`.
- Commit a 512x512 PNG export for GitHub Releases and third-party store metadata (for example Obtainium).

## Capabilities

### New Capabilities
- `app-branding`: how the app identifies itself visually: launcher icon (adaptive and themed), status-bar notification icon, and the repo logo assets.

### Modified Capabilities
_None._ The engine notification keeps its content and behavior from `background-execution`; only its small icon changes, which `app-branding` owns.

## Impact

- New resources: `res/drawable/ic_launcher_foreground.xml` (also used as the monochrome layer), `res/drawable/ic_notification.xml`, `res/mipmap-anydpi/ic_launcher.xml`, `res/values/ic_launcher_background.xml`.
- `AndroidManifest.xml`: `android:icon`.
- `EngineService.kt`: `setSmallIcon` points to `R.drawable.ic_notification`.
- New repo assets: `docs/icon.svg`, `docs/icon-512.png`; `README.md` header.
- No new permissions, components or dependencies. targetSdk stays 28.
