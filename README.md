# Wonder Launcher — DEV BUILD V4

Wonder Launcher is an independent Android home-screen replacement with an iOS-inspired layout. V4 focuses on fixing V3's oversized empty layout, reducing the repetitive glass-card look, and improving the Settings and personalization experience.

**Target devices:** Hisense U70 (Android 8.1) and Stylo Aurora (Android 14)  
**Application ID:** `com.wonder.launcher`  
**Version:** `4.0.0-dev.4`  
**Minimum Android:** 8.0 (API 26)  
**Distribution:** One debug APK for both devices, published through GitHub Releases.

## DEV BUILD V4 changes

### Home screen
- Tighter top spacing and a more compact clock/date header.
- Smaller clock and calendar glance cards to give the app grid more room.
- Centered black Dynamic-Island-inspired launcher pill.
- Four-column home grid with up to 24 installed apps instead of V3's 16-app limit.
- Smaller, more consistent app icon sizing and spacing.
- Wallpaper-first background with a subtle theme-aware scrim.
- Bottom search capsule and floating four-app dock.
- Existing Android widgets remain supported.

### Personalization
- System default, dark and light appearance modes.
- Clear, regular and tinted glass material styles.
- Long-press an app icon to rename its home-screen label.
- Reset a customized app label from the same dialog.
- Settings redesigned as compact icon-led rows instead of oversized repeated cards.

### Launcher features retained
- Searchable App Library.
- Real installed app icons and app launching.
- Android AppWidgetHost support for real third-party widgets.
- Control Centre-style brightness and media volume controls.
- Wi-Fi, Bluetooth, airplane mode and battery shortcuts to Android settings.
- Wallpaper picker and default-launcher shortcut.

## Notes taken from Launcher OS on Google Play

The reference listing describes an App Library, dark/light mode, OS-style folders, weather/suggestion widgets, custom app icons and names, unread notification badges, Control Centre and Assistive Touch. V4 uses the useful product ideas as a feature checklist, without copying the other app's code or assets.

Reference: [Launcher OS on Google Play](https://play.google.com/store/apps/details?id=com.ioslauncher.launcherios)

V4 currently implements the App Library, dark/light appearance, existing Android widget hosting, Control Centre-style settings and custom app labels. Custom icon image selection, draggable folder creation, live weather/suggestions, unread notification badges and Assistive Touch are not yet implemented.

## Design principles

- Keep the wallpaper visible as the primary background.
- Avoid stacking large glass panels when a compact row or transparent surface is enough.
- Keep the app grid visually consistent and use native installed app icons.
- Reserve stronger glass effects for floating controls, search, widgets and the dock.
- Keep settings compact, grouped and easy to scan.
- Make the app library a separate searchable destination.

## Platform limitations

- Android 8.1 does not provide Android 12+ `RenderEffect`; the shared compatible glass treatment uses translucent gradients and highlights, not true live optical refraction.
- The Dynamic-Island-inspired pill is a launcher element, not a system-wide live activity surface.
- Android owns the actual lock screen, status bar and system notification shade.
- Wi-Fi and Bluetooth shortcuts open Android settings rather than silently toggling restricted system radios.
- Brightness changes require the user to grant Modify system settings access.
- Custom app labels are saved locally in launcher preferences.
- The APK is a debug build, not a Play Store production-signed release.

## Build locally

Requires JDK 17 and Gradle 8.7.

```bash
gradle --no-daemon clean assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Automatic APK releases

Every push to `main`, every `v*` tag, and manual workflow dispatch runs the Android build. A successful workflow uploads the APK as an Actions artifact and attaches it to a GitHub Release.

- **Repository:** https://github.com/tuckerlowson-del/Wonder-Launcher
- **Actions:** https://github.com/tuckerlowson-del/Wonder-Launcher/actions
- **Releases:** https://github.com/tuckerlowson-del/Wonder-Launcher/releases

## Install

1. Download `Wonder-Launcher-DEV-BUILD-V4.apk` from the latest successful release.
2. Install the APK on either supported Android device.
3. Press Home and select **Wonder Launcher** as the default Home app.
4. Open Settings to choose system, dark or light appearance and glass style.
5. Long-press a home-screen app icon to customize its displayed name.
6. Use **+** in the Widgets area to open Android's widget picker.

## Project structure

- `app/src/main/java/com/wonder/launcher/MainActivity.java` — home screen, App Library, Control Centre, settings and widget host.
- `app/src/main/AndroidManifest.xml` — launcher registration and permissions.
- `app/build.gradle` — Android build and version configuration.
- `.github/workflows/android-release.yml` — automated APK build and release.

## License

No license has been selected yet.
