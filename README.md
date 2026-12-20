# Wonder Launcher — DEV BUILD V2

An Android home launcher inspired by Apple's iOS 26 visual language, with a Liquid Glass-inspired presentation. This is an independent Android implementation, not Apple's software.

**Target devices:** Hisense U70 (Android 8.1) and Stylo Aurora (Android 14).  
**Application ID:** `com.wonder.launcher`  
**Version:** `2.0.0-dev.2`  
**Minimum Android:** 8.0 (API 26)

## DEV BUILD V2 improvements

- Wallpaper-backed home screen, with translucent glass-style functional panels and subtle highlight borders.
- iOS-inspired date and live clock header, compact Dynamic Island-inspired pill, widget cards and dock.
- Real installed app icons in favourites and the App Library.
- Searchable App Library with direct app launching.
- Native Android widget hosting through `AppWidgetHost`: add widgets from the system widget picker, display them on the home screen and remove them with a long press.
- Control Centre-style panel with working media volume and system brightness control (requires the user to grant Modify system settings access).
- Wi-Fi, Bluetooth, airplane-mode and battery shortcuts that open the relevant Android settings screens.
- Settings screen with appearance, widget, App Library, Control Centre and default-home shortcuts.
- Wallpaper picker shortcut.
- One APK for both supported devices.

## Design research and implementation decisions

The visual direction follows Apple's published iOS 26 Liquid Glass principles:

- Liquid Glass is a functional layer for controls and navigation, not a material to cover every content surface.
- Translucent controls should allow wallpaper/content to remain visible while maintaining contrast.
- Use restrained edge highlights, rounded geometry, hierarchy and simple, consistent icon presentation.
- Use stronger, more opaque material treatment where labels or controls need legibility.

Primary references:
- [Apple: Liquid Glass overview](https://developer.apple.com/documentation/technologyoverviews/liquid-glass)
- [Apple: Human Interface Guidelines — Materials](https://developer.apple.com/design/human-interface-guidelines/materials)
- [Apple: Human Interface Guidelines — App icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)
- [Apple: Human Interface Guidelines — Widgets](https://developer.apple.com/design/human-interface-guidelines/widgets)
- [Apple: Meet Liquid Glass — WWDC25](https://developer.apple.com/videos/play/wwdc2025/219/)
- [Android: AppWidgetHost](https://developer.android.com/reference/android/appwidget/AppWidgetHost)
- [Android: NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)
- [Android: Application overlay windows](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)

## Platform constraints

- Android 8.1 does not provide the Android 12+ `RenderEffect` API. V2 therefore uses wallpaper-backed translucency and layered highlights as a compatible fallback rather than pretending to provide system-level live backdrop refraction.
- The V2 Dynamic Island-inspired pill is a launcher UI element; it is not yet a system-wide live notification surface.
- Android protects the actual lock screen and system notification shade. A normal launcher cannot replace these system-owned surfaces.
- The brightness slider requires the user to grant Modify system settings access. Android may open the special-access settings page.
- Wi-Fi and Bluetooth shortcuts open Android's settings panels; they do not silently toggle restricted system radios.
- Real Android home-screen widgets are hosted through the platform widget APIs. Widget availability and layout depend on each installed widget provider and device.
- Full system-wide notification mirroring, media-session activities, lock-screen replacement, and an always-on overlay are not part of this V2 build yet.
- The app is currently distributed as a debug APK, not a Play Store-signed production release.

## Build locally

Requires JDK 17 and Gradle 8.7.

~~~bash
gradle --no-daemon clean assembleDebug
~~~

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Automatic APK releases

Every push to `main`, every `v*` tag, and manual workflow dispatch runs the Android build. Successful builds upload the APK as an Actions artifact and attach it to a GitHub Release.

- [Repository](https://github.com/tuckerlowson-del/Wonder-Launcher)
- [Actions](https://github.com/tuckerlowson-del/Wonder-Launcher/actions)
- [Releases](https://github.com/tuckerlowson-del/Wonder-Launcher/releases)

## Install

1. Download `Wonder-Launcher-DEV-BUILD-V2.apk` from the latest release.
2. Install it on either Android device.
3. Press Home and select **Wonder Launcher** as the default Home app.
4. Open Settings inside Wonder Launcher to configure the experience.
5. To add widgets, tap **Add widgets** and choose from the Android widget picker.

## Project structure

- `app/src/main/java/com/wonder/launcher/MainActivity.java` — launcher UI, App Library, Control Centre, settings and widget host.
- `app/src/main/AndroidManifest.xml` — launcher registration and permissions.
- `app/build.gradle` — Android build and version configuration.
- `.github/workflows/android-release.yml` — automated APK build and release.

## License

No license has been selected yet.
