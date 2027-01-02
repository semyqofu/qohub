package com.semyqofu.qohub

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semyqofu.qohub.ui.AppTab
import com.semyqofu.qohub.ui.QohubViewModel
import com.semyqofu.qohub.ui.StoreUiState
import com.semyqofu.qohub.ui.UiEvent
import com.semyqofu.qohub.ui.components.ExpressiveFloatingNavBar
import com.semyqofu.qohub.ui.components.FloatingNavItem
import com.semyqofu.qohub.ui.components.QohubBrandLogo
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.i18n.localizedTitle
import com.semyqofu.qohub.ui.i18n.resolveLanguage
import com.semyqofu.qohub.ui.i18n.stringsFor
import com.semyqofu.qohub.ui.screens.AppDetailScreen
import com.semyqofu.qohub.ui.screens.ExploreScreen
import com.semyqofu.qohub.ui.screens.ScreenshotViewerOverlay
import com.semyqofu.qohub.ui.screens.SettingsScreen
import com.semyqofu.qohub.ui.screens.StoreScreen
import com.semyqofu.qohub.ui.screens.UpdatesScreen
import com.semyqofu.qohub.ui.theme.MdSpacing
import com.semyqofu.qohub.ui.theme.QohubTheme

class MainActivity : ComponentActivity() {

    private val viewModel: QohubViewModel by viewModels()

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val pkg = intent?.data?.schemeSpecificPart
            viewModel.refreshInstalledStates(autoCleanupRepo = pkg)
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageChangeReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packageChangeReceiver, filter)
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)
            val configuration = LocalConfiguration.current
            val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                configuration.locales.get(0) ?: java.util.Locale.getDefault()
            } else {
                @Suppress("DEPRECATION")
                configuration.locale ?: java.util.Locale.getDefault()
            }
            val appStrings = remember(state.settings.language, systemLocale) {
                stringsFor(resolveLanguage(state.settings.language, systemLocale))
            }

            CompositionLocalProvider(LocalStrings provides appStrings) {
                QohubTheme(
                    themeMode = state.settings.themeMode,
                    dynamicColor = state.settings.dynamicColor,
                    palette = state.settings.palette,
                    amoledDark = state.settings.amoledDark,
                    forceDarkSystemBars = state.screenshotViewer != null
                ) {
                    QohubAppRoot(
                        state = state,
                        widthSizeClass = windowSizeClass.widthSizeClass,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshInstalledStates()
        viewModel.retryPendingInstallIfAllowed()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageChangeReceiver) }
        super.onDestroy()
    }
}

private val PrimaryDestinations = listOf(
    FloatingNavItem(AppTab.STORE, Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    FloatingNavItem(AppTab.EXPLORE, Icons.Rounded.Explore, Icons.Outlined.Explore),
    FloatingNavItem(AppTab.UPDATES, Icons.Rounded.SystemUpdate, Icons.Outlined.SystemUpdate),
    FloatingNavItem(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
private fun QohubAppRoot(
    state: StoreUiState,
    widthSizeClass: WindowWidthSizeClass,
    viewModel: QohubViewModel
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }

                is UiEvent.OpenUrl -> {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                }

                is UiEvent.ShareText -> {
                    runCatching {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, event.text)
                        }
                        context.startActivity(Intent.createChooser(share, event.title))
                    }
                }
            }
        }
    }

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val updatesCount = state.updatableApps.size

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main Edge-to-Edge Content Area (scrolls smoothly behind the floating nav pill)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            QohubBrandLogo(
                                size = 44.dp,
                                modifier = Modifier.padding(top = MdSpacing.sm, bottom = MdSpacing.sm)
                            )
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        PrimaryDestinations.forEach { dest ->
                            val selected = state.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    RailTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        updatesCount = updatesCount
                                    )
                                },
                                label = { Text(dest.tab.localizedTitle(s)) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "mainTabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.STORE -> StoreScreen(
                            state = state,
                            hasFloatingBottomBar = !useRail,
                            onRefresh = { viewModel.refreshCatalog(isPullRefresh = true) },
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onOpenApp = { viewModel.openAppDetails(it.id) },
                            onInstallOrUpdate = { viewModel.downloadAndInstall(it) },
                            onOpenInstalledApp = { viewModel.launchInstalledApp(it) },
                            onCancelDownload = { viewModel.cancelDownload(it) },
                            onOpenGitHub = { viewModel.openUrl(it.repo.htmlUrl) },
                            onOpenUpdatesTab = { viewModel.selectTab(AppTab.UPDATES) }
                        )

                        AppTab.EXPLORE -> ExploreScreen(
                            state = state,
                            hasFloatingBottomBar = !useRail,
                            onQueryChange = { viewModel.updateExploreQuery(it) },
                            onSelectFilter = { viewModel.selectExploreFilter(it) },
                            onOpenApp = { viewModel.openAppDetails(it.id) },
                            onInstallOrUpdate = { viewModel.downloadAndInstall(it) },
                            onOpenInstalledApp = { viewModel.launchInstalledApp(it) },
                            onCancelDownload = { viewModel.cancelDownload(it) },
                            onOpenGitHub = { viewModel.openUrl(it.repo.htmlUrl) }
                        )

                        AppTab.UPDATES -> UpdatesScreen(
                            state = state,
                            hasFloatingBottomBar = !useRail,
                            onRefresh = { viewModel.refreshCatalog(isPullRefresh = true) },
                            onUpdateAll = { viewModel.updateAllApps() },
                            onOpenApp = { viewModel.openAppDetails(it.id) },
                            onInstallOrUpdate = { viewModel.downloadAndInstall(it) },
                            onOpenInstalledApp = { viewModel.launchInstalledApp(it) },
                            onUninstallApp = { viewModel.uninstallApp(it) },
                            onCancelDownload = { viewModel.cancelDownload(it) },
                            onOpenGitHub = { viewModel.openUrl(it.repo.htmlUrl) },
                            onInstallCachedApk = { viewModel.installCachedApk(it) },
                            onDeleteCachedApk = { viewModel.deleteCachedApk(it) },
                            onClearAllCachedApks = { viewModel.clearAllApkCache() }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            state = state,
                            hasFloatingBottomBar = !useRail,
                            initialOAuthClientId = viewModel.effectiveOAuthClientId(),
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onStartBrowserLogin = { forcePrompt -> viewModel.openBrowserLogin(forcePrompt) },
                            onSubmitOAuthClientId = { clientId -> viewModel.startBrowserLogin(clientId) },
                            onCancelBrowserLogin = { viewModel.cancelBrowserLogin() },
                            onSignOutGitHub = { viewModel.signOutGitHub() },
                            onOpenUrl = { viewModel.openUrl(it) },
                            onClearApkCache = { viewModel.clearAllApkCache() },
                            onClearImageCache = { viewModel.clearImageCache() }
                        )
                    }
                }
            }

            // Material 3 Expressive Floating Navigation Bar (Compact screens — exact Exprule style)
            // Uses pure translation (no fadeIn/fadeOut offscreen alpha layer) and inner padding
            // so the CircleShape shadow outline is never clipped or turned square during transitions.
            val navBarSlideSpec = remember {
                spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            }
            AnimatedVisibility(
                visible = !useRail && state.selectedApp == null && state.screenshotViewer == null,
                enter = slideInVertically(animationSpec = navBarSlideSpec) { it },
                exit = slideOutVertically(animationSpec = navBarSlideSpec) { it },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ExpressiveFloatingNavBar(
                    items = PrimaryDestinations,
                    selectedTab = state.selectedTab,
                    updatesCount = updatesCount,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = MdSpacing.md, vertical = MdSpacing.sm)
                )
            }

            // App Detail Fullscreen Overlay
            val selectedApp = state.selectedApp
            AnimatedVisibility(
                visible = selectedApp != null,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 }
            ) {
                if (selectedApp != null) {
                    AppDetailScreen(
                        app = selectedApp,
                        themeMode = state.settings.themeMode,
                        downloadState = state.downloadStates[selectedApp.id],
                        onBack = { viewModel.closeAppDetails() },
                        onInstallOrUpdate = { rel -> viewModel.downloadAndInstall(selectedApp, rel) },
                        onOpenInstalledApp = { viewModel.launchInstalledApp(selectedApp) },
                        onUninstallApp = { viewModel.uninstallApp(selectedApp) },
                        onOpenSystemAppInfo = { viewModel.openSystemAppInfo(selectedApp) },
                        onCancelDownload = { viewModel.cancelDownload(selectedApp.id) },
                        onOpenUrl = { viewModel.openUrl(it) },
                        onShare = { viewModel.shareApp(selectedApp) },
                        onOpenScreenshot = { urls, index ->
                            viewModel.openScreenshotViewer(urls, index, selectedApp.displayName)
                        }
                    )
                }
            }

            // Fullscreen Screenshot Viewer Overlay
            val screenshotViewer = state.screenshotViewer
            AnimatedVisibility(
                visible = screenshotViewer != null,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f)
            ) {
                if (screenshotViewer != null) {
                    ScreenshotViewerOverlay(
                        urls = screenshotViewer.urls,
                        initialIndex = screenshotViewer.initialIndex,
                        appName = screenshotViewer.appName,
                        onClose = { viewModel.closeScreenshotViewer() }
                    )
                }
            }

            // Install unknown sources permission dialog
            val pendingPerm = state.pendingPermission
            if (pendingPerm != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissPermissionDialog() },
                    title = { Text(s.installPermissionTitle) },
                    text = {
                        Text(text = s.installPermissionBody(pendingPerm.appDisplayName))
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.openInstallPermissionSettings() }
                        ) {
                            Text(s.openSettings)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissPermissionDialog() }) {
                            Text(s.later)
                        }
                    }
                )
            }

            // Global SnackbarHost floating cleanly above the floating nav bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (state.selectedApp != null) 20.dp else 88.dp)
            )
        }
    }
}

@Composable
private fun RailTabIcon(
    dest: FloatingNavItem,
    selected: Boolean,
    updatesCount: Int
) {
    val s = LocalStrings.current
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AppTab.UPDATES && updatesCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ) {
                    Text(if (updatesCount > 99) "99+" else updatesCount.toString())
                }
            }
        ) {
            Icon(iconVector, contentDescription = dest.tab.localizedTitle(s))
        }
    } else {
        Icon(iconVector, contentDescription = dest.tab.localizedTitle(s))
    }
}
