package com.semyqofu.qohub.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.semyqofu.qohub.BuildConfig
import com.semyqofu.qohub.data.model.StoreSettings
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.StoreUiState
import com.semyqofu.qohub.ui.components.QohubBrandLogo
import com.semyqofu.qohub.ui.i18n.AppLanguage
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.i18n.localizedLabel
import com.semyqofu.qohub.ui.theme.MdSpacing
import com.semyqofu.qohub.ui.theme.ThemeMode
import com.semyqofu.qohub.ui.theme.ThemePalette

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    state: StoreUiState,
    hasFloatingBottomBar: Boolean,
    onUpdateSettings: ((StoreSettings) -> StoreSettings) -> Unit,
    onOpenUrl: (String) -> Unit,
    onClearApkCache: () -> Unit,
    onClearImageCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val settings = state.settings
    var showUsernameDialog by remember { mutableStateOf(false) }
    var showTokenDialog by remember { mutableStateOf(false) }
    val bottomPadding = if (hasFloatingBottomBar) 104.dp else MdSpacing.lg

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = MdSpacing.md,
                end = MdSpacing.md,
                top = MdSpacing.sm,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
        ) {
            item(key = "title") {
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // GitHub Developer Profile Card
            item(key = "profile") {
                val user = state.user
                val username = user?.login ?: settings.githubUsername
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(MdSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.md)
                        ) {
                            Surface(
                                shape = MaterialShapes.Cookie9Sided.toShape(),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(64.dp)
                            ) {
                                if (!user?.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = user.avatarUrl,
                                        contentDescription = username,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user?.name?.takeIf { it.isNotBlank() } ?: username,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "github.com/$username",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val subtitle = buildString {
                                    append(s.reposCount(state.apps.size))
                                    state.rateLimitRemaining?.let { append(" · API: $it") }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                            FilledTonalButton(
                                onClick = { onOpenUrl(user?.htmlUrl ?: "https://github.com/$username") },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("GitHub")
                            }
                            OutlinedButton(
                                onClick = { showUsernameDialog = true },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Edit, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.sourceButton)
                            }
                        }
                    }
                }
            }

            // Appearance Card
            item(key = "appearance") {
                SettingsSectionCard(
                    title = s.appearanceSection,
                    icon = Icons.Rounded.Palette
                ) {
                    Text(
                        text = s.languageTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(MdSpacing.xs))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        val languages = AppLanguage.entries
                        languages.forEachIndexed { index, langOption ->
                            ToggleButton(
                                checked = settings.language == langOption,
                                onCheckedChange = {
                                    onUpdateSettings { st -> st.copy(language = langOption) }
                                },
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    languages.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = langOption.localizedLabel(s),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(MdSpacing.sm))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(Modifier.height(MdSpacing.sm))

                    Text(
                        text = s.appThemeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(MdSpacing.xs))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        val modes = ThemeMode.entries
                        modes.forEachIndexed { index, mode ->
                            val icon = when (mode) {
                                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                            }
                            ToggleButton(
                                checked = settings.themeMode == mode,
                                onCheckedChange = {
                                    onUpdateSettings { st -> st.copy(themeMode = mode) }
                                },
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = mode.localizedLabel(s),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Spacer(Modifier.height(MdSpacing.sm))
                        SettingsSwitchRow(
                            title = s.dynamicColorsTitle,
                            subtitle = s.dynamicColorsSubtitle,
                            checked = settings.dynamicColor,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { st -> st.copy(dynamicColor = enabled) }
                            }
                        )
                    }

                    if (!settings.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        Spacer(Modifier.height(MdSpacing.sm))
                        Text(
                            text = s.colorPaletteLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(MdSpacing.xs))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            ThemePalette.entries.forEach { palette ->
                                val selected = settings.palette == palette
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            },
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            onUpdateSettings { s -> s.copy(palette = palette) }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(palette.previewSeed),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = palette.localizedLabel(s),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(MdSpacing.xs))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(Modifier.height(MdSpacing.xs))

                    SettingsSwitchRow(
                        title = s.amoledTitle,
                        subtitle = s.amoledSubtitle,
                        checked = settings.amoledDark,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { st -> st.copy(amoledDark = enabled) }
                        }
                    )
                }
            }

            // Store & Behavior Card
            item(key = "behavior") {
                SettingsSectionCard(
                    title = s.storeBehaviorSection,
                    icon = Icons.Rounded.Tune
                ) {
                    SettingsSwitchRow(
                        title = s.autoCheckTitle,
                        subtitle = s.autoCheckSubtitle,
                        checked = settings.autoCheckUpdatesOnLaunch,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { st -> st.copy(autoCheckUpdatesOnLaunch = enabled) }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MdSpacing.xs),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    SettingsSwitchRow(
                        title = s.autoDeleteApkTitle,
                        subtitle = s.autoDeleteApkSubtitle,
                        checked = settings.autoDeleteApkAfterInstall,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { st -> st.copy(autoDeleteApkAfterInstall = enabled) }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MdSpacing.xs),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    SettingsSwitchRow(
                        title = s.showOtherProjectsTitle,
                        subtitle = s.showOtherProjectsSubtitle,
                        checked = settings.showOtherProjects,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { st -> st.copy(showOtherProjects = enabled) }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MdSpacing.xs),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showTokenDialog = true }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.githubTokenTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (settings.githubToken.isBlank()) {
                                    s.tokenUnsetSubtitle
                                } else {
                                    s.tokenSetSubtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (settings.githubToken.isBlank()) s.add else s.edit,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Storage Card
            item(key = "storage") {
                SettingsSectionCard(
                    title = s.storageSection,
                    icon = Icons.Rounded.Storage
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.apkCacheTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = s.apkCacheSubtitle(
                                    state.cachedApks.size,
                                    FormatUtils.formatBytes(state.totalCachedApkBytes, s)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onClearApkCache,
                            enabled = state.cachedApks.isNotEmpty(),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.CleaningServices, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.clear)
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MdSpacing.sm),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.imageCacheTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = FormatUtils.formatBytes(state.imageCacheBytes, s),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onClearImageCache,
                            shape = CircleShape
                        ) {
                            Text(s.clear)
                        }
                    }
                }
            }

            // About Card
            item(key = "about") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenUrl("https://semyqofu.github.io/") }
                            .padding(MdSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.md)
                    ) {
                        QohubBrandLogo(size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "qohub v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.aboutQohubSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showUsernameDialog) {
        var input by remember { mutableStateOf(settings.githubUsername) }
        AlertDialog(
            onDismissRequest = { showUsernameDialog = false },
            title = { Text(s.githubSourceDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                    Text(
                        text = s.githubSourceDialogBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text("GitHub username") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = input.trim().ifBlank { "semyqofu" }
                        onUpdateSettings { st -> st.copy(githubUsername = cleaned) }
                        showUsernameDialog = false
                    }
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUsernameDialog = false }) {
                    Text(s.cancel)
                }
            }
        )
    }

    if (showTokenDialog) {
        var input by remember { mutableStateOf(settings.githubToken) }
        AlertDialog(
            onDismissRequest = { showTokenDialog = false },
            title = { Text(s.githubTokenDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                    Text(
                        text = s.githubTokenDialogBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text("ghp_... / github_pat_...") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateSettings { st -> st.copy(githubToken = input.trim()) }
                        showTokenDialog = false
                    }
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTokenDialog = false }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
    ) {
        Column(modifier = Modifier.padding(MdSpacing.md)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                modifier = Modifier.padding(bottom = MdSpacing.sm)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
