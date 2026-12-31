package com.semyqofu.qohub.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.qohub.data.model.DownloadState
import com.semyqofu.qohub.data.model.InstallStatus
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.i18n.LocalStrings

/**
 * Compact smart action pill button for app cards (Установить / Обновить / Открыть / Прогресс / GitHub).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppCompactActionButton(
    app: StoreApp,
    downloadState: DownloadState?,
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
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "actionBtnScale"
    )

    val isDownloading = downloadState is DownloadState.Downloading

    AnimatedContent(
        targetState = when {
            isDownloading -> "downloading"
            !app.hasApkRelease -> "github"
            app.installStatus == InstallStatus.UPDATE_AVAILABLE -> "update"
            app.installStatus == InstallStatus.INSTALLED_UP_TO_DATE -> "open"
            else -> "install"
        },
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier.scale(scale),
        label = "actionBtnState"
    ) { mode ->
        when (mode) {
            "downloading" -> {
                val dl = downloadState as? DownloadState.Downloading
                val pct = if (dl != null && dl.progress >= 0f) "${(dl.progress * 100).toInt()}%" else "..."
                FilledTonalButton(
                    onClick = onCancelDownload,
                    shape = CircleShape,
                    interactionSource = interactionSource,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    if (dl != null && dl.progress >= 0f) {
                        CircularProgressIndicator(
                            progress = { dl.progress },
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = pct,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = s.cancel,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            "update" -> {
                Button(
                    onClick = onInstallOrUpdate,
                    shape = CircleShape,
                    interactionSource = interactionSource,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdateAlt,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = s.update,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            "open" -> {
                FilledTonalButton(
                    onClick = onOpenApp,
                    shape = CircleShape,
                    interactionSource = interactionSource,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = s.open,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            "github" -> {
                FilledTonalButton(
                    onClick = onOpenGitHub,
                    shape = CircleShape,
                    interactionSource = interactionSource,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "GitHub",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            else -> {
                Button(
                    onClick = onInstallOrUpdate,
                    shape = CircleShape,
                    interactionSource = interactionSource,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    val sizeHint = app.latestApk?.size?.takeIf { it > 0L }?.let {
                        FormatUtils.formatBytes(it, s)
                    }
                    Text(
                        text = if (sizeHint != null) s.download else s.install,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun InstallStatusBadge(
    status: InstallStatus,
    versionText: String?,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val (bg, fg, label) = when (status) {
        InstallStatus.UPDATE_AVAILABLE -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            "${s.updateBadgePrefix} ${versionText.orEmpty()}".trim()
        )
        InstallStatus.INSTALLED_UP_TO_DATE -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            s.installedBadge
        )
        InstallStatus.NOT_INSTALLED -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            versionText ?: "GitHub"
        )
    }

    androidx.compose.material3.Surface(
        shape = CircleShape,
        color = bg,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}
