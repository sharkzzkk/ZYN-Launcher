<p align="center">
  <img src="etc/01-home-screen.png" alt="ZYN Launcher home screen" width="220">
</p>

<h1 align="center">ZYN Launcher</h1>

<p align="center">
  <strong>Zero-Fee Android Launcher</strong><br>
  An iOS-inspired home screen with frosted glass, widgets and deep customization — no ads, no trackers.
</p>

<p align="center">
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases/latest"><strong>⬇️ Download the latest release</strong></a>
  ·
  <a href="docs/DEVELOPMENT.md"><strong>Development guide</strong></a>
  ·
  <a href="README.md"><strong>Português</strong></a>
</p>

<p align="center">
  <img alt="Android 12+" src="https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue">
</p>

ZYN is a free, open-source Android launcher. It combines a clean interface, frosted-glass surfaces, rounded icons and practical tools for organizing your home screen without advertising, analytics or trackers.

## Screenshots

| Home screen | Widgets | App Library |
| :---: | :---: | :---: |
| ![Home screen](etc/01-home-screen.png) | ![Widget gallery](etc/12-widget-gallery.png) | ![App Library](etc/06-app-library.png) |
| **Folders** | **Weather** | **Glass customization** |
| ![Folder](etc/02-folder.png) | ![Weather](etc/04-weather-page.png) | ![Glass settings](etc/20-glass-settings.png) |

Browse the [full screenshot and transition gallery](etc/README.md).

## Features

- Customizable home pages, grid, dock, folders, shortcuts and drag-and-drop layout.
- App Library with categories, search and quick access to installed apps.
- Clock, calendar, photo, weather and compatible third-party widgets.
- Frosted-glass surfaces, wallpaper blur, soft corners and a customizable dock.
- Custom icons, app labels and names.
- Configurable swipe, double-tap and Home-button gestures.
- Multiple page transition animations.
- Optional media Island with playback controls and charging indication.
- Privacy-first design: launcher layout and preferences stay on-device; no ads, analytics, crash reporting or Firebase.

Some features depend on Android version, user-granted permissions or third-party app/widget compatibility.

## Install

1. Open [GitHub Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases).
2. Download the APK for the version you want.
3. Open it and allow installation when Android asks.
4. Press Home and choose **ZYN Launcher**.

**Requirements:** Android 12 (API 31) or newer.

> The first APK signed with the permanent release key may require a one-time migration if you already installed a build signed with a different key. Back up your layout and important data before uninstalling an older build.

## Build

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for environment requirements, Gradle tasks, release signing and publishing.

~~~bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
~~~

## Privacy and permissions

ZYN includes no advertising SDKs, trackers, analytics, crash reporters, Firebase or Google Play Services. Permissions are tied to specific features: wallpaper access for blur, approximate location for optional weather, calendar access for calendar widgets, and optional notification/overlay access for the media Island.

Weather uses Open-Meteo. See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) and the comments in the Android manifest for technical details.

## Contributing

Bug reports, suggestions, translations and pull requests are welcome. Read [AGENTS.md](AGENTS.md) and the [development guide](docs/DEVELOPMENT.md) before changing code. Do not add advertising, analytics or tracking SDKs.

## License

ZYN Launcher is licensed under the **GNU General Public License v3.0 or later**. See [LICENSE](LICENSE).
