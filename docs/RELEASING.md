# Releasing

## Signing key

- Release APKs are signed with the project key. The keystore is never committed (`*.jks`, `*.keystore` are in `.gitignore`).
- Store the keystore and its passwords in a password manager, plus one offline backup (encrypted USB or printed). Losing the key blocks updates for every existing install.
- `app/build.gradle.kts` reads four environment variables; `assembleRelease` fails if any is missing:
  `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
- Future CI: store the same four names as GitHub Actions secrets (keystore as base64 in a file written at build time).

## Build and checksum

```bash
./gradlew test assembleRelease
cd app/build/outputs/apk/release
shasum -a 256 app-release.apk   # paste into the release notes
```

Users verify a download with `shasum -a 256 <file>`.

## Exported components

Verify with `adb shell dumpsys package io.github.dodotechhub.androidscheduler` (check merged library components too).

| Component | Why exported |
|---|---|
| `.MainActivity` | Launcher entry point |

`.BootReceiver` is `exported="false"`; the system still delivers `BOOT_COMPLETED`. If a device does not deliver it, set it exported, keep the action check, and add it here and to `SecurityRulesTest`.

## App icon

`docs/icon.svg` is the master; `app/src/main/res/drawable/ic_launcher_foreground.xml` and `ic_notification.xml` follow it, so edit all three together. Re-export the PNG for release pages and stores (macOS):

```bash
qlmanage -t -s 512 -o docs docs/icon.svg && mv docs/icon.svg.png docs/icon-512.png
```
