# Wonder Launcher — DEV BUILD V3

Wonder Launcher is an independent Android home-screen replacement built around an iPhone-inspired layout and a restrained Liquid Glass visual direction. It is not Apple's software and does not replace Android's system-owned lock screen or notification shade.

**Target devices:** Hisense U70 (Android 8.1) and Stylo Aurora (Android 14)  
**Application ID:** `com.wonder.launcher`  
**Version:** `3.0.0-dev.3`  
**Minimum Android:** 8.0 (API 26)  
**Distribution:** One debug APK for both devices, published through GitHub Releases.

## DEV BUILD V3 visual rebuild

V3 changes the home-screen composition rather than simply adding more translucent cards:

- Compact clock and date header.
- Centered Dynamic-Island-inspired pill.
- Two compact glanceable clock and calendar cards.
- Four-column app grid with up to 16 favourite apps, real installed app icons and labels.
- Rounded icon masks, consistent spacing and a wallpaper-first layout.
- Bottom search capsule that opens the searchable App Library.
- Floating translucent four-app dock.
- Clear, regular and tinted glass appearance settings.
- Cleaner Settings page and updated V3 branding.

## Retained Android features

- Search and launch installed apps from the App Library.
- Host real Android widgets through `AppWidgetHost`; add them through the Android widget picker and long-press a widget to remove it.
- Control Centre-style panel with media volume and screen brightness controls.
- Brightness changes require the user to grant Modify system settings access.
- Wi-Fi, Bluetooth, airplane mode and battery shortcuts open the appropriate Android settings screens.
- Wallpaper picker shortcut.
- Set Wonder Launcher as the default Home app.

## Design research

V3's layout draws on Apple's published iOS 26 design principles and studies how other Android launchers organize their interfaces. The goal is to reproduce the visual hierarchy and interaction patterns, not to copy proprietary code or assets.

- [Apple — iOS 26 and Liquid Glass](https://www.apple.com/newsroom/2025/06/apple-elevates-the-iphone-experience-with-ios-26/)
- [Apple — Liquid Glass design introduction](https://www.apple.com/newsroom/2025/06/apple-introduces-a-delightful-and-elegant-new-software-design/)
- [Apple Human Interface Guidelines — Materials](https://developer.apple.com/design/human-interface-guidelines/materials)
- [Apple Human Interface Guidelines — App icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)
- [Apple Human Interface Guidelines — Widgets](https://developer.apple.com/design/human-interface-guidelines/widgets)
- [Cristal: Liquid Glass OS](https://play.google.com/store/apps/details?id=com.repotools.cristal)
- [Glass OS](https://glass-os.app/touchscreen)
- [Liquid Glass Launcher OS 27](https://play.google.com/store/apps/details?id=launcher.os27.liquid.glass)
- [Niagara Launcher](https://play.google.com/store/apps/details?id=bitpit.launcher)

### Design principles applied

- Use the wallpaper as the main visual canvas.
- Keep app icons in a consistent grid and use labels sparingly.
- Reserve translucent material for floating controls, search, widgets and the dock.
- Use layered highlights, rounded geometry and adaptive opacity while protecting text contrast.
- Keep the App Library searchable and separate from the primary home screen.
- Keep widgets glanceable and let Android's real widget providers supply their content.

## Platform and visual limitations

- Android 8.1 does not provide the Android 12+ `RenderEffect` API. The compatible glass treatment therefore uses translucent gradients and highlights rather than claiming true live optical refraction.
- Android 14 can support more advanced rendering APIs, but V3 currently uses the shared compatible material treatment on both devices.
- The Dynamic-Island-inspired pill is currently a launcher element, not a system-wide live activity surface.
- The real Android lock screen and notification shade remain controlled by Android.
- The Control Centre's Wi-Fi and Bluetooth tiles open system settings; they do not silently toggle restricted system radios.
- Brightness control requires the user to grant special Modify system settings access.
- App drag-and-drop, editable folders, notification mirroring, live media activities, and a replacement lock screen are not implemented in V3.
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

1. Download `Wonder-Launcher-DEV-BUILD-V3.apk` from the latest successful release.
2. Install the APK on either supported Android device.
3. Press Home and select **Wonder Launcher** as the default Home app.
4. Open Wonder Launcher Settings to choose a glass style and configure the launcher.
5. Use **+ Add** in the Widgets area to open Android's widget picker.

## Project structure

- `app/src/main/java/com/wonder/launcher/MainActivity.java` — home screen, App Library, Control Centre, settings and widget host.
- `app/src/main/AndroidManifest.xml` — launcher registration and permissions.
- `app/build.gradle` — Android build and version configuration.
- `.github/workflows/android-release.yml` — automated APK build and release.

## License

No license has been selected yet.
