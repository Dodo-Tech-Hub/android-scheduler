<p align="center"><img src="docs/icon.svg" width="96" alt="Android Scheduler logo"></p>

# Android Scheduler

Open-source Android automation app (triggers -> actions -> constraints), similar to MacroDroid. Sideloaded APK, not on Google Play.

## Build

Needs JDK 17+ and the Android SDK (`ANDROID_HOME` or `local.properties` with `sdk.dir`).

```bash
./gradlew test assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install (sideload)

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Android shows a "built for older Android" warning because targetSdk is 28 on purpose (keeps legacy APIs such as `WifiManager.setWifiEnabled`).

Android 13+: before enabling Accessibility or Notification Listener access, open App info -> menu -> Allow restricted settings.
For reliable triggers, turn off battery optimization for the app.
