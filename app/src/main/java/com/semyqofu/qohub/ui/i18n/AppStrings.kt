package com.semyqofu.qohub.ui.i18n

import android.content.res.Resources
import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage {
    SYSTEM,
    RU,
    EN
}

enum class ResolvedLanguage(val code: String) {
    RU("ru"),
    EN("en")
}

fun resolveLanguage(setting: AppLanguage?, systemLocale: Locale = getSystemLocale()): ResolvedLanguage =
    when (setting) {
        AppLanguage.RU -> ResolvedLanguage.RU
        AppLanguage.EN -> ResolvedLanguage.EN
        AppLanguage.SYSTEM, null -> {
            if (systemLocale.language.equals("ru", ignoreCase = true)) {
                ResolvedLanguage.RU
            } else {
                ResolvedLanguage.EN
            }
        }
    }

private fun getSystemLocale(): Locale {
    val config = Resources.getSystem().configuration
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        config.locales.get(0) ?: Locale.getDefault()
    } else {
        @Suppress("DEPRECATION")
        config.locale ?: Locale.getDefault()
    }
}

data class AppStrings(
    val lang: ResolvedLanguage,
    // Tabs
    val tabStore: String,
    val tabExplore: String,
    val tabUpdates: String,
    val tabSettings: String,
    // Categories
    val catAll: String,
    val catSocial: String,
    val catUtilities: String,
    val catGames: String,
    val catMedia: String,
    val catEducation: String,
    val catOther: String,
    // Explore filters
    val filterAll: String,
    val filterAndroid: String,
    val filterInstalled: String,
    val filterUpdates: String,
    val filterOther: String,
    // Theme modes
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    // Palette names
    val paletteIndigo: String,
    val paletteCookie: String,
    val paletteSky: String,
    val paletteBerry: String,
    // Language names
    val languageTitle: String,
    val languageSystem: String,
    val languageRu: String,
    val languageEn: String,
    // Common actions
    val open: String,
    val install: String,
    val download: String,
    val update: String,
    val cancel: String,
    val save: String,
    val retry: String,
    val clear: String,
    val delete: String,
    val back: String,
    val close: String,
    val share: String,
    val add: String,
    val edit: String,
    val later: String,
    val openSettings: String,
    val check: String,
    val refreshCatalog: String,
    val installedBadge: String,
    val updateBadgePrefix: String,
    val uninstall: String,
    val reinstallApk: String,
    val appInfoSystem: String,
    val cancelDownload: String,
    val openOnGitHub: String,
    val website: String,
    // Store screen
    val loadingCatalog: String,
    val loadErrorTitle: String,
    val singleUpdateAvailable: String,
    val updatesAvailableCount: (Int) -> String,
    val androidAppsSection: String,
    val otherProjectsSection: String,
    val downloadingProgress: (String, String, String) -> String,
    val screenshotDesc: (String) -> String,
    // Explore screen
    val exploreTitle: String,
    val exploreSubtitle: (String) -> String,
    val searchPlaceholder: String,
    val statProjects: String,
    val statDownloads: String,
    val statStars: String,
    val nothingFound: String,
    val tryAnotherQuery: String,
    val androidCountHeader: (Int) -> String,
    val otherReposCountHeader: (Int) -> String,
    // Updates screen
    val updatesTitle: String,
    val updatesCountHeader: (Int) -> String,
    val allUpToDate: String,
    val installedSummary: (Int, String) -> String,
    val updateAll: String,
    val updatesAvailableSection: String,
    val installedOnDeviceSection: (Int) -> String,
    val noInstalledTitle: String,
    val noInstalledSubtitle: String,
    val cachedApksHeader: (String) -> String,
    val installedVersionLine: (String, String?) -> String,
    // Detail screen
    val versionLabel: String,
    val sizeLabel: String,
    val downloadsLabel: String,
    val starsLabel: String,
    val screenshotsTitle: String,
    val screenshotItemDesc: (Int) -> String,
    val aboutAppTitle: String,
    val whatsNewPlainTitle: String,
    val whatsNewTitle: (String) -> String,
    val readmeTitle: String,
    val releaseHistoryTitle: (Int) -> String,
    val downloadsShort: String,
    val infoAndLinksTitle: String,
    val repoLabel: String,
    val packageLabel: String,
    val languageLabel: String,
    val licenseLabel: String,
    val updatedLabel: String,
    val downloadingRelease: (String) -> String,
    val shareTemplate: (String, String, String, String) -> String,
    val shareChooserTitle: (String) -> String,
    // Settings screen
    val settingsTitle: String,
    val reposCount: (Int) -> String,
    val sourceButton: String,
    val appearanceSection: String,
    val appThemeLabel: String,
    val dynamicColorsTitle: String,
    val dynamicColorsSubtitle: String,
    val colorPaletteLabel: String,
    val amoledTitle: String,
    val amoledSubtitle: String,
    val storeBehaviorSection: String,
    val autoCheckTitle: String,
    val autoCheckSubtitle: String,
    val autoDeleteApkTitle: String,
    val autoDeleteApkSubtitle: String,
    val showOtherProjectsTitle: String,
    val showOtherProjectsSubtitle: String,
    val githubTokenTitle: String,
    val tokenUnsetSubtitle: String,
    val tokenSetSubtitle: String,
    val storageSection: String,
    val apkCacheTitle: String,
    val apkCacheSubtitle: (Int, String) -> String,
    val imageCacheTitle: String,
    val aboutQohubSubtitle: String,
    val githubSourceDialogTitle: String,
    val githubSourceDialogBody: String,
    val githubTokenDialogTitle: String,
    val githubTokenDialogBody: String,
    // Permission dialog
    val installPermissionTitle: String,
    val installPermissionBody: (String) -> String,
    // Messages / Errors
    val notSyncedYet: String,
    val justNow: String,
    val minsAgo: (Long) -> String,
    val hoursAgo: (Long) -> String,
    val yesterday: String,
    val daysAgo: (Long) -> String,
    val failedLoadCatalog: String,
    val downloadCancelled: (String) -> String,
    val downloadCancelledShort: String,
    val apkDownloadError: String,
    val updateAllQueueNotice: (String, Int) -> String,
    val fileDeleted: (String) -> String,
    val failedOpenApp: (String) -> String,
    val failedUninstallApp: (String) -> String,
    val clearedApkCache: (String) -> String,
    val clearedImageCache: String,
    val apkFileNotFound: String,
    val failedOpenInstaller: (String) -> String,
    val failedDownloadHttp: (Int) -> String,
    val rateLimitError: String,
    val resourceNotFound404: String,
    val githubApiHttpError: (Int) -> String,
    val fallbackProjectSummary: (String, String) -> String,
    // Units
    val unitGb: String,
    val unitMb: String,
    val unitKb: String
)

val RussianStrings = AppStrings(
    lang = ResolvedLanguage.RU,
    tabStore = "Витрина",
    tabExplore = "Обзор",
    tabUpdates = "Обновления",
    tabSettings = "Настройки",
    catAll = "Все",
    catSocial = "Общение",
    catUtilities = "Утилиты",
    catGames = "Игры",
    catMedia = "Медиа",
    catEducation = "Учёба",
    catOther = "Другое",
    filterAll = "Все",
    filterAndroid = "Android",
    filterInstalled = "Установлены",
    filterUpdates = "Обновления",
    filterOther = "Другое",
    themeSystem = "Система",
    themeLight = "Светлая",
    themeDark = "Тёмная",
    paletteIndigo = "Космос",
    paletteCookie = "Печенька",
    paletteSky = "Небо",
    paletteBerry = "Ягода",
    languageTitle = "Язык приложения",
    languageSystem = "Система",
    languageRu = "Русский",
    languageEn = "English",
    open = "Открыть",
    install = "Установить",
    download = "Скачать",
    update = "Обновить",
    cancel = "Отмена",
    save = "Сохранить",
    retry = "Повторить",
    clear = "Очистить",
    delete = "Удалить",
    back = "Назад",
    close = "Закрыть",
    share = "Поделиться",
    add = "Добавить",
    edit = "Изменить",
    later = "Позже",
    openSettings = "Открыть настройки",
    check = "Проверить",
    refreshCatalog = "Обновить каталог",
    installedBadge = "Установлено",
    updateBadgePrefix = "Обновление",
    uninstall = "Удалить",
    reinstallApk = "Переустановить APK",
    appInfoSystem = "О приложении в системе",
    cancelDownload = "Отменить загрузку",
    openOnGitHub = "Открыть на GitHub",
    website = "Сайт",
    loadingCatalog = "Загружаем приложения с GitHub...",
    loadErrorTitle = "Не удалось загрузить каталог",
    singleUpdateAvailable = "Доступно обновление",
    updatesAvailableCount = { n -> "Доступно обновлений: $n" },
    androidAppsSection = "Android-приложения",
    otherProjectsSection = "Другие проекты на GitHub",
    downloadingProgress = { tag, read, total -> "Загрузка $tag: $read / $total" },
    screenshotDesc = { name -> "Скриншот $name" },
    exploreTitle = "Обзор",
    exploreSubtitle = { user -> "Поиск по всем репозиториям $user" },
    searchPlaceholder = "Название, категория, язык, пакет...",
    statProjects = "Проектов",
    statDownloads = "Загрузок",
    statStars = "Звёзд",
    nothingFound = "Ничего не найдено",
    tryAnotherQuery = "Попробуйте изменить запрос или фильтр",
    androidCountHeader = { n -> "Android ($n)" },
    otherReposCountHeader = { n -> "Остальные репозитории ($n)" },
    updatesTitle = "Обновления",
    updatesCountHeader = { n -> "Обновлений: $n" },
    allUpToDate = "Всё актуально",
    installedSummary = { n, ts -> "Установлено приложений: $n · $ts" },
    updateAll = "Обновить все",
    updatesAvailableSection = "Доступны обновления",
    installedOnDeviceSection = { n -> "Установлено на устройстве ($n)" },
    noInstalledTitle = "Приложения пока не установлены",
    noInstalledSubtitle = "Установите любое приложение с вкладки «Витрина», и qohub автоматически будет отслеживать обновления.",
    cachedApksHeader = { size -> "Скачанные APK ($size)" },
    installedVersionLine = { inst, latest ->
        "Установлена v$inst" + (latest?.let { " · последняя $it" } ?: "")
    },
    versionLabel = "Версия",
    sizeLabel = "Размер",
    downloadsLabel = "Скачиваний",
    starsLabel = "Звёзд",
    screenshotsTitle = "Скриншоты",
    screenshotItemDesc = { idx -> "Скриншот $idx" },
    aboutAppTitle = "О приложении",
    whatsNewPlainTitle = "Что нового",
    whatsNewTitle = { tag -> "Что нового в $tag" },
    readmeTitle = "README",
    releaseHistoryTitle = { n -> "История релизов ($n)" },
    downloadsShort = "скач.",
    infoAndLinksTitle = "Сведения и ссылки",
    repoLabel = "Репозиторий",
    packageLabel = "Пакет",
    languageLabel = "Язык",
    licenseLabel = "Лицензия",
    updatedLabel = "Обновлено",
    downloadingRelease = { tag -> "Скачивание $tag..." },
    shareTemplate = { name, ver, summary, url -> "$name$ver — $summary\n$url" },
    shareChooserTitle = { name -> "Поделиться $name" },
    settingsTitle = "Настройки",
    reposCount = { n -> "Репозиториев: $n" },
    sourceButton = "Источник",
    appearanceSection = "Оформление",
    appThemeLabel = "Тема приложения",
    dynamicColorsTitle = "Динамические цвета",
    dynamicColorsSubtitle = "Подстраивать палитру под обои устройства (Material You)",
    colorPaletteLabel = "Цветовая палитра",
    amoledTitle = "AMOLED чёрный фон",
    amoledSubtitle = "Истинный чёрный (#000000) в тёмной теме",
    storeBehaviorSection = "Магазин и загрузки",
    autoCheckTitle = "Автопроверка обновлений",
    autoCheckSubtitle = "Синхронизировать релизы с GitHub при запуске",
    autoDeleteApkTitle = "Удалять APK после установки",
    autoDeleteApkSubtitle = "Автоматически освобождать место после обновления",
    showOtherProjectsTitle = "Показывать другие проекты",
    showOtherProjectsSubtitle = "Отображать сайты и утилиты без APK на витрине",
    githubTokenTitle = "GitHub токен (опционально)",
    tokenUnsetSubtitle = "Лимит без токена: 60 запросов/час",
    tokenSetSubtitle = "Токен сохранён (лимит 5000 запросов/час)",
    storageSection = "Хранилище",
    apkCacheTitle = "Кэш APK-файлов",
    apkCacheSubtitle = { count, size -> "$count ф. · $size" },
    imageCacheTitle = "Кэш иконок и скриншотов",
    aboutQohubSubtitle = "Личный магазин приложений semyqofu · Material 3 Expressive",
    githubSourceDialogTitle = "Источник GitHub",
    githubSourceDialogBody = "Укажите имя пользователя GitHub, из которого qohub будет загружать приложения и релизы.",
    githubTokenDialogTitle = "GitHub Personal Token",
    githubTokenDialogBody = "Нужен только если вы упираетесь в лимит 60 запросов/час. Хранится локально на устройстве.",
    installPermissionTitle = "Разрешить установку приложений",
    installPermissionBody = { name ->
        "Чтобы установить $name, разрешите qohub установку APK из этого источника в настройках Android."
    },
    notSyncedYet = "Ещё не обновлялось",
    justNow = "Только что",
    minsAgo = { m -> "$m мин. назад" },
    hoursAgo = { h -> "$h ч. назад" },
    yesterday = "Вчера",
    daysAgo = { d -> "$d дн. назад" },
    failedLoadCatalog = "Не удалось загрузить каталог с GitHub",
    downloadCancelled = { name -> "Загрузка $name отменена" },
    downloadCancelledShort = "Загрузка отменена",
    apkDownloadError = "Ошибка загрузки APK",
    updateAllQueueNotice = { first, rest ->
        "Загрузка $first. После установки продолжите остальные обновления ($rest)."
    },
    fileDeleted = { f -> "Файл $f удалён" },
    failedOpenApp = { name -> "Не удалось открыть $name" },
    failedUninstallApp = { name -> "Не удалось запустить удаление $name" },
    clearedApkCache = { size -> "Очищено APK-кэша: $size" },
    clearedImageCache = "Кэш изображений и иконок очищен",
    apkFileNotFound = "APK-файл не найден",
    failedOpenInstaller = { msg -> "Не удалось открыть установщик: $msg" },
    failedDownloadHttp = { code -> "Не удалось скачать APK (HTTP $code)" },
    rateLimitError = "Превышен лимит запросов GitHub API (60/час). Попробуйте позже или добавьте токен в настройках.",
    resourceNotFound404 = "Ресурс не найден на GitHub (404)",
    githubApiHttpError = { code -> "Ошибка GitHub API: HTTP $code" },
    fallbackProjectSummary = { owner, lang -> "Проект от $owner на GitHub ($lang)." },
    unitGb = "ГБ",
    unitMb = "МБ",
    unitKb = "КБ"
)

val EnglishStrings = AppStrings(
    lang = ResolvedLanguage.EN,
    tabStore = "Store",
    tabExplore = "Explore",
    tabUpdates = "Updates",
    tabSettings = "Settings",
    catAll = "All",
    catSocial = "Social",
    catUtilities = "Utilities",
    catGames = "Games",
    catMedia = "Media",
    catEducation = "Education",
    catOther = "Other",
    filterAll = "All",
    filterAndroid = "Android",
    filterInstalled = "Installed",
    filterUpdates = "Updates",
    filterOther = "Other",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    paletteIndigo = "Indigo",
    paletteCookie = "Cookie",
    paletteSky = "Sky",
    paletteBerry = "Berry",
    languageTitle = "App language",
    languageSystem = "System",
    languageRu = "Русский",
    languageEn = "English",
    open = "Open",
    install = "Install",
    download = "Get",
    update = "Update",
    cancel = "Cancel",
    save = "Save",
    retry = "Retry",
    clear = "Clear",
    delete = "Delete",
    back = "Back",
    close = "Close",
    share = "Share",
    add = "Add",
    edit = "Edit",
    later = "Later",
    openSettings = "Open settings",
    check = "Check",
    refreshCatalog = "Refresh catalog",
    installedBadge = "Installed",
    updateBadgePrefix = "Update",
    uninstall = "Uninstall",
    reinstallApk = "Reinstall APK",
    appInfoSystem = "App info",
    cancelDownload = "Cancel download",
    openOnGitHub = "Open on GitHub",
    website = "Website",
    loadingCatalog = "Loading apps from GitHub...",
    loadErrorTitle = "Couldn't load catalog",
    singleUpdateAvailable = "Update available",
    updatesAvailableCount = { n -> "$n updates available" },
    androidAppsSection = "Android apps",
    otherProjectsSection = "Other GitHub projects",
    downloadingProgress = { tag, read, total -> "Downloading $tag: $read / $total" },
    screenshotDesc = { name -> "$name screenshot" },
    exploreTitle = "Explore",
    exploreSubtitle = { user -> "Search all repositories of $user" },
    searchPlaceholder = "Name, category, language, package...",
    statProjects = "Projects",
    statDownloads = "Downloads",
    statStars = "Stars",
    nothingFound = "Nothing found",
    tryAnotherQuery = "Try a different search query or filter",
    androidCountHeader = { n -> "Android ($n)" },
    otherReposCountHeader = { n -> "Other repositories ($n)" },
    updatesTitle = "Updates",
    updatesCountHeader = { n -> "$n updates ready" },
    allUpToDate = "All up to date",
    installedSummary = { n, ts -> "Installed apps: $n · $ts" },
    updateAll = "Update all",
    updatesAvailableSection = "Updates available",
    installedOnDeviceSection = { n -> "Installed on device ($n)" },
    noInstalledTitle = "No apps installed yet",
    noInstalledSubtitle = "Install any app from the Store tab and qohub will automatically track updates for it.",
    cachedApksHeader = { size -> "Downloaded APKs ($size)" },
    installedVersionLine = { inst, latest ->
        "Installed v$inst" + (latest?.let { " · latest $it" } ?: "")
    },
    versionLabel = "Version",
    sizeLabel = "Size",
    downloadsLabel = "Downloads",
    starsLabel = "Stars",
    screenshotsTitle = "Screenshots",
    screenshotItemDesc = { idx -> "Screenshot $idx" },
    aboutAppTitle = "About",
    whatsNewPlainTitle = "What's new",
    whatsNewTitle = { tag -> "What's new in $tag" },
    readmeTitle = "README",
    releaseHistoryTitle = { n -> "Release history ($n)" },
    downloadsShort = "dl",
    infoAndLinksTitle = "Details & links",
    repoLabel = "Repository",
    packageLabel = "Package",
    languageLabel = "Language",
    licenseLabel = "License",
    updatedLabel = "Updated",
    downloadingRelease = { tag -> "Downloading $tag..." },
    shareTemplate = { name, ver, summary, url -> "$name$ver — $summary\n$url" },
    shareChooserTitle = { name -> "Share $name" },
    settingsTitle = "Settings",
    reposCount = { n -> "Repositories: $n" },
    sourceButton = "Source",
    appearanceSection = "Appearance",
    appThemeLabel = "App theme",
    dynamicColorsTitle = "Dynamic colors",
    dynamicColorsSubtitle = "Match palette to your wallpaper (Material You)",
    colorPaletteLabel = "Color palette",
    amoledTitle = "AMOLED pure black",
    amoledSubtitle = "Use true black (#000000) in dark theme",
    storeBehaviorSection = "Store & downloads",
    autoCheckTitle = "Auto-check updates",
    autoCheckSubtitle = "Sync releases from GitHub on launch",
    autoDeleteApkTitle = "Delete APK after install",
    autoDeleteApkSubtitle = "Automatically free up space after updating",
    showOtherProjectsTitle = "Show other projects",
    showOtherProjectsSubtitle = "Display sites and tools without APKs in Store",
    githubTokenTitle = "GitHub token (optional)",
    tokenUnsetSubtitle = "Rate limit without token: 60 req/hr",
    tokenSetSubtitle = "Token saved (5,000 req/hr limit)",
    storageSection = "Storage",
    apkCacheTitle = "APK cache",
    apkCacheSubtitle = { count, size -> "$count files · $size" },
    imageCacheTitle = "Icons & screenshots cache",
    aboutQohubSubtitle = "Personal app store by semyqofu · Material 3 Expressive",
    githubSourceDialogTitle = "GitHub source",
    githubSourceDialogBody = "Enter the GitHub username qohub should load apps and releases from.",
    githubTokenDialogTitle = "GitHub Personal Token",
    githubTokenDialogBody = "Only needed if you hit the 60 requests/hour rate limit. Stored locally on device.",
    installPermissionTitle = "Allow installing apps",
    installPermissionBody = { name ->
        "To install $name, allow qohub to install APKs from this source in Android settings."
    },
    notSyncedYet = "Not synced yet",
    justNow = "Just now",
    minsAgo = { m -> "${m}m ago" },
    hoursAgo = { h -> "${h}h ago" },
    yesterday = "Yesterday",
    daysAgo = { d -> "${d}d ago" },
    failedLoadCatalog = "Failed to load catalog from GitHub",
    downloadCancelled = { name -> "$name download cancelled" },
    downloadCancelledShort = "Download cancelled",
    apkDownloadError = "APK download failed",
    updateAllQueueNotice = { first, rest ->
        "Downloading $first. Continue remaining updates ($rest) after installing."
    },
    fileDeleted = { f -> "Deleted $f" },
    failedOpenApp = { name -> "Couldn't open $name" },
    failedUninstallApp = { name -> "Couldn't start uninstall for $name" },
    clearedApkCache = { size -> "Cleared APK cache: $size" },
    clearedImageCache = "Icons and screenshots cache cleared",
    apkFileNotFound = "APK file not found",
    failedOpenInstaller = { msg -> "Couldn't open installer: $msg" },
    failedDownloadHttp = { code -> "Failed to download APK (HTTP $code)" },
    rateLimitError = "GitHub API rate limit exceeded (60/hr). Try again later or add a token in Settings.",
    resourceNotFound404 = "Resource not found on GitHub (404)",
    githubApiHttpError = { code -> "GitHub API error: HTTP $code" },
    fallbackProjectSummary = { owner, lang -> "GitHub project by $owner ($lang)." },
    unitGb = "GB",
    unitMb = "MB",
    unitKb = "KB"
)

fun stringsFor(language: ResolvedLanguage): AppStrings = when (language) {
    ResolvedLanguage.RU -> RussianStrings
    ResolvedLanguage.EN -> EnglishStrings
}

val LocalStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

fun com.semyqofu.qohub.ui.AppTab.localizedTitle(s: AppStrings): String = when (this) {
    com.semyqofu.qohub.ui.AppTab.STORE -> s.tabStore
    com.semyqofu.qohub.ui.AppTab.EXPLORE -> s.tabExplore
    com.semyqofu.qohub.ui.AppTab.UPDATES -> s.tabUpdates
    com.semyqofu.qohub.ui.AppTab.SETTINGS -> s.tabSettings
}

fun com.semyqofu.qohub.data.model.AppCategory.localizedLabel(s: AppStrings): String = when (this) {
    com.semyqofu.qohub.data.model.AppCategory.ALL -> s.catAll
    com.semyqofu.qohub.data.model.AppCategory.SOCIAL -> s.catSocial
    com.semyqofu.qohub.data.model.AppCategory.UTILITIES -> s.catUtilities
    com.semyqofu.qohub.data.model.AppCategory.GAMES -> s.catGames
    com.semyqofu.qohub.data.model.AppCategory.MEDIA -> s.catMedia
    com.semyqofu.qohub.data.model.AppCategory.EDUCATION -> s.catEducation
    com.semyqofu.qohub.data.model.AppCategory.OTHER -> s.catOther
}

fun com.semyqofu.qohub.ui.ExploreFilter.localizedLabel(s: AppStrings): String = when (this) {
    com.semyqofu.qohub.ui.ExploreFilter.ALL -> s.filterAll
    com.semyqofu.qohub.ui.ExploreFilter.ANDROID -> s.filterAndroid
    com.semyqofu.qohub.ui.ExploreFilter.INSTALLED -> s.filterInstalled
    com.semyqofu.qohub.ui.ExploreFilter.UPDATES -> s.filterUpdates
    com.semyqofu.qohub.ui.ExploreFilter.OTHER -> s.filterOther
}

fun com.semyqofu.qohub.ui.theme.ThemeMode.localizedLabel(s: AppStrings): String = when (this) {
    com.semyqofu.qohub.ui.theme.ThemeMode.SYSTEM -> s.themeSystem
    com.semyqofu.qohub.ui.theme.ThemeMode.LIGHT -> s.themeLight
    com.semyqofu.qohub.ui.theme.ThemeMode.DARK -> s.themeDark
}

fun com.semyqofu.qohub.ui.theme.ThemePalette.localizedLabel(s: AppStrings): String = when (this) {
    com.semyqofu.qohub.ui.theme.ThemePalette.INDIGO_HUB -> s.paletteIndigo
    com.semyqofu.qohub.ui.theme.ThemePalette.COOKIE_MINT -> s.paletteCookie
    com.semyqofu.qohub.ui.theme.ThemePalette.SKY_OCEAN -> s.paletteSky
    com.semyqofu.qohub.ui.theme.ThemePalette.BERRY_POP -> s.paletteBerry
}

fun AppLanguage.localizedLabel(s: AppStrings): String = when (this) {
    AppLanguage.SYSTEM -> s.languageSystem
    AppLanguage.RU -> s.languageRu
    AppLanguage.EN -> s.languageEn
}
