# FELIX Gaming Toolkit V3

Android companion app for device monitoring and manual sensitivity-profile generation.

## Build
1. Open this folder in Android Studio (Giraffe or newer; Android Studio with Android Gradle Plugin 8.7.3 support recommended).
2. Allow Gradle sync and install the requested Android SDK Platform 35 and Build Tools.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Android Studio will place the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Features
- Device RAM and toolkit process memory monitor.
- Device thermal status where supported by Android.
- Display refresh-rate display.
- Toolkit UI frame-rate estimate.
- Gyroscope sensor readout.
- Generic manual sensitivity-profile generator.
- Local profile saving and sharing.

## Accuracy and limitations
The FPS value measures this app's own rendered frames, not another game's FPS. Android does not expose a universal API for reading the live FPS of arbitrary games. Sensitivity numbers are generic starting estimates, not official game-specific values. Enter them manually in the game's settings and tune them in training mode. This app does not inject code into games, alter game memory, bypass anti-cheat, or unlock paid content.
