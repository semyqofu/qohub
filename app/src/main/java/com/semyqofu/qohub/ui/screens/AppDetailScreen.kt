package com.semyqofu.qohub.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.semyqofu.qohub.data.model.DownloadState
import com.semyqofu.qohub.data.model.GitHubRelease
import com.semyqofu.qohub.data.model.InstallStatus
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.data.remote.KnownAppsCatalog
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.ReleaseNoteBlock
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.i18n.localizedLabel
import com.semyqofu.qohub.ui.parseReleaseNotes
import com.semyqofu.qohub.ui.theme.MdSpacing
import com.semyqofu.qohub.ui.theme.ThemeMode

@Composable
fun AppDetailScreen(
    app: StoreApp,
    themeMode: ThemeMode,
    downloadState: DownloadState?,
    onBack: () -> Unit,
    onInstallOrUpdate: (GitHubRelease?) -> Unit,
    onOpenInstalledApp: () -> Unit,
    onUninstallApp: () -> Unit,
    onOpenSystemAppInfo: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onShare: () -> Unit,
    onOpenScreenshot: (List<String>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val s = LocalStrings.current
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val screenshots = remember(app, darkTheme, s.lang) { app.screenshotsForTheme(darkTheme, s.lang) }
    val latestRelease = app.latestRelease
    val whatsNewMarkdown = remember(app, s.lang) { KnownAppsCatalog.localizedWhatsNew(app, s) }
    val releaseNotes = remember(whatsNewMarkdown) { parseReleaseNotes(whatsNewMarkdown) }
    val readmeMarkdown = remember(app, s.lang) { app.docs?.readmeFor(s.lang) }
    val readmeBlocks = remember(readmeMarkdown) { parseReleaseNotes(readmeMarkdown) }
    val accent = remember(app.accentHex) { app.accentHex?.let { Color(it) } ?: Color(0xFF4C4AD8) }
    var showOlderReleases by remember { mutableStateOf(false) }
    var showReadme by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MdSpacing.xs, vertical = MdSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = s.back
                    )
                }
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = MdSpacing.xs)
                )
                Row {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = s.share)
                    }
                    IconButton(onClick = { onOpenUrl(app.repo.htmlUrl) }) {
                        Icon(Icons.Rounded.Code, contentDescription = "GitHub")
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 780.dp)
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = MdSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
                ) {
                    // Hero Block
                    item(key = "hero") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            shape = RoundedCornerShape(32.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                accent.copy(alpha = if (darkTheme) 0.25f else 0.12f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(MdSpacing.md)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.md)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.md)
                                    ) {
                                        com.semyqofu.qohub.ui.components.AppIconView(
                                            app = app,
                                            size = 76.dp,
                                            cornerRadius = 22.dp,
                                            fallbackIcon = if (app.isAndroidApp) null else Icons.Rounded.Code
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = app.displayName,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = app.repo.fullName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Text(
                                                        text = app.category.localizedLabel(s),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                if (app.installedVersion != null) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.primaryContainer
                                                    ) {
                                                        Text(
                                                            text = "v${app.installedVersion.removePrefix("v")}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Primary Actions Row
                                    DetailActionArea(
                                        app = app,
                                        downloadState = downloadState,
                                        onInstallOrUpdate = { onInstallOrUpdate(null) },
                                        onOpenInstalledApp = onOpenInstalledApp,
                                        onUninstallApp = onUninstallApp,
                                        onOpenSystemAppInfo = onOpenSystemAppInfo,
                                        onCancelDownload = onCancelDownload,
                                        onOpenGitHub = { onOpenUrl(app.repo.htmlUrl) }
                                    )
                                }
                            }
                        }
                    }

                    // 4-Metric Strip
                    item(key = "metrics") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            MetricTile(
                                label = s.versionLabel,
                                value = app.latestVersionName ?: app.repo.language ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = s.sizeLabel,
                                value = app.latestApk?.size?.let { FormatUtils.formatBytes(it, s) } ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = s.downloadsLabel,
                                value = if (app.totalDownloads > 0) FormatUtils.formatCount(app.totalDownloads, s) else "—",
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = s.starsLabel,
                                value = app.repo.stargazersCount.toString(),
                                modifier = Modifier.weight(1f),
                                trailingStar = true
                            )
                        }
                    }

                    // Screenshots Carousel
                    if (screenshots.isNotEmpty()) {
                        item(key = "screenshots_title") {
                            Text(
                                text = s.screenshotsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = MdSpacing.md)
                            )
                        }
                        item(key = "screenshots_carousel") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = MdSpacing.md),
                                horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                            ) {
                                itemsIndexed(screenshots) { index, url ->
                                    var shotRatio by remember(url) { mutableFloatStateOf(0.44f) }
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier
                                            .height(420.dp)
                                            .aspectRatio(shotRatio, matchHeightConstraintsFirst = true)
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable { onOpenScreenshot(screenshots, index) }
                                    ) {
                                        AsyncImage(
                                            model = url,
                                            contentDescription = s.screenshotItemDesc(index + 1),
                                            contentScale = ContentScale.Fit,
                                            onSuccess = { state ->
                                                val d = state.result.drawable
                                                if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                                                    shotRatio = (d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat())
                                                        .coerceIn(0.35f, 2.2f)
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // About / Description Card
                    item(key = "description") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(MdSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                            ) {
                                Text(
                                    text = s.aboutAppTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val localizedSummary = KnownAppsCatalog.localizedSummary(app, s)
                                Text(
                                    text = localizedSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!app.repo.description.isNullOrBlank() && app.repo.description != localizedSummary) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = app.repo.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    // What's New (Localized whatsnew.md / whatsnew.ru.md or Latest Release Notes)
                    if (releaseNotes.isNotEmpty() || !latestRelease?.name.isNullOrBlank()) {
                        item(key = "changelog") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdSpacing.md),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(MdSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NewReleases,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (latestRelease != null) {
                                                    s.whatsNewTitle(latestRelease.tagName)
                                                } else {
                                                    s.whatsNewPlainTitle
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        latestRelease?.publishedAt?.let { published ->
                                            Text(
                                                text = FormatUtils.formatIsoDate(published, s),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (releaseNotes.isEmpty() && !latestRelease?.name.isNullOrBlank()) {
                                        Text(
                                            text = latestRelease.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        MarkdownBlocksView(releaseNotes)
                                    }
                                }
                            }
                        }
                    }

                    // Localized README (readme.md / readme.ru.md)
                    if (readmeBlocks.isNotEmpty()) {
                        item(key = "readme") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdSpacing.md)
                                    .animateContentSize(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                Column(modifier = Modifier.padding(MdSpacing.md)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showReadme = !showReadme }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Description,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = s.readmeTitle,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                        Icon(
                                            imageVector = if (showReadme) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = null
                                        )
                                    }

                                    AnimatedVisibility(visible = showReadme) {
                                        Column(
                                            modifier = Modifier.padding(top = MdSpacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                                        ) {
                                            MarkdownBlocksView(readmeBlocks)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Release History (expandable if > 1)
                    if (app.releases.size > 1) {
                        item(key = "history") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdSpacing.md)
                                    .animateContentSize(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                Column(modifier = Modifier.padding(MdSpacing.md)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showOlderReleases = !showOlderReleases }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.History,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = s.releaseHistoryTitle(app.releases.size),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                        Icon(
                                            imageVector = if (showOlderReleases) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = null
                                        )
                                    }

                                    AnimatedVisibility(visible = showOlderReleases) {
                                        Column(
                                            modifier = Modifier.padding(top = MdSpacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                                        ) {
                                            app.releases.forEachIndexed { idx, release ->
                                                if (idx > 0) {
                                                    HorizontalDivider(
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = release.tagName,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = buildString {
                                                                append(FormatUtils.formatIsoDate(release.publishedAt, s))
                                                                release.primaryApk?.size?.let {
                                                                    append(" · ${FormatUtils.formatBytes(it, s)}")
                                                                }
                                                                if (release.totalApkDownloads > 0) {
                                                                    append(" · ${release.totalApkDownloads} ${s.downloadsShort}")
                                                                }
                                                            },
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (release.primaryApk != null) {
                                                        FilledTonalButton(
                                                            onClick = { onInstallOrUpdate(release) },
                                                            shape = CircleShape,
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                            modifier = Modifier.height(34.dp)
                                                        ) {
                                                            Icon(Icons.Rounded.Download, null, Modifier.size(15.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("APK", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Technical Info & Links
                    item(key = "links") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(MdSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                            ) {
                                Text(
                                    text = s.infoAndLinksTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                InfoRow(s.repoLabel, app.repo.fullName)
                                app.packageId?.let { InfoRow(s.packageLabel, it) }
                                app.repo.language?.let { InfoRow(s.languageLabel, it) }
                                app.repo.license?.spdxId?.takeIf { it != "NOASSERTION" }?.let {
                                    InfoRow(s.licenseLabel, it)
                                }
                                InfoRow(s.updatedLabel, FormatUtils.formatIsoDate(app.repo.pushedAt ?: app.repo.updatedAt, s))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenUrl(app.repo.htmlUrl) },
                                        shape = CircleShape,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Code, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("GitHub")
                                    }
                                    app.siteUrl?.let { site ->
                                        FilledTonalButton(
                                            onClick = { onOpenUrl(site) },
                                            shape = CircleShape,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Language, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.website)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailActionArea(
    app: StoreApp,
    downloadState: DownloadState?,
    onInstallOrUpdate: () -> Unit,
    onOpenInstalledApp: () -> Unit,
    onUninstallApp: () -> Unit,
    onOpenSystemAppInfo: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenGitHub: () -> Unit
) {
    val s = LocalStrings.current

    if (downloadState is DownloadState.Downloading) {
        Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.downloadingRelease(downloadState.releaseTag),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${FormatUtils.formatBytes(downloadState.bytesRead, s)} / ${FormatUtils.formatBytes(downloadState.totalBytes, s)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (downloadState.progress >= 0f) {
                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                )
            }
            OutlinedButton(
                onClick = onCancelDownload,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(s.cancelDownload)
            }
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            !app.hasApkRelease -> {
                Button(
                    onClick = onOpenGitHub,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.openOnGitHub,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            app.installStatus == InstallStatus.UPDATE_AVAILABLE -> {
                Button(
                    onClick = onInstallOrUpdate,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.SystemUpdateAlt, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${s.update} ${app.latestVersionName.orEmpty()}".trim(),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalIconButton(
                    onClick = onOpenInstalledApp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = s.open, modifier = Modifier.size(20.dp))
                }
                FilledTonalIconButton(
                    onClick = onUninstallApp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.uninstall, modifier = Modifier.size(20.dp))
                }
            }

            app.installStatus == InstallStatus.INSTALLED_UP_TO_DATE -> {
                Button(
                    onClick = onOpenInstalledApp,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = s.open,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalIconButton(
                    onClick = onInstallOrUpdate,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = s.reinstallApk, modifier = Modifier.size(20.dp))
                }
                FilledTonalIconButton(
                    onClick = onOpenSystemAppInfo,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = s.appInfoSystem, modifier = Modifier.size(20.dp))
                }
                FilledTonalIconButton(
                    onClick = onUninstallApp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.uninstall, modifier = Modifier.size(20.dp))
                }
            }

            else -> {
                val sizeLabel = app.latestApk?.size?.takeIf { it > 0L }?.let {
                    " · ${FormatUtils.formatBytes(it, s)}"
                }.orEmpty()
                Button(
                    onClick = onInstallOrUpdate,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${s.install}$sizeLabel",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailingStar: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (trailingStar) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MarkdownBlocksView(blocks: List<ReleaseNoteBlock>) {
    blocks.forEach { block ->
        when (block) {
            is ReleaseNoteBlock.Heading -> {
                Text(
                    text = block.text,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            is ReleaseNoteBlock.Bullet -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = block.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            is ReleaseNoteBlock.Paragraph -> {
                Text(
                    text = block.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
