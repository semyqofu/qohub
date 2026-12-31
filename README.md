# qohub

[🇬🇧 English](README.md) · [🇷🇺 Русская версия](README.ru.md)

Personal Android app store for [semyqofu](https://github.com/semyqofu)'s projects, built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive (M3E)**.

## Features

- **Material 3 Expressive UI**: `MaterialExpressiveTheme`, spring physics (`MotionScheme.expressive()`), expressive floating pill navigation bar on phones (same style as **Exprule**), and adaptive `NavigationRail` on tablets and foldables.
- **Themes & Palettes**: **Material You** dynamic colors (Android 12+), connected M3E theme selector (`System / Light / Dark`), **AMOLED Pure Black**, and 4 built-in palettes (**Indigo**, **Cookie**, **Sky**, **Berry**).
- **Adaptive & Monochrome Icon**: geometric hub icon with `<monochrome>` layer for Pixel themed icons (Android 13+).
- **Full Localization (RU / EN)**: defaults to the system language with automatic fallback to **English** for unsupported locales, plus an instant in-app switcher in **Settings** (`System / Русский / English`) without restarting the activity.
- **Live GitHub Integration**:
  - Fetches profile, repositories, releases, APK sizes, star counts, and download counts from the GitHub API with offline caching.
  - Supports changing the GitHub username source and an optional **GitHub Personal Token** (raises the limit from 60 to 5,000 req/hr).
  - Automatically loads localized docs via `raw.githubusercontent.com` (zero API rate-limit usage): `description.md` / `description.ru.md`, `whatsnew.md` / `whatsnew.ru.md`, and `README.md` / `README.ru.md`.
- **Store, Explore & Updates**:
  - **Store**: featured hero carousel, category filter chips, update banner, smart action buttons (`Get / Update / Open / Download progress`), and optional section for non-Android repos.
  - **Explore**: live search across names, descriptions, categories, languages, package IDs, and topics, plus quick stats (projects, downloads, stars).
  - **Updates**: detects installed apps and compares semantic versions against GitHub releases, lists available updates with a badge on the nav bar, and manages downloaded APK files.
- **App Details & Screenshots**:
  - Theme- and language-aware screenshots rendered at their true aspect ratio (no cropping) with a fullscreen pinch-to-zoom swipe viewer.
  - Parsed Markdown **What's New** and collapsible **README**, expandable release history with direct APK download for any version, links, and share button.
- **APK Downloader & Installer**:
  - Streaming OkHttp downloads with live progress and cancel support.
  - `REQUEST_INSTALL_PACKAGES` permission prompt helper, `FileProvider` install intent, package add/replace/remove broadcast tracking, and optional auto-deletion of APKs after installation.

## Localized Repository Docs

For any GitHub repository shown in **qohub**, adding these optional files to the root of the default branch automatically localizes its store page:

- `description.md` / `description.ru.md` — card & app summary
- `whatsnew.md` / `whatsnew.ru.md` — **What's New** section (falls back to GitHub release notes)
- `README.md` / `README.ru.md` — collapsible **README** section (lowercase `readme*.md` is also supported)

## Build

Requirements: JDK 17+ (or Android Studio JBR), Android SDK (`compileSdk 37.1`, `minSdk 24`).

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (R8 + resource shrinking)
./gradlew assembleRelease

# Unit tests
./gradlew testDebugUnitTest
```

## Tech Stack

- Kotlin 2.4, Jetpack Compose, Material 3 Expressive (`compose-bom:2026.11.01`)
- OkHttp 5, Gson, Coil 2 (`coil-compose`, `coil-svg`)
- AndroidX Graphics Shapes, Window Size Class
- Package: `com.semyqofu.qohub`
