package com.semyqofu.qohub.data.remote

import com.semyqofu.qohub.data.model.AppCategory
import com.semyqofu.qohub.data.model.GitHubRepo
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.ResolvedLanguage

data class KnownAppMetadata(
    val displayName: String,
    val summary: String,
    val summaryEn: String,
    val category: AppCategory,
    val packageId: String,
    val siteSlug: String,
    val accentHex: Long,
    val lightScreenshots: List<String>,
    val darkScreenshots: List<String>,
    val featured: Boolean = false
) {
    val siteUrl: String get() = "https://semyqofu.github.io/$siteSlug/"
    val iconUrl: String get() = "${siteUrl}assets/favicon.svg"
    val fullLightScreenshots: List<String> get() = lightScreenshots.map { "${siteUrl}assets/screenshots/$it" }
    val fullDarkScreenshots: List<String> get() = darkScreenshots.map { "${siteUrl}assets/screenshots/$it" }
}

/**
 * Curated store metadata for semyqofu's published Android apps.
 * Live release tags, APK downloads, stars, descriptions, and any new GitHub repos
 * are always fetched dynamically from the GitHub API.
 */
object KnownAppsCatalog {

    private val knownByRepoName: Map<String, KnownAppMetadata> = mapOf(
        "qohub" to KnownAppMetadata(
            displayName = "qohub",
            summary = "Личный Android-магазин приложений semyqofu в дизайне Material 3 Expressive: живые релизы с GitHub, установка APK, обновления и локализация.",
            summaryEn = "Personal Android app store for semyqofu's GitHub projects in Material 3 Expressive: live releases, APK installer, updates tracking, and localization.",
            category = AppCategory.UTILITIES,
            packageId = "com.semyqofu.qohub",
            siteSlug = "qohub",
            accentHex = 0xFF4C4AD8,
            lightScreenshots = listOf(
                "screen-store-light.webp",
                "screen-explore-light.webp",
                "screen-detail-light.webp",
                "screen-updates-light.webp",
                "screen-settings-light.webp"
            ),
            darkScreenshots = listOf(
                "screen-store-dark.webp",
                "screen-explore-dark.webp",
                "screen-detail-dark.webp",
                "screen-updates-dark.webp",
                "screen-settings-dark.webp"
            ),
            featured = true
        ),
        "secuex" to KnownAppMetadata(
            displayName = "Secuex",
            summary = "Чистый Kotlin-клиент Matrix с E2EE (Olm/Megolm), офлайн-транскрипцией голоса, папками чатов и tuned LRA-хаптикой в стиле M3E.",
            summaryEn = "Pure-Kotlin Matrix client with E2EE (Olm/Megolm), offline voice transcription, chat folders, and tuned LRA haptics in Material 3 Expressive.",
            category = AppCategory.SOCIAL,
            packageId = "com.semyqofu.secuex",
            siteSlug = "secuex",
            accentHex = 0xFF4C4AD8,
            lightScreenshots = listOf(
                "screen-rooms-light.webp",
                "screen-chat-light.webp",
                "screen-newchat-light.webp"
            ),
            darkScreenshots = listOf(
                "screen-rooms-dark.webp",
                "screen-chat-dark.webp",
                "screen-newchat-dark.webp"
            ),
            featured = true
        ),
        "exschool" to KnownAppMetadata(
            displayName = "Exschool",
            summary = "Лёгкий клиент для электронного дневника «Моя школа» (gosuslugi.ru/school): оценки, расписание и домашние задания в Material 3 Expressive.",
            summaryEn = "Lightweight Android client for the \"My School\" diary (gosuslugi.ru/school): grades, schedule, and homework in Material 3 Expressive.",
            category = AppCategory.EDUCATION,
            packageId = "com.semyqofu.exschool",
            siteSlug = "exschool",
            accentHex = 0xFFE67E22,
            lightScreenshots = listOf(
                "screen-marks-light.webp",
                "screen-schedule-light.webp",
                "screen-homeworks-light.webp",
                "screen-settings-light.webp"
            ),
            darkScreenshots = listOf(
                "screen-marks-dark.webp",
                "screen-schedule-dark.webp",
                "screen-homeworks-dark.webp",
                "screen-settings-dark.webp"
            ),
            featured = true
        ),
        "exprule" to KnownAppMetadata(
            displayName = "Exprule",
            summary = "Современный просмотрщик ленты Rule34 на Jetpack Compose и M3E: авторизация по API, автодополнение тегов, плеер GIF/видео и загрузки.",
            summaryEn = "Modern Rule34 viewer built with Jetpack Compose & M3E: API login, tag autocomplete, fullscreen image/GIF/video viewer, and downloads.",
            category = AppCategory.MEDIA,
            packageId = "com.semyqofu.exprule",
            siteSlug = "exprule",
            accentHex = 0xFF3E8E26,
            lightScreenshots = listOf(
                "screen-feed-light.webp",
                "screen-search-light.webp",
                "screen-favorites-light.webp",
                "screen-settings-light.webp"
            ),
            darkScreenshots = listOf(
                "screen-feed-dark.webp",
                "screen-search-dark.webp",
                "screen-favorites-dark.webp",
                "screen-settings-dark.webp"
            ),
            featured = false
        ),
        "aliasyou" to KnownAppMetadata(
            displayName = "Alias You",
            summary = "Современная игра Alias для компании в дизайне Material 3 с генерацией слов на базе Google Gemini AI и тактильным откликом.",
            summaryEn = "Modern Alias party game in Material 3 design with dynamic word generation powered by Google Gemini AI and crisp haptics.",
            category = AppCategory.GAMES,
            packageId = "com.semyqofu.aliasyou",
            siteSlug = "AliasYou",
            accentHex = 0xFF1E9E63,
            lightScreenshots = listOf(
                "screen-game-ru-light.webp",
                "screen-setup-ru-light.webp",
                "screen-ready-ru-light.webp",
                "screen-gameover-ru-light.webp"
            ),
            darkScreenshots = listOf(
                "screen-game-ru-dark.webp",
                "screen-setup-ru-dark.webp",
                "screen-ready-ru-dark.webp",
                "screen-gameover-ru-dark.webp"
            ),
            featured = true
        )
    )

    fun find(repoName: String): KnownAppMetadata? =
        knownByRepoName[repoName.lowercase()]

    fun knownPackageIds(): List<String> =
        knownByRepoName.values.map { it.packageId }

    fun inferDisplayName(repo: GitHubRepo): String {
        val known = find(repo.name)
        if (known != null) return known.displayName
        return repo.name
            .replace('-', ' ')
            .replace('_', ' ')
            .replaceFirstChar { it.uppercaseChar() }
    }

    fun inferCategory(repo: GitHubRepo): AppCategory {
        val known = find(repo.name)
        if (known != null) return known.category
        val haystack = "${repo.name} ${repo.description.orEmpty()} ${repo.topics.joinToString(" ")}".lowercase()
        return when {
            listOf("chat", "matrix", "telegram", "messenger", "social").any { it in haystack } -> AppCategory.SOCIAL
            listOf("game", "alias", "quiz", "play").any { it in haystack } -> AppCategory.GAMES
            listOf("school", "study", "diary", "edu", "учёб", "дневник", "школ").any { it in haystack } -> AppCategory.EDUCATION
            listOf("video", "image", "photo", "music", "viewer", "anime", "player", "media").any { it in haystack } -> AppCategory.MEDIA
            listOf("tool", "util", "weather", "hyprland", "cli", "widget", "hub").any { it in haystack } -> AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    fun inferSummary(repo: GitHubRepo): String {
        val known = find(repo.name)
        if (known != null) return known.summary
        val desc = repo.description?.trim()
        if (!desc.isNullOrBlank()) return desc
        return "Проект от ${repo.fullName.substringBefore('/')} на GitHub (${repo.language ?: "код"})."
    }

    fun localizedSummary(app: StoreApp, strings: AppStrings): String {
        val docDesc = when (strings.lang) {
            ResolvedLanguage.RU -> app.docs?.descriptionRu?.trim()?.takeIf { it.isNotEmpty() }
            ResolvedLanguage.EN -> app.docs?.descriptionEn?.trim()?.takeIf { it.isNotEmpty() }
        }
        if (docDesc != null) return cleanDocSummary(docDesc)

        val known = find(app.repo.name)
        if (known != null) {
            return if (strings.lang == ResolvedLanguage.EN) known.summaryEn else known.summary
        }

        val fallbackDoc = app.docs?.descriptionFor(strings.lang)?.trim()?.takeIf { it.isNotEmpty() }
        if (fallbackDoc != null) return cleanDocSummary(fallbackDoc)

        val desc = app.repo.description?.trim()
        if (!desc.isNullOrBlank()) return desc
        return strings.fallbackProjectSummary(
            app.repo.fullName.substringBefore('/'),
            app.repo.language ?: if (strings.lang == ResolvedLanguage.EN) "code" else "код"
        )
    }

    /**
     * Resolves localized "What's New" markdown text with preference order:
     * exact-language whatsnew file -> GitHub release body -> opposite-language whatsnew file.
     */
    fun localizedWhatsNew(app: StoreApp, strings: AppStrings): String? {
        val exactWhatsNew = when (strings.lang) {
            ResolvedLanguage.RU -> app.docs?.whatsNewRu?.takeIf { it.isNotBlank() }
            ResolvedLanguage.EN -> app.docs?.whatsNewEn?.takeIf { it.isNotBlank() }
        }
        if (exactWhatsNew != null) return exactWhatsNew

        val releaseBody = app.latestRelease?.body?.takeIf { it.isNotBlank() }
        if (releaseBody != null) return releaseBody

        return app.docs?.whatsNewFor(strings.lang)
    }

    private fun cleanDocSummary(markdown: String): String {
        return markdown
            .replace("\r\n", "\n")
            .lines()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("#") &&
                    !line.startsWith("<") &&
                    !line.startsWith("![")
            }
            .joinToString(" ") { line ->
                line.replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1")
                    .replace("**", "")
                    .replace("__", "")
                    .replace("`", "")
                    .trim()
            }
            .trim()
            .ifBlank { markdown.trim() }
    }

    fun fallbackAccent(repoName: String): Long {
        val palette = listOf(
            0xFF4C4AD8L,
            0xFF008B86L,
            0xFF3E8E26L,
            0xFF9C3869L,
            0xFFE67E22L,
            0xFF006495L
        )
        val idx = kotlin.math.abs(repoName.lowercase().hashCode()) % palette.size
        return palette[idx]
    }
}
