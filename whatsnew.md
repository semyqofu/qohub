## v1.1.0

- **GitHub browser sign-in (OAuth Device Flow)**: added a **GitHub account** card in **Settings** with 1-tap browser login (raises the API limit from 60 to 5,000 req/hr without a backend server or client secret), one-time code copy & open flow, signed-in profile display, sign-out, and optional custom `Client ID` / manual token support.
- **Smooth carousel indicator**: the hero card dots on **Store** now interpolate width and color continuously as you swipe (`currentPage + currentPageOffsetFraction`) with a steady centered row width.
- **Reliability fixes**: added explicit `@SerializedName` and R8 `-keep` rules for OAuth Device Flow DTOs and retry handling for transient DNS/network hiccups while polling for authorization.

## v1.0.1

- **Narrow screen layout fixes**: fixed wrapped/truncated labels on 384dp phones (Sony Xperia A204SO) — single-line **Open** / **Update** buttons on app details, full theme/language toggle labels in **Settings**, clean two-line metadata with non-breaking size units on app cards, and a single-line search placeholder in **Explore**.
- **qohub self-listing**: added `qohub` to the built-in catalog with its icon, light/dark screenshots, and installed version detection (enabling self-updates).
- **Floating nav bar shadow fix**: removed the alpha fade wrapper around the pill bar so its rounded `CircleShape` shadow never turns square during transitions.
- **README lookup**: check uppercase `README.md` / `README.ru.md` first to avoid extra 404 requests.

## v1.0.0

- **Initial release of qohub** — personal Android app store for semyqofu's GitHub projects in **Material 3 Expressive (M3E)**.
- **Navigation & Design**: floating M3E navigation pill modeled after **Exprule**, adaptive `NavigationRail` on large screens, Material You dynamic colors, 4 built-in palettes, AMOLED pure black mode, and monochrome themed icon.
- **Store, Explore & Updates**: live GitHub repository & release syncing with offline cache, featured carousel, category filters, instant search, install/update detection, and APK cache management.
- **App Details & Screenshots**: full-ratio screenshot previews without cropping (theme- and language-aware), fullscreen pinch-to-zoom viewer, parsed Markdown **What's New** and collapsible **README**, and expandable release history.
- **RU / EN Localization**: automatic system language detection with **English** fallback, instant in-app switcher, and live loading of `description*.md`, `whatsnew*.md`, and `README*.md` from each repository via `raw.githubusercontent.com`.
- **APK Downloader & Installer**: streaming downloads with progress & cancel, `REQUEST_INSTALL_PACKAGES` helper, `FileProvider` install flow, package broadcast receiver, and optional auto-cleanup after install.
