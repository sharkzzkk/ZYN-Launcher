<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_foreground.png" width="132" height="132" alt="ZYN Launcher icon">
</p>

<h1 align="center">ZYN Launcher</h1>

<p align="center">
  <strong>Liquid Glass. Your home, your way.</strong><br>
  An iOS-inspired Android launcher with translucent glass, widgets, an app library and deep customization.
</p>

<p align="center">
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases/latest/download/ZYN-Launcher.apk"><b>⬇️ Download APK</b></a>
  ·
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/releases"><b>Releases</b></a>
  ·
  <a href="https://github.com/sharkzzkk/ZYN-Launcher/actions"><b>Builds</b></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> ·
  <a href="#features">Features</a> ·
  <a href="#first-run">First run</a> ·
  <a href="#faq">FAQ</a> ·
  <a href="docs/DEVELOPMENT.md">Development</a> ·
  <a href="README.md">Português</a>
</p>

| Home screen | Today widgets | App Library |
| :---: | :---: | :---: |
| ![ZYN home screen](etc/01-home-screen.png) | ![Today page with widgets](etc/05-today-widgets.png) | ![App Library](etc/06-app-library.png) |
| **Folders** | **Widget gallery** | **Liquid Glass** |
| ![Open folder](etc/02-folder.png) | ![Widget gallery](etc/12-widget-gallery.png) | ![Glass settings](etc/20-glass-settings.png) |

> Real app captures from a POCO X5. Browse the [full screenshot gallery](etc/README.md) for search, menus, widgets, settings and page transitions.

---

## Installation

1. Download the [latest APK](https://github.com/sharkzzkk/ZYN-Launcher/releases/latest/download/ZYN-Launcher.apk).
2. Open the file and allow installation from your browser or file manager if Android asks.
3. Press **Home** and select **ZYN Launcher** as your home app.

Requires **Android 12 or newer**. Application ID: `com.zyn.launcher`.

The APK is published on [GitHub Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases). The direct link above becomes available after the first successful release. Test builds and reports are available in [Actions](https://github.com/sharkzzkk/ZYN-Launcher/actions).

## Features

### A home screen that feels like yours

- **Liquid Glass:** translucent surfaces, soft contours, blur and appearance controls that work with your wallpaper.
- **Grid and pages:** arrange icons, change grid size, move apps between pages and keep favorites in the dock.
- **Folders and menus:** group apps and use contextual actions.
- **Icons and labels:** customize icon style, tint, displayed names and hidden apps.
- **Transitions:** choose among five page effects: default, rotation, flip, zoom and alpha.

### Widgets, Today and Library

- **Android widgets:** add widgets from installed apps and position them through the gallery.
- **Built-in widgets:** clock, calendar, photos and weather.
- **Smart Stacks:** group widgets in one space and switch between them.
- **Today:** keep a separate widget page; hiding it preserves its saved content.
- **App Library:** browse apps by category, search and open the full list.

### Island, keyboard and wallpaper

- **Island:** an optional capsule for compatible media sessions and playback controls, with a charging indicator. Android accessibility/overlay and notification access are explained in the app.
- **ZYN Keyboard:** a dedicated keyboard with local learning. AI suggestions are optional and only make a request when you tap the suggestion button.
- **GIF wallpaper:** select a GIF and apply it as an Android live wallpaper.
- **Gestures:** assign actions to swipes, double-tapping empty space and repeated Home presses.

### Weather and customization

- **Weather:** search for a city or choose approximate location for forecasts through Open-Meteo. No account or API key is required.
- **Language:** change the app language independently from the device language.
- **Layout:** export and import settings to move a layout between installations.

## First run

Complete the welcome flow and select ZYN as your default launcher. Long-press an empty area of the home screen to enter edit mode and arrange pages, icons and widgets.

Some features are optional and require Android special access:

| Feature | Access | Purpose |
| --- | --- | --- |
| Wallpaper blur | All files access where needed on Android 13+ | Read the wallpaper bitmap for the glass effect. Without it, ZYN uses a translucent surface. |
| Weather by location | Approximate location | Request a forecast for the chosen position. You can select a city manually instead. |
| Calendar | Calendar read access | Show upcoming events in widgets, only when you choose to use that content. |
| Island | Accessibility/overlay service and notification access | Display the capsule and read compatible media-session controls. |
| Keyboard | Enable ZYN IME in Android settings | Use the built-in keyboard. Android controls input-method switching. |
| GIF wallpaper | File/GIF picker and Android confirmation | Select the GIF and confirm it as a live wallpaper. |

Android grants these permissions. ZYN cannot silently enable them.

## Privacy

The project does not include ad SDKs, analytics, trackers, Firebase, Google Play Services or third-party crash reporters. Launcher layout and preferences stay on the device.

Network requests occur when you use features that need them:

- **Weather:** city searches and forecast coordinates are sent to Open-Meteo.
- **Web search:** opens the chosen provider in an external app.
- **Keyboard AI suggestions:** off by default. Typing never sends a request. After configuring an HTTPS endpoint, saving a key and accepting the host-specific consent, tapping the suggestion button sends up to the last 160 characters in the current field to the selected provider for up to three suggestions. The provider handles that text under its own terms and may apply limits or charges. Avoid passwords and sensitive information. Private fields do not trigger the request.
- **Island:** uses Android-granted access to query compatible media sessions and controls; it is not a cloud-sync service.

The keyboard API key is encrypted on-device with Android Keystore and excluded from Android backups. See [Development](docs/DEVELOPMENT.md) for technical notes.

## FAQ

**Does ZYN replace the manufacturer's launcher?**

Yes. Press Home after installation and choose ZYN as the home app. You can switch back from Android's default-app settings.

**Why is wallpaper blur unavailable?**

On Android 13+, reading the wallpaper bitmap may require the special access described in Settings. Without it, ZYN uses a translucent surface instead of reading your files.

**Island does not appear.**

Check that it is enabled and that accessibility/overlay and notification access have been granted. Some manufacturers add their own battery and startup restrictions.

**Are AI suggestions sent while I type?**

No. A request is made only when you tap the suggestion button, after configuring a provider and accepting the disclosure. Up to 160 characters from the current field may be sent to the selected endpoint.

**Why won't the APK update an existing installation?**

Android accepts an update only when it is signed by the same key as the installed app. Future releases from this repository use a persistent key configured in GitHub Actions. If an older installation was signed with a different key, the first switch may require backing up its data and uninstalling the old build before installing the new one.

**The download link returns 404.**

The release may not exist yet or the workflow may still be running. Check [Actions](https://github.com/sharkzzkk/ZYN-Launcher/actions) and [Releases](https://github.com/sharkzzkk/ZYN-Launcher/releases). See [Releasing](docs/RELEASING.md) for the process.

## Build from source

Requirements: JDK 17 and Android SDK Platform 37. For a development build:

```bash
./gradlew :app:assembleDebug
```

Run unit tests and build the debug APK:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

For a release APK signed with the persistent key, use the setup helper:

```bash
bash scripts/setup.sh
```

The script can run in Termux from the extracted project folder. It syncs the project into `~/ZYN-Launcher-repo` (or `ZYN_REPO_DIR`), creates the key only on the first run, configures GitHub secrets, asks before pushing project files and dispatches the Release workflow. The private key and passwords remain outside the repository. Read [docs/RELEASING.md](docs/RELEASING.md) before publishing.

## Project layout

| Path | Contents |
| --- | --- |
| `app/src/main/java/com/zyn/launcher/` | Kotlin launcher and Android services |
| `app/src/main/java/com/zyn/launcher/ui/` | Compose UI: Home, widgets, Library, menus, glass and settings |
| `app/src/main/java/com/zyn/launcher/data/` | Models, persistence, layout, app library, weather and calendar data |
| `app/src/main/java/com/zyn/launcher/island/` | Island runtime, window, media and controls |
| `app/src/main/java/com/zyn/launcher/keyboard/` | Input method and optional AI suggestions |
| `app/src/main/res/` | Android resources, strings, themes and service declarations |
| `etc/` | Screenshots and transition demos |
| `scripts/` | Setup and publishing automation |
| `.github/workflows/` | CI and GitHub Releases |

## Credits and license

ZYN Launcher is free software under **GPL-3.0-or-later**. See [LICENSE](LICENSE) for the complete terms.

Bug reports, suggestions, translations and pull requests are welcome. Keep code comments and identifiers in English, place UI text in `res/values/strings.xml`, and preserve the project's privacy principles.
