package com.semyqofu.qohub.data.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.semyqofu.qohub.data.model.GitHubRelease
import com.semyqofu.qohub.data.model.GitHubRepo
import com.semyqofu.qohub.data.model.GitHubUser
import com.semyqofu.qohub.data.model.LocalizedDocs
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.EnglishStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class GitHubRateLimitException(message: String) : IOException(message)

data class CatalogFetchResult(
    val user: GitHubUser,
    val apps: List<StoreApp>,
    val rateLimitRemaining: Int?
)

class GitHubApiClient(
    private val client: OkHttpClient = createDefaultClient(),
    private val gson: Gson = Gson()
) {
    private val applicationIdRegex = Regex("""applicationId\s*=\s*"([A-Za-z0-9._]+)""")
    private val applicationIdGroovyRegex = Regex("""applicationId\s+["']([A-Za-z0-9._]+)["']""")

    suspend fun fetchCatalog(
        username: String,
        token: String = "",
        strings: AppStrings = EnglishStrings
    ): CatalogFetchResult = withContext(Dispatchers.IO) {
        val cleanUser = username.trim().ifBlank { "semyqofu" }
        val userResponse = executeGet(
            url = "https://api.github.com/users/$cleanUser",
            token = token,
            strings = strings
        )
        val user = gson.fromJson(userResponse.body, GitHubUser::class.java)

        val reposResponse = executeGet(
            url = "https://api.github.com/users/$cleanUser/repos?per_page=100&sort=updated",
            token = token,
            strings = strings
        )
        val repoListType = object : TypeToken<List<GitHubRepo>>() {}.type
        val repos: List<GitHubRepo> = gson.fromJson(reposResponse.body, repoListType) ?: emptyList()

        val remaining = reposResponse.rateLimitRemaining ?: userResponse.rateLimitRemaining

        val apps = coroutineScope {
            repos
                .filterNot { it.archived }
                .map { repo ->
                    async {
                        val releases = runCatching {
                            fetchReleases(cleanUser, repo.name, token)
                        }.getOrDefault(emptyList())

                        val known = KnownAppsCatalog.find(repo.name)
                        val isLikelyAndroid = known != null ||
                            releases.any { it.primaryApk != null } ||
                            repo.language.equals("Kotlin", ignoreCase = true)

                        val packageId = known?.packageId
                            ?: if (isLikelyAndroid && !repo.name.equals("qohub", ignoreCase = true)) {
                                runCatching {
                                    resolveApplicationId(cleanUser, repo, token)
                                }.getOrNull()
                            } else null

                        val docs = fetchLocalizedDocs(cleanUser, repo)

                        StoreApp(
                            repo = repo,
                            displayName = KnownAppsCatalog.inferDisplayName(repo),
                            summary = KnownAppsCatalog.inferSummary(repo),
                            category = KnownAppsCatalog.inferCategory(repo),
                            packageId = packageId,
                            iconUrl = known?.iconUrl,
                            siteUrl = known?.siteUrl ?: repo.homepage?.takeIf { it.startsWith("http") },
                            lightScreenshots = known?.fullLightScreenshots ?: emptyList(),
                            darkScreenshots = known?.fullDarkScreenshots ?: emptyList(),
                            accentHex = known?.accentHex ?: KnownAppsCatalog.fallbackAccent(repo.name),
                            releases = releases.sortedByDescending { it.publishedAt.orEmpty() },
                            isFeatured = known?.featured ?: false,
                            docs = docs
                        )
                    }
                }
                .awaitAll()
                .sortedWith(
                    compareByDescending<StoreApp> { it.hasApkRelease }
                        .thenByDescending { it.isFeatured }
                        .thenByDescending { it.latestRelease?.publishedAt ?: it.repo.pushedAt.orEmpty() }
                )
        }

        CatalogFetchResult(
            user = user,
            apps = apps,
            rateLimitRemaining = remaining
        )
    }

    private fun fetchReleases(owner: String, repo: String, token: String): List<GitHubRelease> {
        val response = executeGet(
            url = "https://api.github.com/repos/$owner/$repo/releases?per_page=15",
            token = token
        )
        val type = object : TypeToken<List<GitHubRelease>>() {}.type
        return (gson.fromJson<List<GitHubRelease>>(response.body, type) ?: emptyList())
            .filterNot { it.draft }
    }

    /**
     * Fetches localized markdown docs from raw.githubusercontent.com (does not consume
     * the GitHub REST API rate limit).
     */
    private suspend fun fetchLocalizedDocs(owner: String, repo: GitHubRepo): LocalizedDocs? =
        coroutineScope {
            val branch = repo.defaultBranch.ifBlank { "main" }
            val descEn = async { fetchRawMarkdown(owner, repo.name, branch, listOf("description.md"), maxChars = 4_000) }
            val descRu = async { fetchRawMarkdown(owner, repo.name, branch, listOf("description.ru.md"), maxChars = 4_000) }
            val whatsNewEn = async { fetchRawMarkdown(owner, repo.name, branch, listOf("whatsnew.md"), maxChars = 16_000) }
            val whatsNewRu = async { fetchRawMarkdown(owner, repo.name, branch, listOf("whatsnew.ru.md"), maxChars = 16_000) }
            val readmeEn = async { fetchRawMarkdown(owner, repo.name, branch, listOf("readme.md", "README.md"), maxChars = 64_000) }
            val readmeRu = async { fetchRawMarkdown(owner, repo.name, branch, listOf("readme.ru.md", "README.ru.md"), maxChars = 64_000) }

            val docs = LocalizedDocs(
                descriptionEn = descEn.await(),
                descriptionRu = descRu.await(),
                readmeEn = readmeEn.await(),
                readmeRu = readmeRu.await(),
                whatsNewEn = whatsNewEn.await(),
                whatsNewRu = whatsNewRu.await()
            )
            docs.takeIf {
                !it.descriptionEn.isNullOrBlank() ||
                    !it.descriptionRu.isNullOrBlank() ||
                    !it.readmeEn.isNullOrBlank() ||
                    !it.readmeRu.isNullOrBlank() ||
                    !it.whatsNewEn.isNullOrBlank() ||
                    !it.whatsNewRu.isNullOrBlank()
            }
        }

    private fun fetchRawMarkdown(
        owner: String,
        repoName: String,
        branch: String,
        candidates: List<String>,
        maxChars: Int
    ): String? {
        for (fileName in candidates) {
            val url = "https://raw.githubusercontent.com/$owner/$repoName/$branch/$fileName"
            val text = runCatching {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "qohub-android/1.0")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body.string().trim()
                    if (body.isBlank()) null else body.take(maxChars)
                }
            }.getOrNull()
            if (text != null) return text
        }
        return null
    }

    private fun resolveApplicationId(owner: String, repo: GitHubRepo, token: String): String? {
        val candidates = listOf("app/build.gradle.kts", "app/build.gradle")
        for (path in candidates) {
            val content = runCatching {
                val resp = executeGet(
                    url = "https://api.github.com/repos/$owner/${repo.name}/contents/$path?ref=${repo.defaultBranch}",
                    token = token
                )
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val json: Map<String, Any> = gson.fromJson(resp.body, mapType)
                val encoded = (json["content"] as? String)?.replace("\n", "")?.replace("\r", "")
                    ?: return@runCatching null
                String(android.util.Base64.decode(encoded, android.util.Base64.DEFAULT))
            }.getOrNull() ?: continue

            applicationIdRegex.find(content)?.groupValues?.getOrNull(1)?.let { return it }
            applicationIdGroovyRegex.find(content)?.groupValues?.getOrNull(1)?.let { return it }
        }
        return null
    }

    private data class HttpResponseData(
        val body: String,
        val rateLimitRemaining: Int?
    )

    private fun executeGet(
        url: String,
        token: String,
        strings: AppStrings = EnglishStrings
    ): HttpResponseData {
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "qohub-android/1.0")
            .header("X-GitHub-Api-Version", "2022-11-28")

        val cleanToken = token.trim()
        if (cleanToken.isNotEmpty()) {
            builder.header("Authorization", "Bearer $cleanToken")
        }

        client.newCall(builder.build()).execute().use { response ->
            val remaining = response.header("X-RateLimit-Remaining")?.toIntOrNull()
            if (response.code == 403 && remaining == 0) {
                throw GitHubRateLimitException(strings.rateLimitError)
            }
            if (response.code == 404) {
                throw IOException(strings.resourceNotFound404)
            }
            if (!response.isSuccessful) {
                throw IOException(strings.githubApiHttpError(response.code))
            }
            val body = response.body.string()
            return HttpResponseData(body = body, rateLimitRemaining = remaining)
        }
    }

    companion object {
        fun createDefaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
