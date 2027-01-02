package com.semyqofu.qohub.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import coil.annotation.ExperimentalCoilApi
import com.semyqofu.qohub.BuildConfig
import com.semyqofu.qohub.QohubApplication
import com.semyqofu.qohub.data.remote.GitHubOAuthDeviceClient
import com.semyqofu.qohub.data.remote.KnownAppsCatalog
import kotlinx.coroutines.Job
import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.resolveLanguage
import com.semyqofu.qohub.ui.i18n.stringsFor
import com.semyqofu.qohub.data.install.ApkInstaller
import com.semyqofu.qohub.data.install.InstallLaunchResult
import com.semyqofu.qohub.data.install.InstalledAppsMonitor
import com.semyqofu.qohub.data.local.QohubStorage
import com.semyqofu.qohub.data.model.AppCategory
import com.semyqofu.qohub.data.model.CachedApk
import com.semyqofu.qohub.data.model.CachedCatalog
import com.semyqofu.qohub.data.model.DownloadState
import com.semyqofu.qohub.data.model.GitHubRelease
import com.semyqofu.qohub.data.model.GitHubUser
import com.semyqofu.qohub.data.model.InstallStatus
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.data.model.StoreSettings
import com.semyqofu.qohub.data.remote.GitHubApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class AppTab(val title: String) {
    STORE("Витрина"),
    EXPLORE("Обзор"),
    UPDATES("Обновления"),
    SETTINGS("Настройки")
}

enum class ExploreFilter(val label: String) {
    ALL("Все"),
    ANDROID("Android"),
    INSTALLED("Установлены"),
    UPDATES("Обновления"),
    OTHER("Другое")
}

sealed interface UiEvent {
    data class Snackbar(val message: String) : UiEvent
    data class OpenUrl(val url: String) : UiEvent
    data class ShareText(val text: String, val title: String) : UiEvent
}

data class PendingInstallPermission(
    val apkFilePath: String,
    val appDisplayName: String
)

data class ScreenshotViewerState(
    val urls: List<String>,
    val initialIndex: Int,
    val appName: String
)

sealed interface OAuthDeviceUiState {
    data object Idle : OAuthDeviceUiState
    data object NeedsClientId : OAuthDeviceUiState
    data object RequestingCode : OAuthDeviceUiState
    data class WaitingForUser(
        val userCode: String,
        val verificationUri: String
    ) : OAuthDeviceUiState
    data class Error(val message: String) : OAuthDeviceUiState
}

data class StoreUiState(
    val selectedTab: AppTab = AppTab.STORE,
    val settings: StoreSettings = StoreSettings(),
    val user: GitHubUser? = null,
    val apps: List<StoreApp> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val lastSyncedAtMillis: Long = 0L,
    val rateLimitRemaining: Int? = null,
    val selectedCategory: AppCategory = AppCategory.ALL,
    val exploreQuery: String = "",
    val exploreFilter: ExploreFilter = ExploreFilter.ALL,
    val selectedAppId: String? = null,
    val downloadStates: Map<String, DownloadState> = emptyMap(),
    val cachedApks: List<CachedApk> = emptyList(),
    val imageCacheBytes: Long = 0L,
    val pendingPermission: PendingInstallPermission? = null,
    val screenshotViewer: ScreenshotViewerState? = null,
    val oauthState: OAuthDeviceUiState = OAuthDeviceUiState.Idle
) {
    val androidApps: List<StoreApp> get() = apps.filter { it.isAndroidApp }
    val otherProjects: List<StoreApp> get() = apps.filter { !it.isAndroidApp }
    val installedApps: List<StoreApp> get() = apps.filter { it.installedVersion != null }
    val updatableApps: List<StoreApp> get() = apps.filter { it.installStatus == InstallStatus.UPDATE_AVAILABLE }
    val selectedApp: StoreApp? get() = selectedAppId?.let { id -> apps.firstOrNull { it.id == id } }
    val totalCachedApkBytes: Long get() = cachedApks.sumOf { it.sizeBytes }
}

class QohubViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val okHttp = (application as QohubApplication).sharedOkHttpClient
    private val apiClient = GitHubApiClient(okHttp)
    private val oauthClient = GitHubOAuthDeviceClient(okHttp)
    private val storage = QohubStorage(appContext)
    private val installedMonitor = InstalledAppsMonitor(appContext)
    private val apkInstaller = ApkInstaller(appContext, okHttp)
    private var oauthPollingJob: Job? = null

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        val savedSettings = storage.loadSettings()
        val cached = storage.loadCatalog()
        val initialApps = cached?.apps
            ?.map { app ->
                val known = KnownAppsCatalog.find(app.repo.name)
                if (known != null) {
                    app.copy(
                        displayName = known.displayName,
                        category = known.category,
                        packageId = app.packageId ?: known.packageId,
                        iconUrl = app.iconUrl ?: known.iconUrl,
                        siteUrl = app.siteUrl ?: known.siteUrl,
                        lightScreenshots = app.lightScreenshots.ifEmpty { known.fullLightScreenshots },
                        darkScreenshots = app.darkScreenshots.ifEmpty { known.fullDarkScreenshots },
                        accentHex = app.accentHex ?: known.accentHex,
                        isFeatured = app.isFeatured || known.featured
                    )
                } else {
                    app
                }
            }
            ?.let { installedMonitor.enrichWithInstalledState(it) }
            ?: emptyList()

        _uiState.update {
            it.copy(
                settings = savedSettings,
                user = cached?.user,
                apps = initialApps,
                lastSyncedAtMillis = cached?.syncedAtMillis ?: 0L,
                cachedApks = apkInstaller.listCachedApks()
            )
        }
        refreshCacheSizes()

        val shouldAutoSync = initialApps.isEmpty() ||
            (savedSettings.autoCheckUpdatesOnLaunch &&
                System.currentTimeMillis() - (cached?.syncedAtMillis ?: 0L) > 5 * 60_000L)

        if (shouldAutoSync) {
            refreshCatalog(isPullRefresh = false)
        }
        if (savedSettings.githubToken.isNotBlank() && savedSettings.authUser == null) {
            loadAuthenticatedUser(savedSettings.githubToken, showSnackbarOnSuccess = false)
        }
    }

    fun effectiveOAuthClientId(): String =
        _uiState.value.settings.githubOAuthClientId.trim()
            .ifBlank { BuildConfig.GITHUB_OAUTH_CLIENT_ID.trim() }

    fun openBrowserLogin(forceClientIdPrompt: Boolean = false) {
        val clientId = effectiveOAuthClientId()
        if (forceClientIdPrompt || clientId.isBlank()) {
            cancelBrowserLogin()
            _uiState.update { it.copy(oauthState = OAuthDeviceUiState.NeedsClientId) }
        } else {
            startBrowserLogin(clientId)
        }
    }

    fun startBrowserLogin(clientIdInput: String) {
        val s = currentStrings()
        val cleanId = clientIdInput.trim()
        if (cleanId.isBlank()) {
            _uiState.update { it.copy(oauthState = OAuthDeviceUiState.Error(s.oauthMissingClientId)) }
            return
        }

        // Persist the Client ID locally so next sign-in is 1 tap
        if (cleanId != _uiState.value.settings.githubOAuthClientId) {
            val updated = _uiState.value.settings.copy(githubOAuthClientId = cleanId)
            storage.saveSettings(updated)
            _uiState.update { it.copy(settings = updated) }
        }

        oauthPollingJob?.cancel()
        _uiState.update { it.copy(oauthState = OAuthDeviceUiState.RequestingCode) }

        oauthPollingJob = viewModelScope.launch {
            runCatching {
                oauthClient.requestDeviceCode(clientId = cleanId, scope = "read:user", strings = s)
            }.onSuccess { codeResp ->
                _uiState.update {
                    it.copy(
                        oauthState = OAuthDeviceUiState.WaitingForUser(
                            userCode = codeResp.userCode,
                            verificationUri = codeResp.verificationUri
                        )
                    )
                }

                runCatching {
                    oauthClient.pollForAccessToken(
                        clientId = cleanId,
                        deviceCode = codeResp.deviceCode,
                        initialIntervalSeconds = codeResp.interval,
                        expiresInSeconds = codeResp.expiresIn,
                        strings = s
                    )
                }.onSuccess { token ->
                    val authedUser = runCatching {
                        oauthClient.fetchAuthenticatedUser(token, s)
                    }.getOrNull()

                    val updated = _uiState.value.settings.copy(
                        githubToken = token,
                        authUser = authedUser
                    )
                    storage.saveSettings(updated)
                    _uiState.update {
                        it.copy(
                            settings = updated,
                            oauthState = OAuthDeviceUiState.Idle
                        )
                    }
                    val loginName = authedUser?.login ?: "GitHub"
                    _events.emit(UiEvent.Snackbar(s.oauthSignedInSuccess(loginName)))
                    refreshCatalog(isPullRefresh = true)
                }.onFailure { err ->
                    if (err is CancellationException) return@onFailure
                    _uiState.update {
                        it.copy(oauthState = OAuthDeviceUiState.Error(err.localizedMessage ?: s.oauthUnknownError))
                    }
                }
            }.onFailure { err ->
                if (err is CancellationException) return@onFailure
                _uiState.update {
                    it.copy(oauthState = OAuthDeviceUiState.Error(err.localizedMessage ?: s.oauthUnknownError))
                }
            }
        }
    }

    fun cancelBrowserLogin() {
        oauthPollingJob?.cancel()
        oauthPollingJob = null
        _uiState.update { it.copy(oauthState = OAuthDeviceUiState.Idle) }
    }

    fun signOutGitHub() {
        cancelBrowserLogin()
        val updated = _uiState.value.settings.copy(githubToken = "", authUser = null)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        _events.tryEmit(UiEvent.Snackbar(currentStrings().oauthSignedOut))
        refreshCatalog(isPullRefresh = true)
    }

    private fun loadAuthenticatedUser(token: String, showSnackbarOnSuccess: Boolean) {
        if (token.isBlank()) return
        val s = currentStrings()
        viewModelScope.launch {
            runCatching {
                oauthClient.fetchAuthenticatedUser(token, s)
            }.onSuccess { user ->
                val updated = _uiState.value.settings.copy(authUser = user)
                storage.saveSettings(updated)
                _uiState.update { it.copy(settings = updated) }
                if (showSnackbarOnSuccess) {
                    _events.emit(UiEvent.Snackbar(s.oauthSignedInSuccess(user.login)))
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateExploreQuery(query: String) {
        _uiState.update { it.copy(exploreQuery = query) }
    }

    fun selectExploreFilter(filter: ExploreFilter) {
        _uiState.update { it.copy(exploreFilter = filter) }
    }

    fun openAppDetails(appId: String) {
        _uiState.update { it.copy(selectedAppId = appId) }
    }

    fun closeAppDetails() {
        _uiState.update { it.copy(selectedAppId = null, screenshotViewer = null) }
    }

    fun openScreenshotViewer(urls: List<String>, initialIndex: Int, appName: String) {
        _uiState.update {
            it.copy(screenshotViewer = ScreenshotViewerState(urls, initialIndex, appName))
        }
    }

    fun closeScreenshotViewer() {
        _uiState.update { it.copy(screenshotViewer = null) }
    }

    private fun currentStrings(): AppStrings =
        stringsFor(resolveLanguage(_uiState.value.settings.language))

    fun refreshCatalog(isPullRefresh: Boolean = true) {
        val currentSettings = _uiState.value.settings
        val s = currentStrings()
        val hasExisting = _uiState.value.apps.isNotEmpty()
        _uiState.update {
            it.copy(
                isLoading = !hasExisting && !isPullRefresh,
                isRefreshing = isPullRefresh || hasExisting,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            runCatching {
                apiClient.fetchCatalog(
                    username = currentSettings.githubUsername,
                    token = currentSettings.githubToken,
                    strings = s
                )
            }.onSuccess { result ->
                val enriched = installedMonitor.enrichWithInstalledState(result.apps)
                val now = System.currentTimeMillis()
                storage.saveCatalog(
                    CachedCatalog(
                        username = currentSettings.githubUsername,
                        user = result.user,
                        apps = enriched,
                        syncedAtMillis = now
                    )
                )
                _uiState.update {
                    it.copy(
                        user = result.user,
                        apps = enriched,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null,
                        lastSyncedAtMillis = now,
                        rateLimitRemaining = result.rateLimitRemaining,
                        cachedApks = apkInstaller.listCachedApks()
                    )
                }
            }.onFailure { err ->
                val message = err.localizedMessage ?: s.failedLoadCatalog
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = message
                    )
                }
                if (hasExisting) {
                    _events.emit(UiEvent.Snackbar(message))
                }
            }
        }
    }

    fun refreshInstalledStates(autoCleanupRepo: String? = null) {
        val state = _uiState.value
        val previousInstalled = state.apps.associateBy({ it.id }, { it.installedVersion })
        val updated = installedMonitor.enrichWithInstalledState(state.apps)

        if (state.settings.autoDeleteApkAfterInstall) {
            updated.forEach { app ->
                val prevVer = previousInstalled[app.id]
                val nowVer = app.installedVersion
                val becameInstalledOrUpdated = nowVer != null && nowVer != prevVer
                val matchesBroadcast = autoCleanupRepo != null &&
                    (app.packageId == autoCleanupRepo || app.repo.name.equals(autoCleanupRepo, ignoreCase = true))
                if ((becameInstalledOrUpdated || matchesBroadcast) && app.installStatus == InstallStatus.INSTALLED_UP_TO_DATE) {
                    apkInstaller.deleteCachedApksForRepo(app.repo.name)
                }
            }
        }

        _uiState.update {
            it.copy(
                apps = updated,
                cachedApks = apkInstaller.listCachedApks()
            )
        }
    }

    fun downloadAndInstall(app: StoreApp, specificRelease: GitHubRelease? = null) {
        val release = specificRelease ?: app.latestRelease
        val apkAsset = release?.primaryApk
        if (release == null || apkAsset == null) {
            _events.tryEmit(UiEvent.OpenUrl(app.repo.htmlUrl))
            return
        }

        val currentDownload = _uiState.value.downloadStates[app.id]
        if (currentDownload is DownloadState.Downloading) return

        // If already cached on disk with matching expected size, launch installer directly!
        val cachedFile = apkInstaller.getCachedApkFile(app.repo.name, release.tagName, apkAsset.name)
        if (cachedFile != null && (apkAsset.size <= 0L || cachedFile.length() == apkAsset.size)) {
            updateDownloadState(app.id, DownloadState.Ready(app.id, release.tagName, cachedFile.absolutePath))
            triggerInstall(cachedFile, app.displayName)
            return
        }

        updateDownloadState(
            app.id,
            DownloadState.Downloading(
                appId = app.id,
                releaseTag = release.tagName,
                bytesRead = 0L,
                totalBytes = apkAsset.size
            )
        )

        viewModelScope.launch {
            val s = currentStrings()
            val result = apkInstaller.downloadApk(
                appId = app.id,
                repoName = app.repo.name,
                releaseTag = release.tagName,
                assetName = apkAsset.name,
                downloadUrl = apkAsset.browserDownloadUrl,
                expectedSize = apkAsset.size,
                strings = s,
                onProgress = { read, total ->
                    updateDownloadState(
                        app.id,
                        DownloadState.Downloading(
                            appId = app.id,
                            releaseTag = release.tagName,
                            bytesRead = read,
                            totalBytes = total
                        )
                    )
                }
            )

            result.onSuccess { file ->
                updateDownloadState(app.id, DownloadState.Ready(app.id, release.tagName, file.absolutePath))
                _uiState.update { it.copy(cachedApks = apkInstaller.listCachedApks()) }
                triggerInstall(file, app.displayName)
            }.onFailure { err ->
                if (err is CancellationException) {
                    updateDownloadState(app.id, DownloadState.Idle)
                    _events.emit(UiEvent.Snackbar(s.downloadCancelled(app.displayName)))
                } else {
                    val msg = err.localizedMessage ?: s.apkDownloadError
                    updateDownloadState(app.id, DownloadState.Error(app.id, release.tagName, msg))
                    _events.emit(UiEvent.Snackbar("${app.displayName}: $msg"))
                }
            }
        }
    }

    fun updateAllApps() {
        val list = _uiState.value.updatableApps
        if (list.isEmpty()) return
        val first = list.first()
        downloadAndInstall(first)
        if (list.size > 1) {
            _events.tryEmit(
                UiEvent.Snackbar(currentStrings().updateAllQueueNotice(first.displayName, list.size - 1))
            )
        }
    }

    fun cancelDownload(appId: String) {
        apkInstaller.cancelDownload(appId)
        updateDownloadState(appId, DownloadState.Idle)
    }

    fun installCachedApk(cachedApk: CachedApk) {
        triggerInstall(File(cachedApk.filePath), cachedApk.repoName)
    }

    fun deleteCachedApk(cachedApk: CachedApk) {
        apkInstaller.deleteCachedApk(cachedApk.filePath)
        _uiState.update { it.copy(cachedApks = apkInstaller.listCachedApks()) }
        _events.tryEmit(UiEvent.Snackbar(currentStrings().fileDeleted(cachedApk.fileName)))
    }

    fun triggerInstall(file: File, displayName: String) {
        when (val launch = apkInstaller.launchInstaller(file, currentStrings())) {
            InstallLaunchResult.Launched -> Unit
            InstallLaunchResult.NeedsPermission -> {
                _uiState.update {
                    it.copy(
                        pendingPermission = PendingInstallPermission(
                            apkFilePath = file.absolutePath,
                            appDisplayName = displayName
                        )
                    )
                }
            }
            is InstallLaunchResult.Error -> {
                _events.tryEmit(UiEvent.Snackbar(launch.message))
            }
        }
    }

    fun openInstallPermissionSettings() {
        apkInstaller.openInstallPermissionSettings()
    }

    fun dismissPermissionDialog() {
        _uiState.update { it.copy(pendingPermission = null) }
    }

    fun retryPendingInstallIfAllowed() {
        val pending = _uiState.value.pendingPermission ?: return
        if (apkInstaller.canRequestPackageInstalls()) {
            _uiState.update { it.copy(pendingPermission = null) }
            triggerInstall(File(pending.apkFilePath), pending.appDisplayName)
        }
    }

    fun launchInstalledApp(app: StoreApp) {
        val pkg = app.packageId ?: return
        if (!installedMonitor.launchApp(pkg)) {
            _events.tryEmit(UiEvent.Snackbar(currentStrings().failedOpenApp(app.displayName)))
        }
    }

    fun uninstallApp(app: StoreApp) {
        val pkg = app.packageId ?: return
        if (!installedMonitor.requestUninstall(pkg)) {
            _events.tryEmit(UiEvent.Snackbar(currentStrings().failedUninstallApp(app.displayName)))
        }
    }

    fun openSystemAppInfo(app: StoreApp) {
        val pkg = app.packageId ?: return
        installedMonitor.openAppSystemSettings(pkg)
    }

    fun openUrl(url: String) {
        _events.tryEmit(UiEvent.OpenUrl(url))
    }

    fun shareApp(app: StoreApp) {
        val s = currentStrings()
        val url = app.siteUrl ?: app.repo.htmlUrl
        val ver = app.latestVersionName?.let { " ($it)" }.orEmpty()
        val summary = KnownAppsCatalog.localizedSummary(app, s)
        _events.tryEmit(
            UiEvent.ShareText(
                text = s.shareTemplate(app.displayName, ver, summary, url),
                title = s.shareChooserTitle(app.displayName)
            )
        )
    }

    fun updateSettings(transform: (StoreSettings) -> StoreSettings) {
        val prev = _uiState.value.settings
        val updated = transform(prev)
        val tokenChanged = updated.githubToken != prev.githubToken
        val userChanged = updated.githubUsername != prev.githubUsername || tokenChanged
        val finalSettings = if (tokenChanged && updated.githubToken.isBlank()) {
            updated.copy(authUser = null)
        } else if (tokenChanged) {
            updated.copy(authUser = null)
        } else {
            updated
        }
        storage.saveSettings(finalSettings)
        _uiState.update { it.copy(settings = finalSettings) }
        if (tokenChanged && finalSettings.githubToken.isNotBlank()) {
            loadAuthenticatedUser(finalSettings.githubToken, showSnackbarOnSuccess = true)
        }
        if (userChanged) {
            refreshCatalog(isPullRefresh = true)
        }
    }

    fun clearAllApkCache() {
        val freed = apkInstaller.clearAllCachedApks()
        val s = currentStrings()
        _uiState.update {
            it.copy(
                cachedApks = apkInstaller.listCachedApks(),
                downloadStates = it.downloadStates.filterValues { state -> state is DownloadState.Downloading }
            )
        }
        _events.tryEmit(UiEvent.Snackbar(s.clearedApkCache(FormatUtils.formatBytes(freed, s))))
    }

    @OptIn(ExperimentalCoilApi::class)
    fun clearImageCache() {
        val s = currentStrings()
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val loader = Coil.imageLoader(appContext)
                loader.memoryCache?.clear()
                loader.diskCache?.clear()
            }
            refreshCacheSizes()
            _events.emit(UiEvent.Snackbar(s.clearedImageCache))
        }
    }

    private fun refreshCacheSizes() {
        viewModelScope.launch(Dispatchers.IO) {
            val imgSize = File(appContext.cacheDir, "image_cache")
                .takeIf { it.exists() }
                ?.walkTopDown()
                ?.filter { it.isFile }
                ?.sumOf { it.length() }
                ?: 0L
            _uiState.update { it.copy(imageCacheBytes = imgSize) }
        }
    }

    private fun updateDownloadState(appId: String, state: DownloadState) {
        _uiState.update { current ->
            val next = current.downloadStates.toMutableMap()
            if (state is DownloadState.Idle) next.remove(appId) else next[appId] = state
            current.copy(downloadStates = next)
        }
    }

    fun openExternalIntent(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        }
    }
}
