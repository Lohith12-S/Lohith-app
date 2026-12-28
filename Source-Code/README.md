# Source-Code/

The Android application (Kotlin + Jetpack Compose) lives here.
Open this folder in Android Studio, or build from the command line:

```powershell
cd Source-Code
.\gradlew.bat assembleDebug       # builds app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat installDebug        # installs on a connected device or emulator
```

## Project details

- App name: Home Management (Smart Home Kitchen Waste Composting Management)
- Package / application ID: `com.homemanagement.composting`
- Minimum SDK: 26 (Android 8.0), target/compile SDK: 35
- UI: Jetpack Compose + Material Design 3
- Libraries: Navigation Compose, Room, Coroutines, Flow, ViewModel, WorkManager

`local.properties` holds the local Android SDK path and is ignored by Git.
