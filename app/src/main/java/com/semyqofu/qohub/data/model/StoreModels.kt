package com.semyqofu.qohub.data.model

import com.google.gson.annotations.SerializedName
import com.semyqofu.qohub.ui.i18n.AppLanguage
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.ResolvedLanguage
import com.semyqofu.qohub.ui.theme.ThemeMode
import com.semyqofu.qohub.ui.theme.ThemePalette

data class GitHubUser(
    val login: String = "semyqofu",
    val name: String? = null,
    val bio: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("html_url") val htmlUrl: String? = null,
    @SerializedName("public_repos") val publicRepos: Int = 0,
    val followers: Int = 0
)

data class GitHubLicense(
    @SerializedName("spdx_id") val spdxId: String? = null,
    val name: String? = null
)

data class GitHubRepo(
    val id: Long = 0,
    val name: String = "",
    @SerializedName("full_name") val fullName: String = "",
    val description: String? = null,
    @SerializedName("html_url") val htmlUrl: String = "",
    val homepage: String? = null,
    val language: String? = null,
    @SerializedName("stargazers_count") val stargazersCount: Int = 0,
    @SerializedName("forks_count") val forksCount: Int = 0,
    @SerializedName("open_issues_count") val openIssuesCount: Int = 0,
    val fork: Boolean = false,
    val archived: Boolean = false,
    @SerializedName("default_branch") val defaultBranch: String = "main",
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("pushed_at") val pushedAt: String? = null,
    val topics: List<String> = emptyList(),
    val license: GitHubLicense? = null
)

data class GitHubAsset(
    val id: Long = 0,
    val name: String = "",
    val size: Long = 0L,
    @SerializedName("download_count") val downloadCount: Int = 0,
    @SerializedName("content_type") val contentType: String? = null,
    @SerializedName("browser_download_url") val browserDownloadUrl: String = ""
) {
    val isApk: Boolean get() = name.endsWith(".apk", ignoreCase = true)
}

data class GitHubRelease(
    val id: Long = 0,
    @SerializedName("tag_name") val tagName: String = "",
    val name: String? = null,
    val body: String? = null,
    val prerelease: Boolean = false,
    val draft: Boolean = false,
    @SerializedName("published_at") val publishedAt: String? = null,
    @SerializedName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAsset> = emptyList()
) {
    val primaryApk: GitHubAsset?
        get() = assets.firstOrNull { it.isApk && it.name.contains("release", ignoreCase = true) }
            ?: assets.firstOrNull { it.isApk }

    val totalApkDownloads: Int
        get() = assets.filter { it.isApk }.sumOf { it.downloadCount }
}

enum class AppCategory(val label: String) {
    ALL("Все"),
    SOCIAL("Общение"),
    UTILITIES("Утилиты"),
    GAMES("Игры"),
    MEDIA("Медиа"),
    EDUCATION("Учёба"),
    OTHER("Другое")
}

enum class InstallStatus {
    NOT_INSTALLED,
    INSTALLED_UP_TO_DATE,
    UPDATE_AVAILABLE
}

data class LocalizedDocs(
    val descriptionEn: String? = null,
    val descriptionRu: String? = null,
    val readmeEn: String? = null,
    val readmeRu: String? = null,
    val whatsNewEn: String? = null,
    val whatsNewRu: String? = null
) {
    fun descriptionFor(language: ResolvedLanguage): String? = when (language) {
        ResolvedLanguage.RU -> descriptionRu?.ifBlank { null } ?: descriptionEn?.ifBlank { null }
        ResolvedLanguage.EN -> descriptionEn?.ifBlank { null } ?: descriptionRu?.ifBlank { null }
    }

    fun readmeFor(language: ResolvedLanguage): String? = when (language) {
        ResolvedLanguage.RU -> readmeRu?.ifBlank { null } ?: readmeEn?.ifBlank { null }
        ResolvedLanguage.EN -> readmeEn?.ifBlank { null } ?: readmeRu?.ifBlank { null }
    }

    fun whatsNewFor(language: ResolvedLanguage): String? = when (language) {
        ResolvedLanguage.RU -> whatsNewRu?.ifBlank { null } ?: whatsNewEn?.ifBlank { null }
        ResolvedLanguage.EN -> whatsNewEn?.ifBlank { null } ?: whatsNewRu?.ifBlank { null }
    }

    fun hasLocalizedWhatsNew(language: ResolvedLanguage): Boolean = when (language) {
        ResolvedLanguage.RU -> !whatsNewRu.isNullOrBlank()
        ResolvedLanguage.EN -> !whatsNewEn.isNullOrBlank()
    }
}

data class StoreApp(
    val repo: GitHubRepo,
    val displayName: String,
    val summary: String,
    val category: AppCategory,
    val packageId: String? = null,
    val iconUrl: String? = null,
    val siteUrl: String? = null,
    val lightScreenshots: List<String> = emptyList(),
    val darkScreenshots: List<String> = emptyList(),
    val accentHex: Long? = null,
    val releases: List<GitHubRelease> = emptyList(),
    val isFeatured: Boolean = false,
    val installedVersion: String? = null,
    val installedVersionCode: Long? = null,
    val docs: LocalizedDocs? = null
) {
    val id: String get() = repo.fullName.ifBlank { repo.name }

    val latestRelease: GitHubRelease?
        get() = releases.firstOrNull { !it.draft && it.primaryApk != null }
            ?: releases.firstOrNull { !it.draft }

    val latestApk: GitHubAsset? get() = latestRelease?.primaryApk

    val hasApkRelease: Boolean get() = latestApk != null

    val isAndroidApp: Boolean
        get() = hasApkRelease || packageId != null || repo.language.equals("Kotlin", ignoreCase = true)

    val latestVersionName: String?
        get() = latestRelease?.tagName?.trim()?.ifBlank { null }

    val totalDownloads: Int
        get() = releases.sumOf { it.totalApkDownloads }

    val installStatus: InstallStatus
        get() {
            val installed = installedVersion ?: return InstallStatus.NOT_INSTALLED
            val latest = latestVersionName ?: return InstallStatus.INSTALLED_UP_TO_DATE
            return if (VersionComparator.isNewer(latest, installed)) {
                InstallStatus.UPDATE_AVAILABLE
            } else {
                InstallStatus.INSTALLED_UP_TO_DATE
            }
        }

    fun screenshotsForTheme(
        darkTheme: Boolean,
        language: ResolvedLanguage = ResolvedLanguage.RU
    ): List<String> {
        val raw = if (darkTheme) {
            darkScreenshots.ifEmpty { lightScreenshots }
        } else {
            lightScreenshots.ifEmpty { darkScreenshots }
        }
        return if (language == ResolvedLanguage.EN) {
            raw.map { it.replace("-ru-", "-en-") }
        } else {
            raw
        }
    }
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(
        val appId: String,
        val releaseTag: String,
        val bytesRead: Long,
        val totalBytes: Long
    ) : DownloadState {
        val progress: Float
            get() = if (totalBytes > 0L) (bytesRead.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else -1f
    }

    data class Ready(
        val appId: String,
        val releaseTag: String,
        val filePath: String
    ) : DownloadState

    data class Error(
        val appId: String,
        val releaseTag: String,
        val message: String
    ) : DownloadState
}

data class CachedApk(
    val fileName: String,
    val filePath: String,
    val repoName: String,
    val releaseTag: String,
    val sizeBytes: Long,
    val lastModified: Long
)

data class StoreSettings(
    val githubUsername: String = "semyqofu",
    val githubToken: String = "",
    val githubOAuthClientId: String = "",
    val authUser: GitHubUser? = null,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val palette: ThemePalette = ThemePalette.INDIGO_HUB,
    val amoledDark: Boolean = false,
    val autoDeleteApkAfterInstall: Boolean = true,
    val showOtherProjects: Boolean = true,
    val autoCheckUpdatesOnLaunch: Boolean = true
)

data class CachedCatalog(
    val username: String = "semyqofu",
    val user: GitHubUser? = null,
    val apps: List<StoreApp> = emptyList(),
    val syncedAtMillis: Long = 0L
)

object VersionComparator {
    private val versionRegex = Regex("""(\d+)""")

    fun normalize(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .trim()
    }

    fun isNewer(candidate: String, current: String): Boolean {
        return compare(candidate, current) > 0
    }

    fun compare(a: String, b: String): Int {
        val normA = normalize(a)
        val normB = normalize(b)
        val partsA = versionRegex.findAll(normA).mapNotNull { it.value.toIntOrNull() }.toList()
        val partsB = versionRegex.findAll(normB).mapNotNull { it.value.toIntOrNull() }.toList()
        if (partsA.isEmpty() || partsB.isEmpty()) {
            return normA.compareTo(normB, ignoreCase = true)
        }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
