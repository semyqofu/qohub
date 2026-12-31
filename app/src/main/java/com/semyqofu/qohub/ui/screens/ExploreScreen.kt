package com.semyqofu.qohub.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.semyqofu.qohub.data.model.InstallStatus
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.data.remote.KnownAppsCatalog
import com.semyqofu.qohub.ui.ExploreFilter
import com.semyqofu.qohub.ui.FormatUtils
import com.semyqofu.qohub.ui.StoreUiState
import com.semyqofu.qohub.ui.i18n.LocalStrings
import com.semyqofu.qohub.ui.i18n.localizedLabel
import com.semyqofu.qohub.ui.theme.MdSpacing

@Composable
fun ExploreScreen(
    state: StoreUiState,
    hasFloatingBottomBar: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (ExploreFilter) -> Unit,
    onOpenApp: (StoreApp) -> Unit,
    onInstallOrUpdate: (StoreApp) -> Unit,
    onOpenInstalledApp: (StoreApp) -> Unit,
    onCancelDownload: (String) -> Unit,
    onOpenGitHub: (StoreApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val filtered = remember(state.apps, state.exploreQuery, state.exploreFilter, s.lang) {
        val q = state.exploreQuery.trim().lowercase()
        state.apps.filter { app ->
            val matchesFilter = when (state.exploreFilter) {
                ExploreFilter.ALL -> true
                ExploreFilter.ANDROID -> app.isAndroidApp
                ExploreFilter.INSTALLED -> app.installedVersion != null
                ExploreFilter.UPDATES -> app.installStatus == InstallStatus.UPDATE_AVAILABLE
                ExploreFilter.OTHER -> !app.isAndroidApp
            }
            if (!matchesFilter) return@filter false
            if (q.isEmpty()) return@filter true
            listOfNotNull(
                app.displayName,
                app.repo.name,
                KnownAppsCatalog.localizedSummary(app, s),
                app.repo.description,
                app.packageId,
                app.repo.language,
                app.category.localizedLabel(s)
            ).any { it.lowercase().contains(q) } ||
                app.repo.topics.any { it.lowercase().contains(q) }
        }
    }

    val totalStars = remember(state.apps) { state.apps.sumOf { it.repo.stargazersCount } }
    val totalDownloads = remember(state.apps) { state.apps.sumOf { it.totalDownloads } }
    val bottomPadding = if (hasFloatingBottomBar) 104.dp else MdSpacing.lg

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = MdSpacing.sm, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            item(key = "title") {
                Column(modifier = Modifier.padding(horizontal = MdSpacing.md)) {
                    Text(
                        text = s.exploreTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.exploreSubtitle(state.settings.githubUsername),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Expressive Pill Search Bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = state.exploreQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text(s.searchPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (state.exploreQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = s.clear)
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MdSpacing.md)
                )
            }

            // Filter Chips
            item(key = "filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = MdSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    items(ExploreFilter.entries, key = { it.name }) { filter ->
                        FilterChip(
                            selected = state.exploreFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.localizedLabel(s),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = CircleShape
                        )
                    }
                }
            }

            // Quick Stats Strip
            item(key = "stats") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MdSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    StatMiniCard(
                        icon = Icons.Rounded.Apps,
                        value = state.apps.size.toString(),
                        label = s.statProjects,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        icon = Icons.Rounded.Download,
                        value = FormatUtils.formatCount(totalDownloads, s),
                        label = s.statDownloads,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        icon = Icons.Rounded.Star,
                        value = FormatUtils.formatCount(totalStars, s),
                        label = s.statStars,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = MdSpacing.xxl, horizontal = MdSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = s.nothingFound,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = s.tryAnotherQuery,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val androidPart = filtered.filter { it.isAndroidApp }
                val otherPart = filtered.filter { !it.isAndroidApp }

                if (androidPart.isNotEmpty()) {
                    item(key = "sec_android") {
                        Text(
                            text = s.androidCountHeader(androidPart.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = MdSpacing.md)
                                .padding(top = MdSpacing.xs)
                        )
                    }
                    items(androidPart, key = { "exp_${it.id}" }) { app ->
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

                if (otherPart.isNotEmpty()) {
                    item(key = "sec_other") {
                        Text(
                            text = s.otherReposCountHeader(otherPart.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = MdSpacing.md)
                                .padding(top = MdSpacing.xs)
                        )
                    }
                    items(otherPart, key = { "exp_other_${it.id}" }) { app ->
                        OtherProjectCard(
                            app = app,
                            onClick = { onOpenApp(app) },
                            modifier = Modifier.padding(horizontal = MdSpacing.md)
                        )
                    }
                }
            }

            item { Spacer(Modifier.size(MdSpacing.xs)) }
        }
    }
}

@Composable
private fun StatMiniCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = MdSpacing.sm, horizontal = MdSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
