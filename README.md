# JustTime (Android App)

Minimalist native Android app (Kotlin + Jetpack Compose + AppWidget + DataStore) that tracks elapsed time from a chosen starting date and time and displays it as a live home-screen widget (`124d 08h 32m 17s`).

## Build & Install Debug APK

1. Open the `JustTime` folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync (requires internet on your machine to download AndroidX/Compose dependencies).
3. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
4. Install on your connected Android phone:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
   (Or copy `app-debug.apk` to your phone and open it to install.)

## Add Widget to Home Screen

1. Long-press an empty area on your Android home screen.
2. Tap **Widgets** -> find **JustTime**.
3. Drag the widget onto your home screen and resize as desired.
4. Tap anywhere on the widget to open the two-option popup (**Settings** / **Reset**).

## Android 1-Second Widget Refresh Limitations

- Android's native `AppWidgetProvider` `updatePeriodMillis` has a 30-minute minimum interval.
- Android's `Chronometer` widget updates every second in the launcher without wakeups, but it only supports `MM:SS` or `HH:MM:SS` (not `Xd XXh XXm XXs`).
- **How JustTime handles it:** `TimerWidgetService` runs a screen-aware coroutine loop aligned to the next exact second (`1000 - (now % 1000)` ms) using a low-priority `specialUse` foreground service. It automatically pauses updates when the screen turns off (`ACTION_SCREEN_OFF`) and resumes immediately on `ACTION_SCREEN_ON`, keeping battery impact minimal while always calculating elapsed time from `System.currentTimeMillis() - startTimestampMillis` (so reboots, app kills, and screen-off periods never cause drift).
- **OEM Note:** Some OEMs (Samsung, Xiaomi, OnePlus) aggressively kill background services. Setting JustTime's battery usage to **Unrestricted** in Android App Info ensures uninterrupted 1-second updates.
