# Wonder Launcher

An iOS-inspired Android home launcher with a Liquid Glass-inspired visual style. Built as one APK for both the Hisense U70 (Android 8.1) and Stylo Aurora (Android 14).

## Current features

- Home screen with translucent glass-style panels, a pill-style top indicator, clock/date cards and a dock.
- App Library populated from launchable apps installed on the device.
- App search and direct app launching.
- Control Centre-style panel with shortcuts to Android Wi-Fi, Bluetooth, battery and system settings.
- In-panel media volume slider and volume-key feedback while the launcher is visible.
- Android Home launcher registration so it can be selected as the default home app.
- Single APK build targeting Android 8.1 and newer.

## Build

The repository uses Android Gradle Plugin 8.6.1 and Gradle 8.7 with JDK 17.

~~~bash
gradle --no-daemon assembleDebug
~~~

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Automatic GitHub Releases

Every push to `main`, every `v*` tag, and manual workflow dispatch starts the GitHub Actions build. When the build succeeds, the APK is uploaded as a workflow artifact and attached to an automatically-created GitHub Release.

- [GitHub Actions](https://github.com/tuckerlowson-del/Wonder-Launcher/actions)
- [Releases](https://github.com/tuckerlowson-del/Wonder-Launcher/releases)

## Install and select

1. Download `app-debug.apk` from the latest GitHub Release.
2. Open it on the Android device and allow installation from the source if Android asks.
3. Press Home and select **Wonder Launcher**.
4. Choose **Always** to make it the default launcher.

## Compatibility and limitations

- Minimum Android version: 8.0 (API 26); intended for Android 8.1 and Android 14.
- This is an Android launcher, not a replacement operating system or modified iOS installation.
- Android protects the real lock screen, system notification shade, system volume overlay and some system controls. An ordinary non-rooted launcher cannot replace every protected system surface.
- The brightness control is not connected to system brightness yet; that requires additional permission and device-specific handling.
- The weather card is a placeholder and needs a weather provider.
- Favourite shortcuts open matching Android apps when installed; package availability varies by device.

## Project structure

- `app/src/main/java/com/wonder/launcher/MainActivity.java` — launcher UI and interactions.
- `app/src/main/AndroidManifest.xml` — HOME intent and app registration.
- `.github/workflows/android-release.yml` — build and release automation.

## License

No license has been selected yet.
