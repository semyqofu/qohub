package com.semyqofu.qohub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlin.math.abs
import coil.compose.AsyncImage
import com.semyqofu.qohub.data.model.AppCategory
import com.semyqofu.qohub.data.model.DownloadState
import com.semyqofu.qohub.data.model.InstallStatus
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.data.remote.KnownAppsCatalog
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.StoreUiState
import com.semyqofu.qohub.ui.components.AppCompactActionButton
import com.semyqofu.qohub.ui.components.AppIconView
import com.semyqofu.qohub.ui.components.InstallStatusBadge
import com.semyqofu.qohub.ui.components.QohubBrandLogo
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.i18n.localizedLabel
import com.semyqofu.qohub.ui.theme.MdSpacing
import com.semyqofu.qohub.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StoreScreen(
    state: StoreUiState,
    hasFloatingBottomBar: Boolean,
    onRefresh: () -> Unit,
    onSelectCategory: (AppCategory) -> Unit,
    onOpenApp: (StoreApp) -> Unit,
    onInstallOrUpdate: (StoreApp) -> Unit,
    onOpenInstalledApp: (StoreApp) -> Unit,
    onCancelDownload: (String) -> Unit,
    onOpenGitHub: (StoreApp) -> Unit,
    onOpenUpdatesTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val darkTheme = when (state.settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val featuredApps = remember(state.apps) {
        val explicit = state.apps.filter { it.isFeatured && it.hasApkRelease }
        explicit.ifEmpty { state.androidApps.filter { it.hasApkRelease }.take(3) }
    }

    val availableCategories = remember(state.androidApps) {
        val present = state.androidApps.map { it.category }.toSet()
        listOf(AppCategory.ALL) + AppCategory.entries.filter { it != AppCategory.ALL && it in present }
    }

    val filteredAndroidApps = remember(state.androidApps, state.selectedCategory) {
        if (state.selectedCategory == AppCategory.ALL) {
            state.androidApps
        } else {
            state.androidApps.filter { it.category == state.selectedCategory }
        }
    }

    val bottomPadding = if (hasFloatingBottomBar) 104.dp else MdSpacing.lg

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = MdSpacing.sm, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
            ) {
                // Expressive Store Header
                item(key = "header") {
                    StoreHeader(
                        username = state.user?.login ?: state.settings.githubUsername,
                        lastSyncedAtMillis = state.lastSyncedAtMillis,
                        isRefreshing = state.isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.padding(horizontal = MdSpacing.md)
                    )
                }

                // Initial Loading State
                if (state.isLoading && state.apps.isEmpty()) {
                    item(key = "loading") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.lg, vertical = MdSpacing.xxl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
                        ) {
                            CircularProgressIndicator(strokeWidth = 4.dp)
                            Text(
                                text = s.loadingCatalog,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Error State when empty
                if (!state.isLoading && state.apps.isEmpty() && state.errorMessage != null) {
                    item(key = "error") {
                        StoreErrorCard(
                            message = state.errorMessage,
                            onRetry = onRefresh,
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }

                // Available Updates Banner
                if (state.updatableApps.isNotEmpty()) {
                    item(key = "updates_banner") {
                        UpdatesBannerCard(
                            updatableApps = state.updatableApps,
                            onClick = onOpenUpdatesTab,
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }

                // Featured Hero Carousel
                if (featuredApps.isNotEmpty() && state.selectedCategory == AppCategory.ALL) {
                    item(key = "hero_carousel") {
                        FeaturedCarousel(
                            apps = featuredApps,
                            darkTheme = darkTheme,
                            downloadStates = state.downloadStates,
                            onOpenApp = onOpenApp,
                            onInstallOrUpdate = onInstallOrUpdate,
                            onOpenInstalledApp = onOpenInstalledApp,
                            onCancelDownload = onCancelDownload,
                            onOpenGitHub = onOpenGitHub
                        )
                    }
                }

                // Category Filter Chips
                if (availableCategories.size > 1) {
                    item(key = "categories") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = MdSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            items(availableCategories, key = { it.name }) { category ->
                                FilterChip(
                                    selected = state.selectedCategory == category,
                                    onClick = { onSelectCategory(category) },
                                    label = {
                                        Text(
                                            text = category.localizedLabel(s),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    shape = CircleShape
                                )
                            }
                        }
                    }
                }

                // Android Apps Section Header
                if (filteredAndroidApps.isNotEmpty()) {
                    item(key = "android_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.selectedCategory == AppCategory.ALL) {
                                    s.androidAppsSection
                                } else {
                                    state.selectedCategory.localizedLabel(s)
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = filteredAndroidApps.size.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    items(filteredAndroidApps, key = { it.id }) { app ->
                        StoreAppCard(
                            app = app,
                            downloadState = state.downloadStates[app.id],
                            onClick = { onOpenApp(app) },
                            onInstallOrUpdate = { onInstallOrUpdate(app) },
                            onOpenApp = { onOpenInstalledApp(app) },
                            onCancelDownload = { onCancelDownload(app.id) },
                            onOpenGitHub = { onOpenGitHub(app) },
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }

                // Other GitHub Projects (non-Android)
                if (state.settings.showOtherProjects &&
                    state.selectedCategory == AppCategory.ALL &&
                    state.otherProjects.isNotEmpty()
                ) {
                    item(key = "other_header") {
                        Text(
                            text = s.otherProjectsSection,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(horizontal = MdSpacing.md)
                                .padding(top = MdSpacing.xs)
                        )
                    }

                    items(state.otherProjects, key = { "other_${it.id}" }) { app ->
                        OtherProjectCard(
                            app = app,
                            onClick = { onOpenApp(app) },
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreHeader(
    username: String,
    lastSyncedAtMillis: Long,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "refreshSpin")
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refreshAngle"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MdSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            QohubBrandLogo(size = 46.dp)
            Column {
                Text(
                    text = "qohub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (lastSyncedAtMillis > 0L) {
                        "github.com/$username · ${FormatUtils.formatRelativeTimestamp(lastSyncedAtMillis, s)}"
                    } else {
                        "github.com/$username"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        FilledTonalIconButton(
            onClick = onRefresh,
            enabled = !isRefreshing
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = s.refreshCatalog,
                modifier = if (isRefreshing) Modifier.rotate(spin) else Modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UpdatesBannerCard(
    updatableApps: List<StoreApp>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MdSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            Surface(
                shape = MaterialShapes.SoftBurst.toShape(),
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdateAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (updatableApps.size == 1) {
                        s.singleUpdateAvailable
                    } else {
                        s.updatesAvailableCount(updatableApps.size)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = updatableApps.joinToString(", ") { it.displayName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiary
            ) {
                Text(
                    text = s.open,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedCarousel(
    apps: List<StoreApp>,
    darkTheme: Boolean,
    downloadStates: Map<String, DownloadState>,
    onOpenApp: (StoreApp) -> Unit,
    onInstallOrUpdate: (StoreApp) -> Unit,
    onOpenInstalledApp: (StoreApp) -> Unit,
    onCancelDownload: (String) -> Unit,
    onOpenGitHub: (StoreApp) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { apps.size })

    Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = MdSpacing.md),
            pageSpacing = MdSpacing.sm,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val app = apps[page]
            FeaturedHeroCard(
                app = app,
                darkTheme = darkTheme,
                downloadState = downloadStates[app.id],
                onClick = { onOpenApp(app) },
                onInstallOrUpdate = { onInstallOrUpdate(app) },
                onOpenApp = { onOpenInstalledApp(app) },
                onCancelDownload = { onCancelDownload(app.id) },
                onOpenGitHub = { onOpenGitHub(app) }
            )
        }

        if (apps.size > 1) {
            CarouselPageIndicator(
                pageCount = apps.size,
                currentPageProvider = { pagerState.currentPage + pagerState.currentPageOffsetFraction }
            )
        }
    }
}

@Composable
private fun CarouselPageIndicator(
    pageCount: Int,
    currentPageProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.outlineVariant
    val pagePosition = currentPageProvider().coerceIn(0f, (pageCount - 1).toFloat())

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { idx ->
            val activeFraction = (1f - abs(pagePosition - idx)).coerceIn(0f, 1f)
            val dotWidth = lerp(6.dp, 22.dp, activeFraction)
            val dotColor = lerp(inactiveColor, activeColor, activeFraction)
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(dotWidth)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FeaturedHeroCard(
    app: StoreApp,
    darkTheme: Boolean,
    downloadState: DownloadState?,
    onClick: () -> Unit,
    onInstallOrUpdate: () -> Unit,
    onOpenApp: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenGitHub: () -> Unit
) {
    val s = LocalStrings.current
    val accent = remember(app.accentHex) {
        app.accentHex?.let { Color(it) } ?: Color(0xFF4C4AD8)
    }
    val heroScreenshot = remember(app, darkTheme, s.lang) {
        app.screenshotsForTheme(darkTheme, s.lang).firstOrNull()
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "heroScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = if (darkTheme) 0.30f else 0.14f),
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MdSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        AppIconView(app = app, size = 48.dp, cornerRadius = 14.dp)
                        Column {
                            Text(
                                text = app.category.localizedLabel(s).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = app.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = KnownAppsCatalog.localizedSummary(app, s),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        app.latestVersionName?.let { ver ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = ver,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (app.totalDownloads > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = FormatUtils.formatCount(app.totalDownloads, s),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    AppCompactActionButton(
                        app = app,
                        downloadState = downloadState,
                        onInstallOrUpdate = onInstallOrUpdate,
                        onOpenApp = onOpenApp,
                        onCancelDownload = onCancelDownload,
                        onOpenGitHub = onOpenGitHub
                    )
                }

                if (heroScreenshot != null) {
                    var heroRatio by remember(heroScreenshot) { mutableFloatStateOf(0.44f) }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .height(196.dp)
                            .aspectRatio(heroRatio, matchHeightConstraintsFirst = true)
                    ) {
                        AsyncImage(
                            model = heroScreenshot,
                            contentDescription = s.screenshotDesc(app.displayName),
                            contentScale = ContentScale.Fit,
                            onSuccess = { state ->
                                val d = state.result.drawable
                                if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                                    heroRatio = (d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat())
                                        .coerceIn(0.38f, 0.75f)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StoreAppCard(
    app: StoreApp,
    downloadState: DownloadState?,
    onClick: () -> Unit,
    onInstallOrUpdate: () -> Unit,
    onOpenApp: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenGitHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "appCardScale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .animateContentSize()
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (app.installStatus == InstallStatus.UPDATE_AVAILABLE) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MdSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
            ) {
                AppIconView(app = app, size = 56.dp, cornerRadius = 16.dp)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = app.category.localizedLabel(s),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (app.repo.stargazersCount > 0) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = app.repo.stargazersCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InstallStatusBadge(
                            status = app.installStatus,
                            versionText = app.latestVersionName
                        )
                        app.latestApk?.size?.takeIf { it > 0L }?.let { bytes ->
                            Text(
                                text = FormatUtils.formatBytes(bytes, s),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                AppCompactActionButton(
                    app = app,
                    downloadState = downloadState,
                    onInstallOrUpdate = onInstallOrUpdate,
                    onOpenApp = onOpenApp,
                    onCancelDownload = onCancelDownload,
                    onOpenGitHub = onOpenGitHub
                )
            }

            Text(
                text = KnownAppsCatalog.localizedSummary(app, s),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            AnimatedVisibility(visible = downloadState is DownloadState.Downloading) {
                val dl = downloadState as? DownloadState.Downloading
                if (dl != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (dl.progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { dl.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Text(
                            text = s.downloadingProgress(
                                dl.releaseTag,
                                FormatUtils.formatBytes(dl.bytesRead, s),
                                FormatUtils.formatBytes(dl.totalBytes, s)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OtherProjectCard(
    app: StoreApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MdSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            AppIconView(
                app = app,
                size = 44.dp,
                cornerRadius = 12.dp,
                fallbackIcon = Icons.Rounded.Code
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.repo.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = KnownAppsCatalog.localizedSummary(app, s),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            app.repo.language?.let { lang ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = lang,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreErrorCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Column(
            modifier = Modifier.padding(MdSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = s.loadErrorTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
            )
            Button(
                onClick = onRetry,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.retry)
            }
        }
    }
}
