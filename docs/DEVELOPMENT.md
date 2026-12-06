# Developing ZYN Launcher

This guide covers the Android project, local builds, release signing and GitHub Actions. The user-facing overview and installation steps are in the [Portuguese README](../README.md) and [English README](../README.en.md).

## Project overview

ZYN Launcher is a single-module Android application written in Kotlin and Jetpack Compose.

- MainActivity is the Android HOME activity and coordinates the launcher surface.
- SettingsActivity hosts the settings experience.
- LauncherViewModel exposes launcher state to Compose.
- data/ contains app discovery, layout models, persistence, widgets and weather data.
- settings/ contains persisted preferences and migration logic.
- ui/home/, ui/menu/ and ui/settings/ contain the main Compose surfaces.
- ui/glass/, ui/shape/, ui/icon/ and ui/theme/ contain shared visual primitives.
- island/ implements the optional media capsule and its system-bound services.
- keyboard/ contains the optional input method.

The project is not an AOSP Launcher3 fork.

## Requirements

- JDK 17
- Android SDK with platform 37 and the build tools required by Android Gradle Plugin
- Android Studio is optional; the Gradle wrapper is included

The Gradle plugin and Kotlin versions are pinned in the root build.gradle.kts. Use the wrapper rather than a globally installed Gradle.

## Build and test

Run commands from the repository root:

~~~bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
~~~

Install a debug build on a connected device:

~~~bash
./gradlew :app:installDebug
~~~

A release build is minified and must be signed with the persistent project key. Do not distribute a debug-signed release APK.

## Release signing — one-time setup

The release workflow refuses to build or publish unless all four signing secrets exist. This prevents disposable GitHub-hosted runner debug keys from producing APKs that Android cannot install as updates.

From a checkout of this repository, run:

~~~bash
gh auth login -s repo
bash scripts/setup-release-signing.sh
~~~

The script:

1. Generates a permanent JKS keystore and a random password pair.
2. Verifies the alias and keystore.
3. Registers these GitHub Actions secrets in sharkzzkk/ZYN-Launcher:
   - ZYN_KEYSTORE_BASE64
   - ZYN_KEYSTORE_PASSWORD
   - ZYN_KEY_ALIAS
   - ZYN_KEY_PASSWORD
4. Saves a private backup under ~/ZYN-Launcher-signing-backup.

The script deliberately refuses to overwrite any existing signing secret or local keystore. If a key already exists, keep using that exact key; do not generate a replacement.

**Back up the entire signing folder in two secure locations.** Never commit the JKS file or credentials. Losing the key prevents future in-place updates for installations signed with it.

## Importing the supplied source archive

After cloning the repository and configuring signing, import the project ZIP:

~~~bash
bash scripts/import-source-archive.sh /path/to/ZYN-Launcher-GIF-wallpaper.zip
~~~

The script checks that all four secrets are present, copies the Android project, removes local build/IDE state and keystore files, preserves the reviewed documentation and release workflow, then commits and pushes the source to main.

## How releases work

The Release workflow runs when app/build.gradle.kts or the release workflow changes on main, or when started manually from **Actions → Release → Run workflow**.

It reads versionName and versionCode, restores the persistent keystore outside the checkout, verifies its alias, runs unit tests and assembleRelease, verifies the APK signature, calculates SHA-256, and publishes the versioned APK to a GitHub Release.

To publish a new version, increment both values in app/build.gradle.kts:

~~~kotlin
versionCode = 4
versionName = "0.4.0"
~~~

Use a strictly increasing versionCode. Keep the same keystore and alias for every release. The workflow never falls back to a temporary signing key.

## CI

The CI workflow builds the debug APK, runs JVM unit tests and Android lint on pushes and pull requests. Release signing secrets are not needed for debug CI.

## Repository rules

- Keep code, comments, KDoc and identifiers in English.
- Keep user-facing strings in Android string resources and provide translations consistently.
- Do not add ads, analytics, trackers, crash reporters, Firebase or Google Play Services.
- Every permission must support a documented feature and be explained in the manifest.
- Do not add non-functional controls or claim device validation from a successful compile alone.
- Never clear launcher data, uninstall the app or reset the default HOME app on a user's device without explicit approval.

See AGENTS.md for the complete engineering and validation rules.
