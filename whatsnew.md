## v1.0.0

- **Initial release of qohub** — personal Android app store for semyqofu's GitHub projects in **Material 3 Expressive (M3E)**.
- **Navigation & Design**: floating M3E navigation pill modeled after **Exprule**, adaptive `NavigationRail` on large screens, Material You dynamic colors, 4 built-in palettes, AMOLED pure black mode, and monochrome themed icon.
- **Store, Explore & Updates**: live GitHub repository & release syncing with offline cache, featured carousel, category filters, instant search, install/update detection, and APK cache management.
- **App Details & Screenshots**: full-ratio screenshot previews without cropping (theme- and language-aware), fullscreen pinch-to-zoom viewer, parsed Markdown **What's New** and collapsible **README**, and expandable release history.
- **RU / EN Localization**: automatic system language detection with **English** fallback, instant in-app switcher, and live loading of `description*.md`, `whatsnew*.md`, and `README*.md` from each repository via `raw.githubusercontent.com`.
- **APK Downloader & Installer**: streaming downloads with progress & cancel, `REQUEST_INSTALL_PACKAGES` helper, `FileProvider` install flow, package broadcast receiver, and optional auto-cleanup after install.
