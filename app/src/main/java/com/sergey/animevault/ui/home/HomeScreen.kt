package com.sergey.animevault.ui.home

import com.sergey.animevault.ui.title.animeTitle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.sergey.animevault.ui.components.VaultAdaptiveHero
import com.sergey.animevault.ui.components.VaultEmptyState
import com.sergey.animevault.ui.design.VaultSpacing
import com.sergey.animevault.ui.design.VaultRadius
import com.sergey.animevault.ui.design.VaultSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergey.animevault.data.metadata.TenraiCatalogItem
import com.sergey.animevault.ui.components.VaultArtwork
import com.sergey.animevault.ui.components.VaultPrimaryButton
import com.sergey.animevault.ui.components.VaultSectionHeader
import com.sergey.animevault.ui.components.VaultSkeletonBlock
import com.sergey.animevault.ui.components.VaultTopBarAction
import com.sergey.animevault.ui.components.WatchProgressBar
import com.sergey.animevault.ui.components.vaultClickable
import com.sergey.animevault.ui.components.vaultTitleArtwork
import com.sergey.animevault.ui.theme.LocalVaultColors
import com.sergey.animevault.util.formatEpisodeNumber

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onOpenOffline: () -> Unit,
    onOpenOnline: () -> Unit,
    onOpenClips: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenLocalTitle: (Long) -> Unit,
    onPlayLocalEpisode: (Long) -> Unit,
    onOpenOnlineTitle: (String, String) -> Unit,
    onPlayOnlineEpisode: (String, String, String) -> Unit,
    onDiscoverTitle: (String) -> Unit,
    onOpenCalendar: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(state, onOpenOffline, onOpenOnline, onOpenClips, onOpenSettings, onOpenStatistics,
        onOpenLocalTitle, onPlayLocalEpisode, onOpenOnlineTitle, onPlayOnlineEpisode, onDiscoverTitle,
        viewModel::refreshDiscovery, viewModel::nextFeatured, viewModel::toggleFeaturedFavorite, onOpenCalendar)
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onOpenOffline: () -> Unit,
    onOpenOnline: () -> Unit,
    onOpenClips: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenLocalTitle: (Long) -> Unit,
    onPlayLocalEpisode: (Long) -> Unit,
    onOpenOnlineTitle: (String, String) -> Unit,
    onPlayOnlineEpisode: (String, String, String) -> Unit,
    onDiscoverTitle: (String) -> Unit,
    onRefresh: () -> Unit,
    onNextFeatured: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenCalendar: (() -> Unit)? = null,
) {
    val playContinue: (HomeContinueItem) -> Unit = { item ->
        when (item) {
            is HomeContinueItem.Local -> onPlayLocalEpisode(item.episodeId)
            is HomeContinueItem.Online -> onPlayOnlineEpisode(item.providerId, item.releaseId, item.episodeId)
        }
    }
    val feed = uiState.discovery
    val current = uiState.continueWatching.firstOrNull()
    val featured = feed.featured
    val featuredIsCurrent = current is HomeContinueItem.Online && featured != null &&
        current.providerId == featured.providerId && current.releaseId == featured.id
    val ongoing = feed.releases.filter { it.isOngoing }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 780.dp).fillMaxSize(),
            contentPadding = PaddingValues(bottom = VaultSpacing.xxl),
        ) {
            item(key = "masthead") {
                HomeMasthead(onOpenOnline, onOpenOffline, onOpenClips, onOpenStatistics, onOpenSettings, onOpenCalendar)
            }
            if (current != null) {
                item(key = "current") {
                    HomeCurrentBroadcast(current, onPlay = { playContinue(current) })
                    if (featuredIsCurrent) {
                        HomeFeatureActions(
                            uiState, onOpenOnlineTitle, onNextFeatured, onToggleFavorite,
                            Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }
            if (!featuredIsCurrent && (featured != null || current == null)) {
                item(key = "feature") {
                    HomeHero(uiState, onOpenOnline, onOpenOnlineTitle, onPlayOnlineEpisode, onNextFeatured, onToggleFavorite)
                }
            }
            if (uiState.continueWatching.size > 1) {
                item(key = "continue-heading") { VaultSectionHeader("Продолжить просмотр") }
                items(uiState.continueWatching.drop(1), key = { "continue:${it.stableKey}" }) { item ->
                    HomeProgramRow(animeTitle(item), item.posterUri, continueSubtitle(item)) { playContinue(item) }
                }
            }
            programSection("today", "Новые серии сегодня", feed.today, onDiscoverTitle)
            if (ongoing.isNotEmpty()) {
                item(key = "ongoing-heading") { VaultSectionHeader("Сейчас выходит") }
                items(ongoing, key = { "ongoing:${it.providerId}|${it.id}" }) { release ->
                    HomeProgramRow(animeTitle(release), release.posterUrl,
                        listOfNotNull(release.year?.toString(), release.type).joinToString(" · ")) {
                        onOpenOnlineTitle(release.providerId, release.id)
                    }
                }
            }
            val discovery = feed.releases.filterNot { it.isOngoing }.take(12)
            if (discovery.isNotEmpty()) {
                item(key = "discovery-heading") { VaultSectionHeader("Из каталога") }
                items(discovery, key = { "discovery:${it.providerId}|${it.id}" }) { release ->
                    val saved = "${release.providerId}|${release.id}" in uiState.onlineFavoriteKeys
                    HomeProgramRow(animeTitle(release), release.posterUrl,
                        listOfNotNull(release.year?.toString(), release.type, "В библиотеке".takeIf { saved }).joinToString(" · ")) {
                        onOpenOnlineTitle(release.providerId, release.id)
                    }
                }
            }
            if (feed.loading && feed.releases.isEmpty()) {
                item(key = "catalog-loading") {
                    VaultSectionHeader("Загружаем каталог")
                    repeat(2) {
                        VaultSkeletonBlock(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp).height(56.dp))
                    }
                }
            }
            programSection("season", "Текущий сезон", feed.season, onDiscoverTitle)
            programSection("upcoming", "Скоро", feed.upcoming, onDiscoverTitle)
            if (uiState.recentlyAdded.isNotEmpty()) {
                item(key = "local-heading") { VaultSectionHeader("На вашем устройстве") }
                items(uiState.recentlyAdded, key = { "local:${it.id}" }) { title ->
                    HomeProgramRow(animeTitle(title), title.posterUri, "${title.episodeCount} серий") {
                        onOpenLocalTitle(title.id)
                    }
                }
            }
            feed.message?.let { message ->
                item(key = "retry") {
                    VaultEmptyState(Icons.Outlined.Search, message,
                        "Сохранённые тайтлы и продолжение просмотра остаются доступны.",
                        actionLabel = "Повторить", onAction = onRefresh)
                }
            }
        }
    }
}

@Composable
private fun HomeHero(
    uiState: HomeUiState,
    onOpenCatalog: () -> Unit,
    onOpenTitle: (String, String) -> Unit,
    onPlay: (String, String, String) -> Unit,
    onNext: () -> Unit,
    onFavorite: () -> Unit,
) {
    val feed = uiState.discovery
    val featured = feed.featured
    val visibleDetails = feed.featuredDetails?.takeIf { it.providerId == featured?.providerId && it.id == featured?.id }
    val resume = uiState.continueWatching.filterIsInstance<HomeContinueItem.Online>()
        .firstOrNull { it.providerId == featured?.providerId && it.releaseId == featured?.id }
    if (featured == null) {
        if (feed.loading) {
            VaultSectionHeader("Загружаем подборку")
            VaultSkeletonBlock(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(96.dp))
        } else {
            VaultEmptyState(Icons.Outlined.Search, "Найдите аниме",
                "Выберите тайтл в каталоге.", actionLabel = "Открыть каталог", onAction = onOpenCatalog)
        }
        return
    }
    Column(Modifier.fillMaxWidth()) {
        VaultSectionHeader("Из афиши")
        VaultAdaptiveHero(
            title = animeTitle(featured),
            bannerSources = feed.featuredArtwork,
            posterSources = vaultTitleArtwork(providerPoster = featured.posterUrl),
            details = {
                val meta = listOfNotNull(featured.year?.toString(), featured.type,
                    featured.episodeCount?.let { "$it серий" })
                if (meta.isNotEmpty()) Text(meta.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                visibleDetails?.genres?.takeIf { it.isNotEmpty() }?.let { genres ->
                    Text(genres.take(3).joinToString(" · "), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            actions = {
                Column(verticalArrangement = Arrangement.spacedBy(VaultSpacing.md)) {
                    visibleDetails?.description?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 3,
                            overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    resume?.let {
                        Text(continueSubtitle(it), style = MaterialTheme.typography.labelMedium)
                        WatchProgressBar(it.progressFraction, Modifier.fillMaxWidth().height(VaultSize.progress))
                    }
                    val episode = visibleDetails?.episodes?.firstOrNull { it.hasStream }
                    VaultPrimaryButton(
                        text = when {
                            resume != null -> "Продолжить"
                            episode != null -> "Смотреть"
                            else -> "Открыть тайтл"
                        },
                        onClick = {
                            when {
                                resume != null -> onPlay(resume.providerId, resume.releaseId, resume.episodeId)
                                episode != null -> onPlay(featured.providerId, featured.id, episode.id)
                                else -> onOpenTitle(featured.providerId, featured.id)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Outlined.PlayArrow,
                    )
                    HomeFeatureActions(uiState, onOpenTitle, onNext, onFavorite)
                }
            })
    }
}

@Composable
private fun HomeFeatureActions(
    uiState: HomeUiState,
    onOpenTitle: (String, String) -> Unit,
    onNext: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feed = uiState.discovery
    val featured = feed.featured ?: return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VaultSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { onOpenTitle(featured.providerId, featured.id) },
            modifier = Modifier.weight(1f).heightIn(min = VaultSize.touchTarget),
        ) { Text("О тайтле") }
        if (feed.featuredDetails?.let { it.providerId == featured.providerId && it.id == featured.id } == true) {
            val favorite = "${featured.providerId}|${featured.id}" in uiState.onlineFavoriteKeys
            VaultTopBarAction(
                if (favorite) Icons.Outlined.Check else Icons.Outlined.Add,
                if (favorite) "Убрать из библиотеки" else "Добавить в библиотеку",
                onFavorite,
            )
        }
        if (feed.releases.size > 1) {
            VaultTopBarAction(Icons.Outlined.ChevronRight, "Следующий тайтл", onNext)
        }
    }
}

@Composable
private fun HomeMasthead(
    onOpenCatalog: () -> Unit,
    onOpenOffline: () -> Unit,
    onOpenClips: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCalendar: (() -> Unit)?,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ANIMEVAULT", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            VaultTopBarAction(Icons.Outlined.Search, "Найти аниме", onOpenCatalog)
            Box {
                VaultTopBarAction(Icons.Outlined.MoreVert, "Ещё", { showMenu = true })
                DropdownMenu(showMenu, { showMenu = false }) {
                    if (onOpenCalendar != null) {
                        DropdownMenuItem(text = { Text("Календарь релизов") }, onClick = {
                            showMenu = false
                            onOpenCalendar()
                        })
                    }
                    DropdownMenuItem(text = { Text("На устройстве") }, onClick = { showMenu = false; onOpenOffline() })
                    DropdownMenuItem(text = { Text("Клипы") }, onClick = { showMenu = false; onOpenClips() })
                    DropdownMenuItem(text = { Text("Статистика") }, onClick = { showMenu = false; onOpenStatistics() })
                    DropdownMenuItem(text = { Text("Настройки") }, onClick = { showMenu = false; onOpenSettings() })
                }
            }
        }
        val typography = MaterialTheme.typography
        val headingStyle = if (LocalDensity.current.fontScale > 1.3f) typography.headlineLarge
            else typography.displayLarge
        Text("Что посмотрим?", Modifier.semantics { heading() }, style = headingStyle)
    }
}

@Composable
private fun HomeCurrentBroadcast(item: HomeContinueItem, onPlay: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onPlay,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        color = colors.secondary,
        contentColor = colors.onSecondary,
    ) {
        Column {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Продолжить просмотр", style = MaterialTheme.typography.labelMedium)
                    Text(animeTitle(item), style = MaterialTheme.typography.headlineMedium)
                    Text(continueSubtitle(item), style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Outlined.PlayArrow, null, Modifier.size(32.dp))
            }
            WatchProgressBar(item.progressFraction, Modifier.fillMaxWidth().height(VaultSize.progress),
                accent = colors.onSecondary, trackColor = colors.onSecondary.copy(alpha = .2f))
        }
    }
}

private fun LazyListScope.programSection(
    keyPrefix: String,
    title: String,
    releases: List<TenraiCatalogItem>,
    onSelect: (String) -> Unit,
) {
    if (releases.isEmpty()) return
    item(key = "$keyPrefix-heading") { VaultSectionHeader(title) }
    items(releases, key = { "$keyPrefix:${it.malId}" }) { release ->
        HomeProgramRow(animeTitle(release), release.imageUrl,
            listOfNotNull(release.year?.toString(), release.type).joinToString(" · ")) { onSelect(release.title) }
    }
}

@Composable
private fun HomeProgramRow(title: String, poster: String?, metadata: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VaultArtwork(vaultTitleArtwork(providerPoster = poster), Modifier.width(42.dp).aspectRatio(2f / 3f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (metadata.isNotBlank()) {
                    Text(metadata, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium)
                }
            }
            Icon(Icons.Outlined.ChevronRight, null, Modifier.size(20.dp))
        }
    }
}

@Composable
fun ContinueWatchingCard(item: HomeContinueItem, onClick: () -> Unit, modifier: Modifier = Modifier, fillAvailableWidth: Boolean = false) {
    val displayTitle = animeTitle(item)
    val cardWidth = 264.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
    Column((if (fillAvailableWidth) modifier.fillMaxWidth() else modifier.width(cardWidth)).clip(RoundedCornerShape(VaultRadius.small))
        .semantics(mergeDescendants = true) { contentDescription = "Продолжить $displayTitle, ${continueSubtitle(item)}" }
        .vaultClickable(onClick = onClick), verticalArrangement = Arrangement.spacedBy(VaultSpacing.sm)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp))) {
            VaultArtwork(vaultTitleArtwork(providerPoster = item.posterUri), Modifier.fillMaxSize())
            Surface(Modifier.align(Alignment.Center), color = Color.Black.copy(alpha = .7f), shape = RoundedCornerShape(50)) {
                Icon(Icons.Outlined.PlayArrow, null, Modifier.padding(12.dp).size(24.dp),
                    tint = LocalVaultColors.current.action)
            }
            WatchProgressBar(item.progressFraction, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(VaultSize.progress))
        }
        Text(displayTitle, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(continueSubtitle(item), modifier = Modifier.padding(bottom = VaultSpacing.sm),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

private fun continueSubtitle(item: HomeContinueItem): String {
    val episode = when (item) {
        is HomeContinueItem.Local -> item.episodeNumber
        is HomeContinueItem.Online -> item.episodeOrdinal
    }
    val position = when (item) { is HomeContinueItem.Local -> item.positionMs; is HomeContinueItem.Online -> item.positionMs }
    val duration = when (item) { is HomeContinueItem.Local -> item.durationMs; is HomeContinueItem.Online -> item.durationMs }
    return listOfNotNull(episode?.let { "Серия ${formatEpisodeNumber(it)}" },
        duration.takeIf { it > position && it > 0 }?.let { "осталось ${(it - position + 59_999) / 60_000} мин" })
        .joinToString(" · ").ifEmpty { "Продолжить просмотр" }
}
