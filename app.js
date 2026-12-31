(() => {
  const ACCENTS = {
    yellow: { name: 'M3E Yellow', lightMeta: '#775A00', darkMeta: '#171309' },
    indigo: { name: 'Космос', nameEn: 'Indigo', lightMeta: '#4844C7', darkMeta: '#12121A' },
    cookie: { name: 'Печенька', nameEn: 'Cookie', lightMeta: '#2E6C18', darkMeta: '#10150E' },
    sky: { name: 'Небо', nameEn: 'Sky', lightMeta: '#00629E', darkMeta: '#101418' },
    berry: { name: 'Ягода', nameEn: 'Berry', lightMeta: '#983867', darkMeta: '#191114' },
  };
  const ACCENT_ORDER = ['yellow', 'indigo', 'cookie', 'sky', 'berry'];

  const I18N = {
    ru: {
      pageTitle: 'qohub — личный магазин Android-приложений с GitHub',
      'nav.about': 'О приложении',
      'nav.features': 'Возможности',
      'nav.lab': 'Интерактив',
      'nav.download': 'Скачать',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Личный магазин Android-приложений с GitHub',
      'hero.subtitle':
        '<strong>qohub</strong> собирает все проекты <strong>semyqofu</strong> в одном приложении на <strong>Jetpack Compose</strong> и <strong>Material 3 Expressive</strong>: живые релизы и APK с GitHub API, локализованные <code>description*.md</code> и <code>README*.md</code>, отслеживание установленных версий и быстрое обновление в один тап.',
      'hero.download': 'Релизы на GitHub',
      'hero.tryLab': 'Экраны и стек',
      'hero.github': 'GitHub',
      'stats.sourceLabel': 'Источник',
      'stats.uiLabel': 'Дизайн',
      'stats.langLabel': 'Языки',
      'demo.searchPlaceholder': 'Название, категория, пакет…',
      'demo.tabStore': 'Витрина',
      'demo.tabExplore': 'Обзор',
      'demo.tabUpdates': 'Обновления',
      'demo.hint': 'Нажмите «Скачать» на любой карточке · симуляция загрузки APK',
      'demo.get': 'Скачать',
      'demo.open': 'Открыть',
      'demo.update': 'Обновить',
      'demo.installed': 'Установлено',
      'demo.cancel': 'Отмена',
      'demo.empty': 'Ничего не найдено — попробуйте другой запрос',
      'demo.allUpToDate': 'Всё актуально',
      'demo.updatesCount': '{count} доступно к обновлению',
      'demo.syncedJustNow': 'github.com/semyqofu · только что',
      'demo.syncedCache': 'github.com/semyqofu · cache',
      'demo.installedSummary': 'Установлено приложений: {count}',
      'demo.catAll': 'Все',
      'demo.catSocial': 'Общение',
      'demo.catEdu': 'Учёба',
      'demo.catGames': 'Игры',
      'demo.catMedia': 'Медиа',
      'accent.label': 'Палитра:',
      'features.kicker': 'Возможности',
      'features.title': 'Всё нужное для личного магазина на GitHub',
      'features.lead':
        'Никаких ручных сборок списков — qohub напрямую синхронизируется с GitHub, показывает свежие релизы и красиво оформляет каждое приложение.',
      'features.ghTitle': 'Живая интеграция с GitHub API и raw-документация',
      'features.ghText':
        'Автоматически загружает профиль, репозитории, релизы, размеры APK, звёзды и счётчики загрузок с офлайн-кэшем. Можно сменить GitHub-аккаунт источника и указать личный <strong>GitHub Personal Token</strong> (лимит 5 000 вместо 60 запросов/час). Локализованные markdown-файлы тянутся через <code>raw.githubusercontent.com</code> без расхода лимита API.',
      'features.ghChip': 'Офлайн-кэш',
      'features.apkTitle': 'Потоковая загрузка и установка APK',
      'features.apkText':
        'Скачивание через <strong>OkHttp</strong> с живым прогрессом и отменой, помощник для <code>REQUEST_INSTALL_PACKAGES</code>, запуск установщика через <code>FileProvider</code>, отслеживание пакетов и автоудаление APK после установки.',
      'features.storeTitle': 'Витрина, Обзор и Обновления',
      'features.storeText':
        'Карусель избранного, чипы категорий, smart-кнопки (Скачать / Обновить / Открыть), мгновенный поиск по названию, языку, пакету и топикам, а также сравнение установленных версий с бейджем обновлений на капсуле навигации.',
      'features.shotsTitle': 'Честные скриншоты и зум',
      'features.shotsText':
        'Превью в реальных пропорциях без обрезки с учётом темы и языка, полноэкранный просмотрщик с pinch-to-zoom и свайпами, парсинг Markdown для «Что нового» и раскрываемого README, история всех релизов.',
      'features.i18nTitle': 'Мгновенная локализация RU / EN',
      'features.i18nText':
        'Автоматически определяет язык системы (с откатом на English для остальных локалей) и переключает интерфейс в настройках <strong>Система / Русский / English</strong> мгновенно — без перезапуска <code>Activity</code>.',
      'features.m3eTitle': 'Material 3 Expressive, темы и адаптивность',
      'features.m3eText':
        '<code>MaterialExpressiveTheme</code> с spring-физикой (<code>MotionScheme.expressive()</code>), плавающая капсула навигации как в <strong>Exprule</strong> на смартфонах и адаптивный <code>NavigationRail</code> на планшетах и складных экранах. Поддержка динамических цветов Material You (Android 12+), 4 встроенных палитр (Космос, Печенька, Небо, Ягода), <strong>AMOLED чёрного фона</strong> и монохромной иконки для Android 13+.',
      'features.m3eChip': '&lt;monochrome&gt;',
      'lab.kicker': 'Интерактивный обзор',
      'lab.title': 'Экраны, документация и устройство проекта',
      'lab.lead':
        'Переключайте вкладки ниже, чтобы осмотреть реальные скриншоты без строки состояния, изучить формат локализованных файлов для репозиториев и посмотреть стек.',
      'lab.tabScreens': 'Экраны M3E',
      'lab.tabDocs': 'Файлы GitHub',
      'lab.tabArch': 'Стек и код',
      'shots.lead':
        'Нажмите на любой экран, чтобы открыть его в полном размере. Скриншоты автоматически переключаются между светлой и тёмной темой сайта.',
      'shots.s0Title': 'Витрина',
      'shots.s0Desc': 'Карусель избранного, чипы категорий и плавающая капсула навигации.',
      'shots.s1Title': 'Обзор и поиск',
      'shots.s1Desc': 'Поиск по всем репозиториям и сводка проектов, загрузок и звёзд.',
      'shots.s2Title': 'Страница приложения',
      'shots.s2Desc': 'Версия, размер, загрузки, звёзды и скриншоты без обрезки.',
      'shots.s3Title': 'Обновления',
      'shots.s3Desc': 'Сравнение установленных версий с GitHub-релизами и управление APK.',
      'shots.s4Title': 'Настройки',
      'shots.s4Desc': 'Смена источника GitHub, язык RU/EN, тема, Material You и AMOLED.',
      'docs.title': 'Локализованная документация из корня репозитория',
      'docs.desc':
        'Добавьте любой из этих markdown-файлов в ветку по умолчанию вашего GitHub-репозитория — <strong>qohub</strong> автоматически подтянет их через <code>raw.githubusercontent.com</code> (0 запросов к лимиту API).',
      'docs.fDesc': 'Краткое описание для карточек и страницы приложения',
      'docs.fWhatsNew': 'Блок «Что нового» (фолбэк — текст GitHub-релиза)',
      'docs.fReadme': 'Раскрываемый раздел README с парсингом Markdown',
      'docs.note':
        'Порядок выбора: точный язык системы/настройки → описание GitHub-релиза или репозитория → противоположный язык.',
      'arch.stackTitle': 'Технологический стек',
      'arch.colLayer': 'Слой',
      'arch.colTech': 'Технология',
      'arch.lLang': 'Язык',
      'arch.lUi': 'Интерфейс',
      'arch.lNet': 'Сеть и JSON',
      'arch.lAsync': 'Асинхронность',
      'arch.lMedia': 'Изображения',
      'arch.lTest': 'Тестирование',
      'arch.lPkg': 'Пакет',
      'arch.treeTitle': 'Модульная структура',
      'arch.permsTitle': 'Разрешения Android',
      'dl.kicker': 'Скачать и собрать',
      'dl.title': 'Попробуйте qohub на Android',
      'dl.text':
        'Скачайте свежий APK из GitHub Releases или соберите проект локально одной командой. После установки qohub сам подтянет последние версии всех приложений.',
      'dl.cta': 'Скачать app-release.apk',
      'dl.copyBtn': 'Копировать команду сборки',
      'dl.copied': 'Скопировано!',
      'dl.repoBtn': 'Исходный код',
      'dl.step1Title': 'Скачайте APK или клонируйте код',
      'dl.step1Text': 'Возьмите релиз на GitHub или выполните <code>git clone https://github.com/semyqofu/qohub.git</code>.',
      'dl.step2Title': 'Соберите при желании локально',
      'dl.step2Text': 'Команда <code>./gradlew assembleRelease</code> (требуется JDK 17+ и Android SDK 37.1).',
      'dl.step3Title': 'Синхронизируйтесь с GitHub',
      'dl.step3Text': 'Укажите свой никнейм (по умолчанию <code>semyqofu</code>) и при желании добавьте Personal Token.',
      'footer.repo': 'Репозиторий',
      'footer.releases': 'Релизы',
      'footer.author': 'Профиль GitHub',
    },
    en: {
      pageTitle: 'qohub — Personal Android App Store for GitHub',
      'nav.about': 'Overview',
      'nav.features': 'Features',
      'nav.lab': 'Interactive',
      'nav.download': 'Download',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Personal Android app store powered by GitHub',
      'hero.subtitle':
        '<strong>qohub</strong> gathers all of <strong>semyqofu</strong>’s projects into one <strong>Jetpack Compose</strong> &amp; <strong>Material 3 Expressive</strong> app: live GitHub API releases and APK downloads, localized <code>description*.md</code> and <code>README*.md</code>, installed version tracking, and one-tap updates.',
      'hero.download': 'GitHub Releases',
      'hero.tryLab': 'Screens & stack',
      'hero.github': 'GitHub',
      'stats.sourceLabel': 'Source',
      'stats.uiLabel': 'Design',
      'stats.langLabel': 'Languages',
      'demo.searchPlaceholder': 'Name, category, package…',
      'demo.tabStore': 'Store',
      'demo.tabExplore': 'Explore',
      'demo.tabUpdates': 'Updates',
      'demo.hint': 'Tap Get on any app card · simulated APK download',
      'demo.get': 'Get',
      'demo.open': 'Open',
      'demo.update': 'Update',
      'demo.installed': 'Installed',
      'demo.cancel': 'Cancel',
      'demo.empty': 'No matches found — try another query',
      'demo.allUpToDate': 'All up to date',
      'demo.updatesCount': '{count} update(s) available',
      'demo.syncedJustNow': 'github.com/semyqofu · just now',
      'demo.syncedCache': 'github.com/semyqofu · cache',
      'demo.installedSummary': 'Installed apps: {count}',
      'demo.catAll': 'All',
      'demo.catSocial': 'Social',
      'demo.catEdu': 'Study',
      'demo.catGames': 'Games',
      'demo.catMedia': 'Media',
      'accent.label': 'Palette:',
      'features.kicker': 'Features',
      'features.title': 'Everything a personal GitHub app store needs',
      'features.lead':
        'No manual catalogs to maintain — qohub syncs live from GitHub, highlights fresh releases, and presents each project cleanly.',
      'features.ghTitle': 'Live GitHub API & raw markdown docs',
      'features.ghText':
        'Fetches profile, repositories, releases, APK sizes, stars, and download counts with offline caching. Switch the source GitHub username anytime or add a <strong>GitHub Personal Token</strong> (5,000 instead of 60 req/hr). Localized markdown files load via <code>raw.githubusercontent.com</code> using zero API quota.',
      'features.ghChip': 'Offline cache',
      'features.apkTitle': 'Streaming APK downloader & installer',
      'features.apkText':
        'Streams downloads via <strong>OkHttp</strong> with live progress and cancel support, guides <code>REQUEST_INSTALL_PACKAGES</code> permission, installs via <code>FileProvider</code>, tracks package broadcasts, and optionally deletes APKs after install.',
      'features.storeTitle': 'Store, Explore & Updates',
      'features.storeText':
        'Featured hero carousel, category filter chips, smart action buttons (Get / Update / Open), instant search by name, language, package ID, and topics, plus semantic version checks with a nav-bar update badge.',
      'features.shotsTitle': 'True-ratio screenshots & zoom viewer',
      'features.shotsText':
        'Theme- and language-aware previews rendered without cropping, fullscreen pinch-to-zoom swipe viewer, parsed Markdown for What’s New and collapsible README, and expandable release history.',
      'features.i18nTitle': 'Instant RU / EN switching',
      'features.i18nText':
        'Detects the system language automatically (falling back to English for other locales) and switches <strong>System / Русский / English</strong> live in Settings without restarting the <code>Activity</code>.',
      'features.m3eTitle': 'Material 3 Expressive, themes & adaptive UI',
      'features.m3eText':
        '<code>MaterialExpressiveTheme</code> with spring physics (<code>MotionScheme.expressive()</code>), floating pill nav bar modeled after <strong>Exprule</strong> on phones, and adaptive <code>NavigationRail</code> on tablets &amp; foldables. Material You dynamic colors (Android 12+), 4 built-in palettes (Indigo, Cookie, Sky, Berry), <strong>AMOLED pure black</strong>, and a monochrome themed icon for Android 13+.',
      'features.m3eChip': '&lt;monochrome&gt;',
      'lab.kicker': 'Interactive Tour',
      'lab.title': 'Screens, repo docs & project structure',
      'lab.lead':
        'Switch tabs below to browse clean screenshots (with the status bar removed), preview localized repo markdown files, and inspect the exact stack.',
      'lab.tabScreens': 'M3E Screens',
      'lab.tabDocs': 'GitHub Docs',
      'lab.tabArch': 'Stack & Code',
      'shots.lead':
        'Tap any screen to inspect it full-size. Screenshots automatically switch between light and dark themes.',
      'shots.s0Title': 'Store',
      'shots.s0Desc': 'Featured carousel, category chips, and floating pill navigation bar.',
      'shots.s1Title': 'Explore & Search',
      'shots.s1Desc': 'Instant search across repositories with projects, downloads, and stars stats.',
      'shots.s2Title': 'App Details',
      'shots.s2Desc': 'Version, size, downloads, stars, and full-ratio uncropped screenshots.',
      'shots.s3Title': 'Updates',
      'shots.s3Desc': 'Semantic version comparison against GitHub releases and APK cache management.',
      'shots.s4Title': 'Settings',
      'shots.s4Desc': 'GitHub source override, RU/EN language, theme, Material You, and AMOLED mode.',
      'docs.title': 'Localized docs from the repository root',
      'docs.desc':
        'Drop any of these markdown files into your GitHub repository’s default branch — <strong>qohub</strong> loads them via <code>raw.githubusercontent.com</code> (0 API rate-limit usage).',
      'docs.fDesc': 'Short summary for store cards and the app page',
      'docs.fWhatsNew': 'What’s New section (falls back to GitHub release notes)',
      'docs.fReadme': 'Collapsible README section with parsed Markdown',
      'docs.note':
        'Preference order: exact UI language → GitHub release body / repo description → opposite language fallback.',
      'arch.stackTitle': 'Tech Stack',
      'arch.colLayer': 'Layer',
      'arch.colTech': 'Technology',
      'arch.lLang': 'Language',
      'arch.lUi': 'UI',
      'arch.lNet': 'Networking & JSON',
      'arch.lAsync': 'Concurrency',
      'arch.lMedia': 'Images',
      'arch.lTest': 'Testing',
      'arch.lPkg': 'Package',
      'arch.treeTitle': 'Project Structure',
      'arch.permsTitle': 'Android Permissions',
      'dl.kicker': 'Download & Build',
      'dl.title': 'Try qohub on Android',
      'dl.text':
        'Download the latest APK from GitHub Releases or build locally in a single command. Once installed, qohub keeps your apps up to date directly from GitHub.',
      'dl.cta': 'Download app-release.apk',
      'dl.copyBtn': 'Copy build command',
      'dl.copied': 'Copied!',
      'dl.repoBtn': 'Source code',
      'dl.step1Title': 'Download APK or clone repo',
      'dl.step1Text': 'Grab a release on GitHub or run <code>git clone https://github.com/semyqofu/qohub.git</code>.',
      'dl.step2Title': 'Optional local build',
      'dl.step2Text': 'Run <code>./gradlew assembleRelease</code> (requires JDK 17+ and Android SDK 37.1).',
      'dl.step3Title': 'Sync with GitHub',
      'dl.step3Text': 'Keep the default <code>semyqofu</code> source or switch username and add an optional Personal Token.',
      'footer.repo': 'Repository',
      'footer.releases': 'Releases',
      'footer.author': 'GitHub Profile',
    },
  };

  const SHOTS = [
    { base: 'screen-store', titleKey: 'shots.s0Title', descKey: 'shots.s0Desc' },
    { base: 'screen-explore', titleKey: 'shots.s1Title', descKey: 'shots.s1Desc' },
    { base: 'screen-detail', titleKey: 'shots.s2Title', descKey: 'shots.s2Desc' },
    { base: 'screen-updates', titleKey: 'shots.s3Title', descKey: 'shots.s3Desc' },
    { base: 'screen-settings', titleKey: 'shots.s4Title', descKey: 'shots.s4Desc' },
  ];

  const DOC_SAMPLES = {
    description: {
      ru: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/description.ru.md',
        body: '**qohub** — личный магазин Android-приложений с **GitHub** (`semyqofu`), созданный на **Kotlin**, **Jetpack Compose** и **Material 3 Expressive (M3E)**. Подтягивает репозитории, релизы, APK и локализованную документацию прямо с GitHub, отслеживает установленные версии и упрощает установку и обновления.',
      },
      en: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/description.md',
        body: '**qohub** is a personal Android app store for **semyqofu**\'s GitHub projects, built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive (M3E)**. It fetches repositories, releases, APK downloads, and localized markdown docs directly from GitHub, tracks installed versions, and handles updates seamlessly.',
      },
    },
    whatsnew: {
      ru: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/whatsnew.ru.md',
        body: '## v1.0.0\n\n- **Первый релиз qohub** — личного Android-магазина проектов semyqofu в дизайне **Material 3 Expressive (M3E)**.\n- **Навигация и оформление**: плавающая капсула навигации как в **Exprule**, адаптивный `NavigationRail`, динамические цвета Material You, 4 палитры и AMOLED чёрный фон.\n- **Витрина, Обзор и Обновления**: синхронизация репозиториев и релизов с GitHub с офлайн-кэшем, карусель избранного, поиск и управление кэшем APK.\n- **Загрузка и установка APK**: поток OkHttp с прогрессом и отменой, `REQUEST_INSTALL_PACKAGES` и `FileProvider`.',
      },
      en: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/whatsnew.md',
        body: '## v1.0.0\n\n- **Initial release of qohub** — personal Android app store for semyqofu\'s GitHub projects in **Material 3 Expressive (M3E)**.\n- **Navigation & Design**: floating M3E pill modeled after **Exprule**, adaptive `NavigationRail`, Material You dynamic colors, 4 palettes, and AMOLED black mode.\n- **Store, Explore & Updates**: live GitHub syncing with offline cache, featured carousel, instant search, and APK cache management.\n- **APK Downloader & Installer**: OkHttp streaming downloads with progress & cancel, `REQUEST_INSTALL_PACKAGES`, and `FileProvider`.',
      },
    },
    readme: {
      ru: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/README.ru.md',
        body: '# qohub\n\nЛичный Android-магазин приложений и проектов semyqofu на **Kotlin**, **Jetpack Compose** и **Material 3 Expressive (M3E)**.\n\n## Возможности\n- Spring-физика (`MotionScheme.expressive()`)\n- Локализация RU / EN без перезапуска Activity\n- Динамические цвета Material You (Android 12+) и AMOLED\n- Подгрузка `description*.md`, `whatsnew*.md`, `README*.md`',
      },
      en: {
        path: 'raw.githubusercontent.com/semyqofu/qohub/main/README.md',
        body: '# qohub\n\nPersonal Android app store for semyqofu\'s projects, built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive (M3E)**.\n\n## Features\n- Spring motion (`MotionScheme.expressive()`)\n- Instant RU / EN switching without restarting Activity\n- Material You dynamic colors (Android 12+) & AMOLED mode\n- Live `description*.md`, `whatsnew*.md`, `README*.md` loading',
      },
    },
  };

  // Demo mini-store catalog (reflecting qohub's real KnownAppsCatalog.kt)
  const DEMO_APPS = [
    {
      id: 'secuex',
      name: 'Secuex',
      pkg: 'com.semyqofu.secuex',
      cat: 'social',
      catRu: 'Общение',
      catEn: 'Social',
      version: 'v0.3.0',
      size: '6.6 МБ',
      sizeEn: '6.6 MB',
      stars: 1,
      letter: 'S',
      color: '#4C4AD8',
      shape: '',
      status: 'installed',
      descRu: 'Лёгкий Android-клиент для Matrix в дизайне Material 3 Expressive с оптимистичной отправкой.',
      descEn: 'Pure-Kotlin Matrix client with E2EE (Olm/Megolm) and tuned LRA haptics in M3E.',
    },
    {
      id: 'exschool',
      name: 'Exschool',
      pkg: 'com.semyqofu.exschool',
      cat: 'edu',
      catRu: 'Учёба',
      catEn: 'Study',
      version: 'v1.0.0',
      size: '2.0 МБ',
      sizeEn: '2.0 MB',
      stars: 1,
      letter: 'E',
      color: '#E67E22',
      shape: 'mini-app-icon--cookie',
      status: 'available',
      descRu: 'Неофициальный Android-клиент для электронного дневника «Моя школа» (gosuslugi.ru/school).',
      descEn: 'Lightweight client for the "My School" diary: grades, schedule, and homework in M3E.',
    },
    {
      id: 'aliasyou',
      name: 'Alias You',
      pkg: 'com.semyqofu.aliasyou',
      cat: 'games',
      catRu: 'Игры',
      catEn: 'Games',
      version: 'v2.2.2',
      size: '13.3 МБ',
      sizeEn: '13.3 MB',
      stars: 7,
      letter: 'A',
      color: '#6742C9',
      shape: 'mini-app-icon--clover',
      status: 'installed',
      descRu: 'Игра для компании в стиле M3 Expressive с генерацией слов через Gemini и GigaChat.',
      descEn: 'Modern Alias party game in M3E with Google Gemini & GigaChat word generation.',
    },
    {
      id: 'exprule',
      name: 'Exprule',
      pkg: 'com.semyqofu.exprule',
      cat: 'media',
      catRu: 'Медиа',
      catEn: 'Media',
      version: 'v1.1.0',
      size: '8.4 МБ',
      sizeEn: '8.4 MB',
      stars: 3,
      letter: 'R',
      color: '#3E8E26',
      shape: 'mini-app-icon--cookie',
      status: 'installed',
      descRu: 'Современный просмотрщик ленты с плавающей капсулой навигации и автодополнением тегов.',
      descEn: 'Modern feed viewer with floating pill navigation, tag autocomplete, and downloads.',
    },
  ];

  // State
  let lang = 'ru';
  let latestVersion = 'v1.0.0';
  let currentShotIndex = 0;
  let currentMiniTab = 'store';
  let currentCat = 'all';
  let searchQuery = '';
  let currentDoc = 'description';
  let syncedNow = false;
  const downloadTimers = new Map();
  const downloadProgress = new Map();

  // Elements
  const metaColorScheme = document.getElementById('metaColorScheme');
  const metaThemeColor = document.getElementById('metaThemeColor');
  const langToggle = document.getElementById('langToggle');
  const langLabel = document.getElementById('langLabel');
  const themeToggle = document.getElementById('themeToggle');
  const accentCycleBtn = document.getElementById('accentCycleBtn');
  const accentNameEl = document.getElementById('accentName');
  const amoledToggle = document.getElementById('amoledToggle');
  const accentSwatches = [...document.querySelectorAll('[data-accent-pick]')];

  const demoAppList = document.getElementById('demoAppList');
  const demoCategoryChips = document.getElementById('demoCategoryChips');
  const demoSearchWrap = document.getElementById('demoSearchWrap');
  const demoSearchInput = document.getElementById('demoSearchInput');
  const demoRefreshBtn = document.getElementById('demoRefreshBtn');
  const demoSyncLabel = document.getElementById('demoSyncLabel');
  const miniNavBtns = [...document.querySelectorAll('[data-mini-tab]')];

  const labTabs = [...document.querySelectorAll('.lab-tab')];
  const labPanels = [...document.querySelectorAll('.lab-panel')];

  const docBtns = [...document.querySelectorAll('[data-doc]')];
  const docViewerPath = document.getElementById('docViewerPath');
  const docViewerCode = document.getElementById('docViewerCode');

  const lightbox = document.getElementById('lightbox');
  const lightboxImg = document.getElementById('lightboxImg');
  const lightboxTitle = document.getElementById('lightboxTitle');
  const lightboxDesc = document.getElementById('lightboxDesc');
  const lightboxClose = document.getElementById('lightboxClose');
  const lightboxPrev = document.getElementById('lightboxPrev');
  const lightboxNext = document.getElementById('lightboxNext');

  const copyBuildBtn = document.getElementById('copyBuildBtn');
  const copyBuildLabel = document.getElementById('copyBuildLabel');

  function t(key, vars) {
    let str = (I18N[lang] && I18N[lang][key]) || I18N.ru[key] || key;
    if (vars) {
      Object.entries(vars).forEach(([k, v]) => {
        str = str.replaceAll(`{${k}}`, String(v));
      });
    }
    return str;
  }

  function isDarkActive() {
    const explicit = document.documentElement.getAttribute('data-theme');
    if (explicit === 'dark') return true;
    if (explicit === 'light') return false;
    return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
  }

  function currentAccent() {
    const attr = document.documentElement.getAttribute('data-accent');
    return ACCENTS[attr] ? attr : 'yellow';
  }

  function updateThemeMeta() {
    const accent = ACCENTS[currentAccent()];
    const dark = isDarkActive();
    const amoled = document.documentElement.getAttribute('data-amoled') === 'true';
    metaThemeColor.content = dark ? (amoled ? '#000000' : accent.darkMeta) : accent.lightMeta;
  }

  function updateAccentLabel() {
    const key = currentAccent();
    const entry = ACCENTS[key];
    accentNameEl.textContent = lang === 'en' && entry.nameEn ? entry.nameEn : entry.name;
    accentSwatches.forEach((btn) => {
      const active = btn.dataset.accentPick === key;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-pressed', String(active));
    });
  }

  function setAccent(key) {
    if (!ACCENTS[key]) return;
    document.documentElement.setAttribute('data-accent', key);
    try {
      localStorage.setItem('qohub-accent', key);
    } catch (_) {}
    updateAccentLabel();
    updateThemeMeta();
  }

  function setAmoled(enabled) {
    if (enabled) {
      document.documentElement.setAttribute('data-amoled', 'true');
    } else {
      document.documentElement.removeAttribute('data-amoled');
    }
    amoledToggle.setAttribute('aria-pressed', String(enabled));
    try {
      localStorage.setItem('qohub-amoled', enabled ? 'true' : 'false');
    } catch (_) {}
    updateThemeMeta();
  }

  function applyThemeOverride(target) {
    const sysDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    const sysTheme = sysDark ? 'dark' : 'light';
    if (!target || target === sysTheme) {
      document.documentElement.removeAttribute('data-theme');
      metaColorScheme.content = 'light dark';
      try {
        localStorage.removeItem('qohub-theme');
      } catch (_) {}
    } else {
      document.documentElement.setAttribute('data-theme', target);
      metaColorScheme.content = target;
      try {
        localStorage.setItem('qohub-theme', target);
      } catch (_) {}
    }
    updateThemeMeta();
    updateScreenshots();
    if (lightbox.open) showShotInLightbox(currentShotIndex);
  }

  function updateScreenshots() {
    const suffix = isDarkActive() ? 'dark' : 'light';
    document.querySelectorAll('.shot-card__trigger').forEach((btn) => {
      const idx = Number(btn.dataset.shotIndex);
      const shot = SHOTS[idx];
      if (!shot) return;
      const img = btn.querySelector('img');
      if (img) {
        img.src = `assets/screenshots/${shot.base}-${suffix}.webp`;
      }
    });
  }

  function renderDocPreview() {
    const sample = DOC_SAMPLES[currentDoc] && DOC_SAMPLES[currentDoc][lang];
    if (!sample) return;
    docViewerPath.textContent = sample.path;
    docViewerCode.textContent = sample.body;
    docBtns.forEach((btn) => {
      btn.classList.toggle('is-active', btn.dataset.doc === currentDoc);
    });
  }

  function renderMiniCategories() {
    const cats = [
      { id: 'all', label: t('demo.catAll') },
      { id: 'social', label: t('demo.catSocial') },
      { id: 'edu', label: t('demo.catEdu') },
      { id: 'games', label: t('demo.catGames') },
      { id: 'media', label: t('demo.catMedia') },
    ];
    demoCategoryChips.innerHTML = '';
    cats.forEach((c) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'cat-pill' + (currentCat === c.id ? ' is-active' : '');
      btn.textContent = c.label;
      btn.addEventListener('click', () => {
        currentCat = c.id;
        renderMiniCategories();
        renderMiniApps();
      });
      demoCategoryChips.appendChild(btn);
    });
  }

  function startFakeDownload(appId) {
    if (downloadTimers.has(appId)) {
      clearInterval(downloadTimers.get(appId));
      downloadTimers.delete(appId);
      downloadProgress.delete(appId);
      renderMiniApps();
      return;
    }
    let pct = 8;
    downloadProgress.set(appId, pct);
    renderMiniApps();
    const timer = setInterval(() => {
      pct += Math.floor(14 + Math.random() * 18);
      if (pct >= 100) {
        clearInterval(timer);
        downloadTimers.delete(appId);
        downloadProgress.delete(appId);
        const target = DEMO_APPS.find((a) => a.id === appId);
        if (target) target.status = 'installed';
      } else {
        downloadProgress.set(appId, pct);
      }
      renderMiniApps();
    }, 170);
    downloadTimers.set(appId, timer);
  }

  function renderMiniApps() {
    demoSyncLabel.textContent = syncedNow ? t('demo.syncedJustNow') : t('demo.syncedCache');
    demoSearchWrap.hidden = currentMiniTab !== 'explore';
    demoCategoryChips.hidden = currentMiniTab === 'updates';

    demoAppList.innerHTML = '';

    if (currentMiniTab === 'updates') {
      const installed = DEMO_APPS.filter((a) => a.status === 'installed');
      const banner = document.createElement('div');
      banner.className = 'mini-updates-banner';
      banner.innerHTML = `
        <div class="mini-updates-badge" aria-hidden="true">✓</div>
        <div>
          <strong>${t('demo.allUpToDate')}</strong>
          <span>${t('demo.installedSummary', { count: installed.length })}</span>
        </div>`;
      demoAppList.appendChild(banner);
      installed.forEach((app) => demoAppList.appendChild(createMiniAppCard(app)));
      return;
    }

    const q = searchQuery.trim().toLowerCase();
    const filtered = DEMO_APPS.filter((app) => {
      if (currentMiniTab === 'store' && currentCat !== 'all' && app.cat !== currentCat) return false;
      if (currentMiniTab === 'explore' && currentCat !== 'all' && app.cat !== currentCat) return false;
      if (currentMiniTab === 'explore' && q) {
        const hay = `${app.name} ${app.pkg} ${app.catRu} ${app.catEn} ${app.descRu} ${app.descEn}`.toLowerCase();
        return hay.includes(q);
      }
      return true;
    });

    if (!filtered.length) {
      const empty = document.createElement('div');
      empty.className = 'mini-empty';
      empty.textContent = t('demo.empty');
      demoAppList.appendChild(empty);
      return;
    }

    filtered.forEach((app) => demoAppList.appendChild(createMiniAppCard(app)));
  }

  function createMiniAppCard(app) {
    const card = document.createElement('div');
    card.className = 'mini-app-card';
    const progress = downloadProgress.get(app.id);
    const isDownloading = typeof progress === 'number';
    const isInstalled = app.status === 'installed';
    const cat = lang === 'en' ? app.catEn : app.catRu;
    const size = lang === 'en' ? app.sizeEn : app.size;
    const desc = lang === 'en' ? app.descEn : app.descRu;

    const btnLabel = isDownloading ? `${progress}%` : isInstalled ? t('demo.open') : t('demo.get');
    const btnClass = isDownloading
      ? 'mini-action-btn mini-action-btn--dl'
      : isInstalled
        ? 'mini-action-btn mini-action-btn--open'
        : 'mini-action-btn';

    card.innerHTML = `
      <div class="mini-app-card__top">
        <div class="mini-app-icon ${app.shape}" style="background:${app.color}" aria-hidden="true">${app.letter}</div>
        <div class="mini-app-info">
          <strong>${app.name}</strong>
          <div class="mini-app-meta">${cat} · ★ ${app.stars} · ${size}</div>
          <div class="mini-app-badges">
            ${
              isInstalled
                ? `<span class="mini-badge mini-badge--installed">${t('demo.installed')}</span>`
                : `<span class="mini-badge">${app.version}</span>`
            }
          </div>
        </div>
        <button type="button" class="${btnClass}" data-app-action="${app.id}">${btnLabel}</button>
      </div>
      ${
        isDownloading
          ? `<div class="mini-progress" role="progressbar" aria-valuenow="${progress}" aria-valuemin="0" aria-valuemax="100"><div class="mini-progress__bar" style="width:${progress}%"></div></div>`
          : `<p class="mini-app-desc">${desc}</p>`
      }
    `;

    card.querySelector('[data-app-action]').addEventListener('click', () => {
      if (isInstalled) {
        // Quick toggle demo feedback: gently pulse button
        const btn = card.querySelector('[data-app-action]');
        btn.animate(
          [{ transform: 'scale(1)' }, { transform: 'scale(0.92)' }, { transform: 'scale(1)' }],
          { duration: 220, easing: 'cubic-bezier(0.34, 1.56, 0.64, 1)' }
        );
      } else {
        startFakeDownload(app.id);
      }
    });

    return card;
  }

  function applyLanguage(nextLang) {
    lang = nextLang === 'en' ? 'en' : 'ru';
    document.documentElement.lang = lang;
    document.title = t('pageTitle');
    langLabel.textContent = lang === 'ru' ? 'EN' : 'RU';

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.dataset.i18n;
      el.innerHTML = t(key, { version: latestVersion });
    });
    document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
      el.placeholder = t(el.dataset.i18nPlaceholder);
    });

    updateAccentLabel();
    renderMiniCategories();
    renderMiniApps();
    renderDocPreview();
    if (lightbox.open) showShotInLightbox(currentShotIndex);

    try {
      localStorage.setItem('qohub-lang', lang);
    } catch (_) {}
  }

  function selectLabTab(tabId, focusTab = false) {
    labTabs.forEach((tab) => {
      const active = tab.dataset.tab === tabId;
      tab.setAttribute('aria-selected', String(active));
      if (active && focusTab) tab.focus();
    });
    labPanels.forEach((panel) => {
      const match = panel.id === `panel-${tabId}`;
      if (match) {
        panel.removeAttribute('hidden');
      } else {
        panel.setAttribute('hidden', 'until-found');
      }
    });
  }

  function showShotInLightbox(idx) {
    currentShotIndex = (idx + SHOTS.length) % SHOTS.length;
    const shot = SHOTS[currentShotIndex];
    const suffix = isDarkActive() ? 'dark' : 'light';
    lightboxImg.src = `assets/screenshots/${shot.base}-${suffix}.webp`;
    lightboxImg.alt = t(shot.titleKey);
    lightboxTitle.textContent = t(shot.titleKey);
    lightboxDesc.textContent = t(shot.descKey);
  }

  // Event bindings
  langToggle.addEventListener('click', () => {
    applyLanguage(lang === 'ru' ? 'en' : 'ru');
  });

  themeToggle.addEventListener('click', () => {
    applyThemeOverride(isDarkActive() ? 'light' : 'dark');
  });

  accentCycleBtn.addEventListener('click', () => {
    const idx = ACCENT_ORDER.indexOf(currentAccent());
    setAccent(ACCENT_ORDER[(idx + 1) % ACCENT_ORDER.length]);
  });

  accentSwatches.forEach((btn) => {
    btn.addEventListener('click', () => setAccent(btn.dataset.accentPick));
  });

  amoledToggle.addEventListener('click', () => {
    const next = amoledToggle.getAttribute('aria-pressed') !== 'true';
    setAmoled(next);
  });

  demoRefreshBtn.addEventListener('click', () => {
    demoRefreshBtn.classList.remove('is-spinning');
    void demoRefreshBtn.offsetWidth;
    demoRefreshBtn.classList.add('is-spinning');
    syncedNow = true;
    renderMiniApps();
  });

  demoSearchInput.addEventListener('input', (e) => {
    searchQuery = e.target.value;
    renderMiniApps();
  });

  miniNavBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      currentMiniTab = btn.dataset.miniTab;
      miniNavBtns.forEach((b) => {
        const active = b === btn;
        b.classList.toggle('is-active', active);
        b.setAttribute('aria-selected', String(active));
      });
      renderMiniApps();
    });
  });

  // Accessible tabs with keyboard arrows & find-in-page beforematch support
  labTabs.forEach((tab, idx) => {
    tab.addEventListener('click', () => selectLabTab(tab.dataset.tab));
    tab.addEventListener('keydown', (e) => {
      let nextIdx = idx;
      if (e.key === 'ArrowRight') nextIdx = (idx + 1) % labTabs.length;
      else if (e.key === 'ArrowLeft') nextIdx = (idx - 1 + labTabs.length) % labTabs.length;
      else if (e.key === 'Home') nextIdx = 0;
      else if (e.key === 'End') nextIdx = labTabs.length - 1;
      else return;
      e.preventDefault();
      selectLabTab(labTabs[nextIdx].dataset.tab, true);
    });
  });

  labPanels.forEach((panel) => {
    panel.addEventListener('beforematch', () => {
      const tabId = panel.id.replace('panel-', '');
      selectLabTab(tabId);
    });
  });

  docBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      currentDoc = btn.dataset.doc;
      renderDocPreview();
    });
  });

  // Lightbox
  document.querySelectorAll('.shot-card__trigger').forEach((btn) => {
    btn.addEventListener('click', () => {
      showShotInLightbox(Number(btn.dataset.shotIndex));
      lightbox.showModal();
    });
  });
  lightboxClose.addEventListener('click', () => lightbox.close());
  lightboxPrev.addEventListener('click', () => showShotInLightbox(currentShotIndex - 1));
  lightboxNext.addEventListener('click', () => showShotInLightbox(currentShotIndex + 1));

  // Fallback light-dismiss for browsers without <dialog closedby="any"> (e.g., Safari)
  if (!('closedBy' in HTMLDialogElement.prototype)) {
    lightbox.addEventListener('click', (event) => {
      if (event.target !== lightbox) return;
      const rect = lightbox.getBoundingClientRect();
      const inside =
        rect.top <= event.clientY &&
        event.clientY <= rect.top + rect.height &&
        rect.left <= event.clientX &&
        event.clientX <= rect.left + rect.width;
      if (!inside) lightbox.close();
    });
  }

  lightbox.addEventListener('keydown', (e) => {
    if (e.key === 'ArrowLeft') showShotInLightbox(currentShotIndex - 1);
    else if (e.key === 'ArrowRight') showShotInLightbox(currentShotIndex + 1);
  });

  // Copy build command
  copyBuildBtn.addEventListener('click', async () => {
    const cmd = 'git clone https://github.com/semyqofu/qohub.git && cd qohub && ./gradlew assembleRelease';
    try {
      await navigator.clipboard.writeText(cmd);
      copyBuildLabel.textContent = t('dl.copied');
      setTimeout(() => {
        copyBuildLabel.textContent = t('dl.copyBtn');
      }, 2000);
    } catch (_) {
      copyBuildLabel.textContent = cmd;
    }
  });

  // Sync system scheme changes & cross-tab storage
  if (window.matchMedia) {
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
      if (!document.documentElement.getAttribute('data-theme')) {
        updateThemeMeta();
        updateScreenshots();
        if (lightbox.open) showShotInLightbox(currentShotIndex);
      }
    });
  }

  window.addEventListener('storage', (e) => {
    if (e.key === 'qohub-theme') {
      if (e.newValue === 'light' || e.newValue === 'dark') {
        document.documentElement.setAttribute('data-theme', e.newValue);
        metaColorScheme.content = e.newValue;
      } else {
        document.documentElement.removeAttribute('data-theme');
        metaColorScheme.content = 'light dark';
      }
      updateThemeMeta();
      updateScreenshots();
    } else if (e.key === 'qohub-accent' && e.newValue) {
      setAccent(e.newValue);
    } else if (e.key === 'qohub-amoled') {
      setAmoled(e.newValue === 'true');
    }
  });

  // Live GitHub latest release version sync (graceful fallback to v1.0.0)
  fetch('https://api.github.com/repos/semyqofu/qohub/releases/latest', {
    headers: { Accept: 'application/vnd.github+json' },
  })
    .then((res) => (res.ok ? res.json() : null))
    .then((data) => {
      if (!data || !data.tag_name) return;
      latestVersion = data.tag_name;
      document.querySelectorAll('[data-latest-version]').forEach((el) => {
        el.textContent = latestVersion;
      });
      const apkAsset = Array.isArray(data.assets)
        ? data.assets.find((a) => typeof a.name === 'string' && a.name.endsWith('.apk'))
        : null;
      if (apkAsset && apkAsset.browser_download_url) {
        const dlBtn = document.getElementById('apkDownloadBtn');
        if (dlBtn) {
          dlBtn.href = apkAsset.browser_download_url;
          dlBtn.download = apkAsset.name;
        }
      }
      const eyebrow = document.querySelector('[data-i18n="hero.eyebrow"]');
      if (eyebrow) eyebrow.textContent = t('hero.eyebrow', { version: latestVersion });
    })
    .catch(() => {});

  // Init
  try {
    const savedLang = localStorage.getItem('qohub-lang');
    const initialLang =
      savedLang === 'en' || savedLang === 'ru'
        ? savedLang
        : (navigator.language || 'ru').toLowerCase().startsWith('ru')
          ? 'ru'
          : 'en';
    const initialAmoled = localStorage.getItem('qohub-amoled') === 'true';
    amoledToggle.setAttribute('aria-pressed', String(initialAmoled));
    applyLanguage(initialLang);
  } catch (_) {
    applyLanguage('ru');
  }
  updateThemeMeta();
  updateScreenshots();
})();
