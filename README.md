<p align="center"><img src="docs/icon.svg" width="96" alt="Scheduler logo"></p>

# Android Scheduler

Open-source Android automation app (triggers -> actions -> constraints), similar to MacroDroid. Sideloaded APK, not on Google Play.

## Build

Needs JDK 17+ and the Android SDK (`ANDROID_HOME` or `local.properties` with `sdk.dir`).

```bash
./gradlew test assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install (sideload)

Download the APK from [Releases](https://github.com/Dodo-Tech-Hub/android-scheduler/releases) and open it on the phone, or install a local build:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Release APKs are signed with this certificate (SHA-256). Every release uses it; do not install an APK whose certificate differs:

```
2C:E3:CD:3D:EF:FD:67:34:F2:20:D0:56:3D:E3:9F:28:CA:FC:14:56:AE:1C:BA:D8:BA:BE:C3:13:BC:23:E6:EA
```

Check with `apksigner verify --print-certs <file>.apk`, or with the AppVerifier app on the phone. A debug build has a different signature, so uninstall it before installing a release APK (and the other way round).

Android shows a "built for older Android" warning because targetSdk is 28 on purpose (keeps legacy APIs such as `WifiManager.setWifiEnabled`).

Android 13+: before enabling Accessibility or Notification Listener access, open App info -> menu -> Allow restricted settings.
For reliable triggers, turn off battery optimization for the app.
