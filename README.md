# Wallpaper Studio

[![Android](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](#tech-stack)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)](#tech-stack)
[![Tests](https://img.shields.io/badge/unit%20tests-127-brightgreen)](#tests)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**Wallpaper Studio** is an offline-first Android app for making and setting wallpapers. Recipe wallpapers are drawn on the phone itself, so they work with no internet at all. Version 1.1.0 adds an **Online** tab that browses free portrait photos from [Pexels](https://www.pexels.com/).

Package name: `com.arpit.wallpaperstudio`. Current version: 1.1.0 (versionCode 2).

## Table of contents

- [Features](#features)
- [Getting a Pexels API key](#getting-a-pexels-api-key)
- [Download](#download)
- [Requirements](#requirements)
- [Permissions](#permissions)
- [Privacy](#privacy)
- [Tech stack](#tech-stack)
- [Build from source](#build-from-source)
- [Tests](#tests)
- [Project structure](#project-structure)
- [Screenshots](#screenshots)
- [Status](#status)
- [Roadmap](#roadmap)
- [Changelog](#changelog)
- [Contributing](#contributing)
- [Security](#security)
- [License](#license)
- [Attribution](#attribution)

## Features

- **Explore**: about 30 built-in gradient wallpapers in five groups (Dark, Colourful, Nature tones, Minimal and Neon), shown as a grid with a filter row. A row of pattern starters sits above the grid.
- **Procedural styles**: six pattern styles, Mesh glow, Waves, Triangles, Stars, Bokeh and Stripes. Each one has a seed, and **Shuffle** makes a new variant with the same colours.
- **Create**: pick a style, edit two or three colours, choose from a swatch palette, adjust the hue slider, and watch a live preview. A readout shows how readable text is on the chosen colours.
- **Online (new in 1.1.0)**: a grid of free portrait photos from Pexels. Search for any word, or tap a category: Nature, Abstract, Dark, City, Space, Minimal, Animals or Architecture. Scroll down for more photos, or pull down to retry after an error.
- **Full preview**: set the wallpaper as Home, Lock or Both, save it to the Gallery, or shuffle it. The preview renders at the real screen size.
- **Online photo view (new in 1.1.0)**: the photo at screen size, with Set as Home, Set as Lock, Set as Both, Save to Gallery and a Favourite heart. The photographer's name links to their Pexels page. Wallpapers use the full-size photo, centre-cropped to the screen.
- **Save to Gallery**: saved pictures go to `Pictures/WallpaperStudio`.
- **Favourites**: recipe wallpapers are stored as the recipe (style, colours and seed). Online photos are stored as a link and a photographer name, never as the picture itself. Both kinds show in the Favourites tab. Favourites saved by 1.0.0 still load.
- **Settings**: the Pexels API key card (Save, Show/Hide, Clear), an About section, a Photos credit with a link to Pexels, and a note about saving.

Not included yet: automatic daily change of wallpaper.

## Getting a Pexels API key

The Online tab needs a free Pexels API key. The app does not ship with one, so you add your own:

1. Go to [pexels.com/api](https://www.pexels.com/api/) and sign up for a free key.
2. Open Wallpaper Studio, go to **Settings**, and paste the key into **Pexels API key**.
3. Tap **Save**. Use **Show** to check what you pasted, or **Clear** to remove it.
4. Open the **Online** tab.

Without a key, the Online tab shows a card with a button that takes you to Settings. Recipe wallpapers work without a key.

## Download

Download the latest debug APK: [apk/wallpaper-studio-v1.1.0-debug.apk](https://github.com/raja-lab500/wallpaper-studio/raw/main/apk/wallpaper-studio-v1.1.0-debug.apk). It is a debug build, so to sideload it, allow installs from unknown sources on your phone when Android asks.

Debug builds of the app and source are shared as Google Drive files. These are not signed release builds.

| Item | Version | Link |
| --- | --- | --- |
| Debug APK (Android app package) | 1.1.0 | [Download](https://drive.google.com/file/d/1huu5Yen1LMeQ5kg1PMWB3_uRoBcEMWAj/view?usp=drivesdk) |
| Source code (zip) | 1.1.0 | [Download](https://drive.google.com/file/d/12LFfN8VIr0Wngw5vSIL1vdtwdALibIt3/view?usp=drivesdk) |
| Debug APK (earlier release) | 1.0.0 | [Download](https://drive.google.com/file/d/1m1zwjq2kEBnD2R596vX-vaY7MF4QgLh1/view?usp=drivesdk) |

To install an APK, copy it to the phone, allow installs from that source, and open the file. Or use `adb install`.

The debug build has not yet been tested on many devices. See [Status](#status).

## Requirements

- Android 8.0 (API 26) or newer. The app targets Android 14 (API 34).
- For the Online tab: an internet connection and a free Pexels API key.

## Permissions

| Permission | Why it is needed |
| --- | --- |
| `INTERNET` | Loads the Pexels photo lists and pictures for the Online tab. Nothing else in the app uses the internet. |
| `ACCESS_NETWORK_STATE` | Checks whether the phone is online, so the app can say "no connection" instead of failing. |
| `SET_WALLPAPER` | Sets the Home and Lock screen wallpaper. |
| `WRITE_EXTERNAL_STORAGE` (Android 8 and 9 only, `maxSdkVersion="28"`) | Saves pictures to the Gallery on Android 8 and 9. The app asks the first time you save on those versions. Android 10 and later save without it. |

## Privacy

- Your Pexels key is stored only on your phone, in the app's private settings. It is never written into the app's code, never logged, and never sent anywhere except to Pexels.
- The app sends requests only to `api.pexels.com` (to search and list photos) and `images.pexels.com` (to download pictures). Nothing else is contacted.
- Recipe wallpapers, favourites and saved pictures stay on the phone.

## Tech stack

- **Language and UI**: Kotlin 1.9.24, Jetpack Compose with the Compose BOM 2024.06.00, Material 3, and `activity-compose`.
- **Build**: Android Gradle Plugin 8.5.2, Gradle wrapper 8.10.2, compileSdk and targetSdk 34, minSdk 26, Java 17.
- **Concurrency**: Kotlin coroutines 1.8.1.
- **Networking**: `HttpURLConnection` with 15 second timeouts, plus a small Pexels JSON parser.
- **Storage**: SharedPreferences for the key and favourites, and the MediaStore for Gallery saving.
- **Testing**: JUnit 4.13.2. The tests run on the JVM and never call the real Pexels service.

No image-loading library is used. Runtime dependencies are AndroidX, Compose and coroutines only.

## Build from source

Requirements: JDK 17, the Android SDK with platform 34 and build tools. The Gradle wrapper is included.

```bash
./gradlew testDebugUnitTest   # run the unit tests
./gradlew assembleDebug       # build the debug APK
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow (`.github/workflows/build-apk.yml`) runs the unit tests and builds the debug APK on every push to `main` and on pull requests. The APK is uploaded as the `wallpaper-studio-debug-apk` artifact.

## Tests

There are **127 unit tests** in `app/src/test/java/com/arpit/wallpaperstudio/core/`. They cover:

- recipe text encoding and decoding, seeds and shuffling,
- colour maths: hue, contrast, readable text, palettes and hex values,
- the favourites text format, duplicates, the 200-item cap and online favourites with old-format compatibility,
- the built-in catalogue,
- Pexels response parsing, URL building (encoding and limits), key checks and HTTP error mapping,
- the Online feed state: pages, duplicates, errors, stale answers and categories,
- sample size and centre-crop maths for pictures.

## Project structure

```
app/src/main/java/com/arpit/wallpaperstudio/
├── core/     Pure Kotlin logic with no Android graphics calls: colour maths, recipe
│             encoding, seeds, favourites format, built-in catalogue, Pexels parsing,
│             URL building and feed state. Covered by JVM unit tests.
├── net/      Pexels HTTP calls (HttpURLConnection) and the connectivity check.
├── render/   Draws a recipe to a bitmap with Android's canvas.
├── io/       Setting the wallpaper, saving to the Gallery, loading online pictures
│             with downsampling.
├── data/     Favourites and the Pexels key in SharedPreferences.
└── ui/       Compose screens and theme.
```

## Screenshots

Screenshots coming soon.

## Status

This is a **debug build**, and it has **not yet been tested on many devices**. It has not been run against the live Pexels service on a phone yet. Still to check on real hardware:

- setting the Home, Lock and Both wallpapers,
- saving to the Gallery on each supported Android version,
- the Online tab with a real key,
- the layout on different screen sizes.

## Roadmap

- Automatic daily change of wallpaper (not included yet).
- Testing on a range of Android versions and screen sizes.
- Screenshots of the main screens.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## Contributing

Contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first, and follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Security

Please report security problems privately, as described in [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 raja-lab500.

## Attribution

Photos provided by [Pexels](https://www.pexels.com/). Each online photo credits its photographer and links to their Pexels page.
