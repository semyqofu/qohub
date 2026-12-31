package com.semyqofu.qohub.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.semyqofu.qohub.data.model.CachedApk
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.StoreUiState
import com.semyqofu.qohub.ui.components.AppIconView
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.theme.MdSpacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdatesScreen(
    state: StoreUiState,
    hasFloatingBottomBar: Boolean,
    onRefresh: () -> Unit,
    onUpdateAll: () -> Unit,
    onOpenApp: (StoreApp) -> Unit,
    onInstallOrUpdate: (StoreApp) -> Unit,
    onOpenInstalledApp: (StoreApp) -> Unit,
    onUninstallApp: (StoreApp) -> Unit,
    onCancelDownload: (String) -> Unit,
    onOpenGitHub: (StoreApp) -> Unit,
    onInstallCachedApk: (CachedApk) -> Unit,
    onDeleteCachedApk: (CachedApk) -> Unit,
    onClearAllCachedApks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val bottomPadding = if (hasFloatingBottomBar) 104.dp else MdSpacing.lg
    val updatable = state.updatableApps
    val installed = state.installedApps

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
                item(key = "title") {
                    Text(
                        text = s.updatesTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = MdSpacing.md)
                    )
                }

                // Hero Status Card
                item(key = "status_hero") {
                    val hasUpdates = updatable.isNotEmpty()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MdSpacing.md),
                        shape = RoundedCornerShape(28.dp),
                        color = if (hasUpdates) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(MdSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MdSpacing.md)
                            ) {
                                Surface(
                                    shape = if (hasUpdates) {
                                        MaterialShapes.SoftBurst.toShape()
                                    } else {
                                        MaterialShapes.Cookie9Sided.toShape()
                                    },
                                    color = if (hasUpdates) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (hasUpdates) {
                                                Icons.Rounded.SystemUpdateAlt
                                            } else {
                                                Icons.Rounded.CheckCircle
                                            },
                                            contentDescription = null,
                                            tint = if (hasUpdates) {
                                                MaterialTheme.colorScheme.onTertiary
                                            } else {
                                                MaterialTheme.colorScheme.onPrimary
                                            },
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (hasUpdates) {
                                            s.updatesCountHeader(updatable.size)
                                        } else {
                                            s.allUpToDate
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (hasUpdates) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                    Text(
                                        text = s.installedSummary(
                                            installed.size,
                                            FormatUtils.formatRelativeTimestamp(state.lastSyncedAtMillis, s)
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = (if (hasUpdates) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }).copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                                if (hasUpdates) {
                                    Button(
                                        onClick = onUpdateAll,
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiary,
                                            contentColor = MaterialTheme.colorScheme.onTertiary
                                        )
                                    ) {
                                        Icon(Icons.Rounded.SystemUpdateAlt, null, Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.updateAll)
                                    }
                                }
                                FilledTonalButton(
                                    onClick = onRefresh,
                                    enabled = !state.isRefreshing,
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.check)
                                }
                            }
                        }
                    }
                }

                // Updatable Apps
                if (updatable.isNotEmpty()) {
                    item(key = "sec_updatable") {
                        Text(
                            text = s.updatesAvailableSection,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                    items(updatable, key = { "upd_${it.id}" }) { app ->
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

                // Installed Apps
                item(key = "sec_installed") {
                    Text(
                        text = s.installedOnDeviceSection(installed.size),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = MdSpacing.md)
                    )
                }

                if (installed.isEmpty()) {
                    item(key = "no_installed") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier.padding(MdSpacing.lg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Android,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = s.noInstalledTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = s.noInstalledSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(installed, key = { "inst_${it.id}" }) { app ->
                        InstalledAppRow(
                            app = app,
                            onClick = { onOpenApp(app) },
                            onOpen = { onOpenInstalledApp(app) },
                            onUninstall = { onUninstallApp(app) },
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }

                // Cached APKs
                if (state.cachedApks.isNotEmpty()) {
                    item(key = "sec_cache") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MdSpacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.cachedApksHeader(FormatUtils.formatBytes(state.totalCachedApkBytes, s)),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(onClick = onClearAllCachedApks) {
                                Text(s.clear)
                            }
                        }
                    }

                    items(state.cachedApks, key = { it.filePath }) { apk ->
                        CachedApkRow(
                            apk = apk,
                            onInstall = { onInstallCachedApk(apk) },
                            onDelete = { onDeleteCachedApk(apk) },
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAppRow(
    app: StoreApp,
    onClick: () -> Unit,
    onOpen: () -> Unit,
    onUninstall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MdSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            AppIconView(app = app, size = 48.dp, cornerRadius = 14.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.installedVersionLine(
                        app.installedVersion?.removePrefix("v").orEmpty(),
                        app.latestVersionName
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(onClick = onOpen) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = s.open)
            }
            IconButton(onClick = onUninstall) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = s.uninstall,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CachedApkRow(
    apk: CachedApk,
    onInstall: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MdSpacing.md, vertical = MdSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            Icon(
                imageVector = Icons.Rounded.InstallMobile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = apk.fileName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${FormatUtils.formatBytes(apk.sizeBytes, s)} · ${FormatUtils.formatRelativeTimestamp(apk.lastModified, s)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onInstall,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
            ) {
                Text(s.install, style = MaterialTheme.typography.labelMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = s.delete)
            }
        }
    }
}
