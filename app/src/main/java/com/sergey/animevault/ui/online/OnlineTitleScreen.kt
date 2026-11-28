package com.sergey.animevault.ui.online

import com.sergey.animevault.ui.design.VaultMotion
import com.sergey.animevault.ui.theme.vaultMotionDuration
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalDensity
import com.sergey.animevault.ui.title.TitleSectionTab
import com.sergey.animevault.ui.title.animeTitle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.sergey.animevault.ui.community.communityDiscussionItems
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sergey.animevault.ui.notifications.rememberNotificationAccess
import com.sergey.animevault.ui.preferences.VaultPersonalTitle
import android.widget.Toast
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.sergey.animevault.AnimeVaultApplication
import com.sergey.animevault.ui.components.VaultFilterChip
import com.sergey.animevault.ui.components.VaultStatusPill
import com.sergey.animevault.ui.library.VaultTitleListPicker
import com.sergey.animevault.ui.preferences.VaultTitleList
import com.sergey.animevault.ui.preferences.vaultOnlineListKey
import com.sergey.animevault.ui.theme.LocalVaultColors
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sergey.animevault.data.download.DownloadEntry
import com.sergey.animevault.ui.downloads.hasMeasuredDownloadProgress
import com.sergey.animevault.data.download.DownloadStatus
import com.sergey.animevault.data.metadata.AnimeThemeInfo
import com.sergey.animevault.data.metadata.AnimeThemeKind
import com.sergey.animevault.data.metadata.TitleCharacter
import com.sergey.animevault.data.metadata.AnimeThemeSong
import com.sergey.animevault.data.metadata.TenraiEpisodeMetadata
import com.sergey.animevault.data.metadata.formatTenraiAirDate
import com.sergey.animevault.data.metadata.matchTenraiEpisode
import com.sergey.animevault.data.online.OnlineEpisode
import com.sergey.animevault.data.online.OnlineTranslationOption
import com.sergey.animevault.data.online.OnlineWatchProgress
import com.sergey.animevault.ui.components.WatchProgressBar
import com.sergey.animevault.ui.components.VaultTopBarAction
import com.sergey.animevault.ui.components.VaultEmptyState
import com.sergey.animevault.ui.components.VaultSkeletonBlock
import com.sergey.animevault.ui.components.vaultClickable
import com.sergey.animevault.util.formatDuration
import com.sergey.animevault.util.formatEpisodeNumber
import com.sergey.animevault.ui.title.UnifiedTitleOverview
import com.sergey.animevault.ui.title.vaultTitleStatus
import com.sergey.animevault.ui.title.UnifiedTitleSourceUi
import com.sergey.animevault.ui.title.UnifiedTitleUiModel

@Composable
fun OnlineTitleRoute(
    viewModel: OnlineTitleViewModel,
    onBack: () -> Unit,
    onPlayEpisode: (String) -> Unit,
    onOpenLocalTitle: (Long) -> Unit,
    onOpenOnlineTitle: (String, String) -> Unit = { _, _ -> },
    onOpenDownloads: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences = (LocalContext.current.applicationContext as AnimeVaultApplication).container.uiPreferences
    val titleLists by preferences.titleLists.collectAsStateWithLifecycle()
    val personalTitles by preferences.personalTitles.collectAsStateWithLifecycle()
    val release = uiState.release
    val titleKey = release?.let { vaultOnlineListKey(it.providerId, it.id) }
    val notificationAccess = rememberNotificationAccess()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var playlistPreparing by remember { mutableStateOf(false) }
    OnlineTitleScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onRetryThemes = viewModel::retryThemes,
        onRetryExtras = viewModel::retryExtras,
        loadCharacterDetails = viewModel::loadCharacterDetails,
        onPlayEpisode = onPlayEpisode,
        onOpenLocalTitle = onOpenLocalTitle,
        onOpenOnlineTitle = onOpenOnlineTitle,
        onOpenDownloads = onOpenDownloads,
        onSelectTranslation = viewModel::selectTranslation,
        onToggleFavorite = viewModel::toggleFavorite,
        onDownloadEpisode = viewModel::downloadEpisode,
        onDownloadSeason = viewModel::downloadSeason,
        onPauseDownload = viewModel::pauseDownload,
        onResumeDownload = viewModel::resumeDownload,
        onRemoveDownload = viewModel::removeDownload,
        titleList = release?.let { titleLists[vaultOnlineListKey(it.providerId, it.id)] } ?: VaultTitleList.NONE,
        onSetTitleList = { list -> titleKey?.let { preferences.setTitleList(it, list) } },
        personal = titleKey?.let(personalTitles::get) ?: VaultPersonalTitle(),
        onRatePersonal = { rating -> titleKey?.let { preferences.setPersonalRating(it, rating) } },
        onSavePersonalNote = { note -> titleKey?.let { preferences.setPersonalNote(it, note) } },
        onToggleEpisodeAlerts = { enabled ->
            titleKey?.let { preferences.setEpisodeAlerts(it, enabled, uiState.selectedTranslationKey) }
            if (enabled) notificationAccess.request()
        },
        onSetEpisodeWatched = viewModel::setEpisodeWatched,
        onMarkSeasonWatched = viewModel::markSeasonWatched,
        playlistPreparing = playlistPreparing,
        onExportPlaylist = {
            val selected = uiState.release
            if (selected != null && !playlistPreparing) scope.launch {
                playlistPreparing = true
                try {
                    val (intent, count) = exportExternalPlaylist(
                        context = context,
                        release = selected,
                        repository = (context.applicationContext as AnimeVaultApplication).container.onlineRepository,
                        preferredQuality = preferences.playbackDefaults().onlineQuality,
                    )
                    context.startActivity(intent)
                    Toast.makeText(context, "Подготовлена очередь: $count серий", Toast.LENGTH_SHORT).show()
                } catch (cancel: CancellationException) {
                    throw cancel
                } catch (problem: Exception) {
                    Toast.makeText(context, problem.message ?: "Не удалось подготовить плейлист", Toast.LENGTH_LONG).show()
                } finally {
                    playlistPreparing = false
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineTitleScreen(
    uiState: OnlineTitleUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRetryThemes: () -> Unit,
    onRetryExtras: () -> Unit,
    loadCharacterDetails: suspend (TitleCharacter) -> TitleCharacter = { it },
    onPlayEpisode: (String) -> Unit,
    onOpenLocalTitle: (Long) -> Unit,
    onOpenOnlineTitle: (String, String) -> Unit = { _, _ -> },
    onOpenDownloads: () -> Unit,
    onSelectTranslation: (String?) -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadEpisode: (String) -> Unit,
    onDownloadSeason: (List<String>, Int?, com.sergey.animevault.data.download.SeasonQualityPolicy, Boolean) -> Unit = { _, _, _, _ -> },
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRemoveDownload: (String) -> Unit,
    titleList: VaultTitleList = VaultTitleList.NONE,
    onSetTitleList: (VaultTitleList) -> Unit = {},
    personal: VaultPersonalTitle = VaultPersonalTitle(),
    onRatePersonal: (Int?) -> Unit = {},
    onSavePersonalNote: (String) -> Unit = {},
    onToggleEpisodeAlerts: (Boolean) -> Unit = {},
    onSetEpisodeWatched: (String, Boolean) -> Unit = { _, _ -> },
    onMarkSeasonWatched: () -> Unit = {},
    onExportPlaylist: () -> Unit = {},
    playlistPreparing: Boolean = false,
) {
    val knownProviders = (LocalContext.current.applicationContext as? AnimeVaultApplication)?.container?.onlineRepository?.providers.orEmpty()
    var showSeasonSheet by rememberSaveable { mutableStateOf(false) }
    var showTranslationSheet by rememberSaveable { mutableStateOf(false) }
    var showLibrarySheet by rememberSaveable { mutableStateOf(false) }
    var showTitleMenu by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableStateOf(TitleContentTab.EPISODES) }
    val listState = rememberLazyListState()
    val titleCollapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 145 } }
    val context = LocalContext.current
    // Discussions belong to AnimeVault, not the current stream provider.
    val communityIdentity = uiState.release?.let {
        com.sergey.animevault.data.community.appCommunityIdentity(it)
    }
    val discussion = if (selectedTab == TitleContentTab.COMMUNITY && communityIdentity != null) {
        com.sergey.animevault.ui.community.rememberCommunityDiscussion(communityIdentity)
    } else null

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (titleCollapsed) MaterialTheme.colorScheme.background else Color.Transparent,
                ),
                title = {
                    Text(
                        text = if (titleCollapsed) uiState.release?.let { animeTitle(it) } ?: "Тайтл" else "",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    VaultTopBarAction(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                },
                actions = {
                    if (uiState.release != null) {
                        VaultTopBarAction(
                            icon = Icons.Outlined.DownloadForOffline,
                            contentDescription = "Открыть скачивания",
                            onClick = onOpenDownloads,
                        )
                        val favoriteTint by animateColorAsState(
                            targetValue = if (uiState.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                            animationSpec = tween(vaultMotionDuration(VaultMotion.fast)),
                            label = "favorite-tint",
                        )
                        VaultTopBarAction(
                            icon = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (uiState.isFavorite) "Убрать из избранного" else "Добавить в избранное",
                            onClick = onToggleFavorite,
                            tint = favoriteTint,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> OnlineTitleLoading(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )

            uiState.release == null -> OnlineTitleError(
                message = uiState.errorMessage ?: "Релиз не найден",
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )

            else -> {
                val release = uiState.release
                com.sergey.animevault.ui.community.CommunityRefreshContainer(discussion) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        val tenrai = uiState.extras?.tenraiOverview
                        val bestPoster = tenrai?.largePosterUrl ?: tenrai?.posterUrl ?: uiState.artworkMetadata?.posterUrl ?: release.posterUrl
                        val linkedLocal = uiState.linkedLocalTitle
                        val onlineCompleted = release.episodes.count { episode ->
                            uiState.progress[episode.id]?.isCompleted == true
                        }
                        val onlineInProgress = release.episodes.count { episode ->
                            val progress = uiState.progress[episode.id]
                            progress != null && !progress.isCompleted && progress.positionMs > 0L
                        }
                        UnifiedTitleOverview(
                            model = UnifiedTitleUiModel(
                                title = animeTitle(release),
                                secondaryTitle = release.englishName ?: tenrai?.englishTitle,
                                poster = bestPoster ?: linkedLocal?.posterUri,
                                providerPoster = release.posterUrl ?: linkedLocal?.posterUri,
                                metadataPoster = tenrai?.largePosterUrl ?: tenrai?.posterUrl ?: uiState.extras?.tenraiPictures?.firstOrNull()?.largeImageUrl,
                                banner = uiState.artworkMetadata?.bannerUrl,
                                genres = release.genres.ifEmpty { tenrai?.genres.orEmpty() },
                                statusLabel = vaultTitleStatus(tenrai?.status ?: uiState.artworkMetadata?.status, release.isOngoing),
                                scoreLabel = tenrai?.score?.let { "★ " + String.format(java.util.Locale.ROOT, "%.1f", it) },
                                year = release.year,
                                type = release.type,
                                season = release.season,
                                totalEpisodes = maxOf(release.episodes.size, linkedLocal?.episodeCount ?: 0),
                                completedEpisodes = maxOf(onlineCompleted, linkedLocal?.completedCount ?: 0),
                                inProgressEpisodes = maxOf(onlineInProgress, linkedLocal?.inProgressCount ?: 0),
                                localTitleId = linkedLocal?.titleId,
                                localTitleName = linkedLocal?.titleName,
                                localEpisodeCount = linkedLocal?.episodeCount ?: 0,
                                onlineSources = if (release.providerId == com.sergey.animevault.data.online.OnlineProviderIds.UNIFIED) {
                                    com.sergey.animevault.data.online.UnifiedReleaseReference.decode(release.id).members.map { member ->
                                        UnifiedTitleSourceUi(member.providerId, member.releaseId,
                                            knownProviders.firstOrNull { it.id == member.providerId }?.name ?: member.providerId, isCurrent = false)
                                    }
                                } else listOf(UnifiedTitleSourceUi(release.providerId, release.id, release.providerName, isCurrent = true)),
                                isOngoing = release.isOngoing,
                            ),
                            primaryActionLabel = uiState.continueEpisodeId?.let { episodeId ->
                                if ((uiState.progress[episodeId]?.positionMs ?: 0L) > 0L) {
                                    "Продолжить просмотр"
                                } else {
                                    "Смотреть"
                                }
                            },
                            onPrimaryAction = uiState.continueEpisodeId?.let { episodeId ->
                                { onPlayEpisode(episodeId) }
                            },
                            onOpenLocal = onOpenLocalTitle,
                            onOpenOnline = onOpenOnlineTitle,
                            scrollState = listState,
                            secondaryActions = {
                                val groupingPreferences = (LocalContext.current.applicationContext as AnimeVaultApplication).container.uiPreferences
                                var separate by remember(release.providerId, release.id) {
                                    mutableStateOf(groupingPreferences.keepReleaseSeparate(release.providerId, release.id))
                                }
                                TextButton(onClick = {
                                    if (release.providerId == com.sergey.animevault.data.online.OnlineProviderIds.UNIFIED) {
                                        val members = com.sergey.animevault.data.online.UnifiedReleaseReference.decode(release.id).members
                                        members.forEach { groupingPreferences.setReleaseSeparate(it.providerId, it.releaseId, true) }
                                        members.firstOrNull()?.let { onOpenOnlineTitle(it.providerId, it.releaseId) }
                                    } else {
                                        separate = !separate
                                        groupingPreferences.setReleaseSeparate(release.providerId, release.id, separate)
                                    }
                                }) {
                                    Text(if (separate) "Разрешить объединение в каталоге" else "Показывать отдельно в каталоге")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(onClick = { showLibrarySheet = true }, modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp)) {
                                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (titleList == VaultTitleList.NONE) "В библиотеку" else titleList.title,
                                                style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    VaultTopBarAction(Icons.Outlined.Share, "Поделиться тайтлом", {
                                        val malId = release.externalIds.malId ?: tenrai?.malId
                                        val text = release.name + (malId?.let { "\nhttps://myanimelist.net/anime/$it" } ?: "")
                                        context.startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND)
                                            .setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, text), "Поделиться"))
                                    })
                                    Box {
                                        VaultTopBarAction(Icons.Outlined.MoreVert, "Действия с тайтлом", { showTitleMenu = true })
                                        DropdownMenu(showTitleMenu, { showTitleMenu = false }) {
                                            DropdownMenuItem(text = { Text("Отметить сезон просмотренным") }, enabled = release.episodes.isNotEmpty(),
                                                onClick = { showTitleMenu = false; onMarkSeasonWatched() })
                                            DropdownMenuItem(text = { Text("Обновить данные") }, onClick = { showTitleMenu = false; onRetry() })
                                        }
                                    }
                                }
                            },
                        )
                    }
                    item(key = "personal-title") {
                        PersonalTitlePanel(
                            personal = personal,
                            translationName = if (personal.translationKey == null) null else
                                uiState.translationOptions.firstOrNull { it.key == personal.translationKey }?.name
                                    ?: "выбранная озвучка",
                            onRate = onRatePersonal,
                            onSaveNote = onSavePersonalNote,
                            onNotify = onToggleEpisodeAlerts,
                        )
                    }
                    item(key = "title-tabs") {
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TitleContentTab.entries) { tab ->
                                TitleSectionTab(tab.title, tab == selectedTab) { selectedTab = tab }
                            }
                        }
                    }
                    release.notification?.let { notification ->
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(notification, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                    if (release.isBlocked) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                            ) {
                                Text(
                                    text = "Источник ограничил онлайн-просмотр этого релиза.",
                                    modifier = Modifier.padding(14.dp),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                    if (uiState.translationOptions.isNotEmpty() && selectedTab == TitleContentTab.EPISODES) {
                        item {
                            TranslationSelectorCard(
                                options = uiState.translationOptions,
                                selectedKey = uiState.selectedTranslationKey,
                                onClick = { showTranslationSheet = true },
                            )
                        }
                    }
                if (selectedTab == TitleContentTab.COMMUNITY && discussion != null) {
                    communityDiscussionItems(discussion)
                }
                    if (selectedTab == TitleContentTab.ABOUT) {
                        val description = release.description?.takeIf(String::isNotBlank) ?: uiState.extras?.tenraiOverview?.synopsis
                        item { ExpandableDescription(description ?: "Описание пока не добавлено.") }
                    }
                    if (selectedTab == TitleContentTab.EXTRAS && (uiState.isThemesLoading || uiState.themes != null || uiState.themesMessage != null)) {
                        item {
                            AnimeMusicSection(
                                info = uiState.themes,
                                isLoading = uiState.isThemesLoading,
                                errorMessage = uiState.themesMessage,
                                onRetry = onRetryThemes,
                            )
                        }
                    }
                    if (selectedTab == TitleContentTab.EXTRAS) {
                        item {
                            OnlineTitleExtrasSection(
                                extras = uiState.extras,
                                isLoading = uiState.isExtrasLoading,
                                errorMessage = uiState.extrasMessage,
                                onRetry = onRetryExtras,
                                loadCharacterDetails = loadCharacterDetails,
                            )
                        }
                    }
                    uiState.downloadMessage?.let { message ->
                        item {
                            Text(
                                text = message,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    if (selectedTab == TitleContentTab.EPISODES) {
                    if (release.episodes.any { it.hasStream }) {
                        item(key = "external-playlist") {
                            Surface(
                                onClick = { if (!playlistPreparing) onExportPlaylist() },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Share, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(if (playlistPreparing) "Подготавливаем очередь…" else "Передать очередь во внешний плеер", style = MaterialTheme.typography.titleSmall)
                                        Text("До 12 серий · M3U для VLC/mpv и совместимых плееров",
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        item(key = "download-season") {
                            Surface(
                                onClick = { showSeasonSheet = true },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.DownloadForOffline, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Скачать сезон", style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Серии",
                            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (release.episodes.isEmpty()) {
                        item {
                            Text(
                                text = "Серии пока не опубликованы.",
                                modifier = Modifier.padding(20.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        items(release.episodes, key = OnlineEpisode::id) { episode ->
                            OnlineEpisodeCard(
                                episode = episode,
                                tenraiMetadata = uiState.extras?.tenraiEpisodes?.let { metadata ->
                                    matchTenraiEpisode(episode, metadata)
                                },
                                progress = uiState.progress[episode.id] ?: OnlineWatchProgress(),
                                download = uiState.downloadsByEpisode[episode.id],
                                onClick = { onPlayEpisode(episode.id) },
                                onDownload = { onDownloadEpisode(episode.id) },
                                onPauseDownload = { onPauseDownload(episode.id) },
                                onResumeDownload = { onResumeDownload(episode.id) },
                                onRemoveDownload = { onRemoveDownload(episode.id) },
                                onSetWatched = { onSetEpisodeWatched(episode.id, it) },
                            )
                            communityIdentity?.let { titleIdentity ->
                                com.sergey.animevault.ui.community.CommunityEntry(
                                    com.sergey.animevault.data.community.appCommunityEpisodeIdentity(titleIdentity, episode),
                                    label = "Обсудить серию",
                                )
                            }
                        }
                    }
                    }
                    item { Spacer(Modifier.height(28.dp)) }
                }
                }
            }
        }
    }

    if (showSeasonSheet && uiState.release != null) {
        SeasonDownloadSheet(
            episodes = uiState.release.episodes,
            busy = uiState.isSeasonPreparing,
            onDismiss = { showSeasonSheet = false },
            onStart = { ids, quality, policy, wifiOnly ->
                onDownloadSeason(ids, quality, policy, wifiOnly)
                showSeasonSheet = false
            },
        )
    }

    if (showLibrarySheet) {
        VaultTitleListPicker(titleList, uiState.isFavorite, onToggleFavorite, onSetTitleList, { showLibrarySheet = false })
    }

    if (showTranslationSheet && uiState.translationOptions.isNotEmpty()) {
        TranslationPickerSheet(
            options = uiState.translationOptions,
            selectedKey = uiState.selectedTranslationKey,
            onSelect = { key ->
                onSelectTranslation(key)
                showTranslationSheet = false
            },
            onDismiss = { showTranslationSheet = false },
        )
    }
}

@Composable
private fun TranslationSelectorCard(
    options: List<OnlineTranslationOption>,
    selectedKey: String?,
    onClick: () -> Unit,
) {
    val selected = options.firstOrNull { it.key == selectedKey }
    val voiceCount = options.count { !it.isSubtitles }
    val subtitleCount = options.count { it.isSubtitles }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.68f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Озвучка и субтитры",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = selected?.name ?: "Автоматический выбор",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (selected == null) {
                        buildList {
                            if (voiceCount > 0) add("Озвучек: $voiceCount")
                            if (subtitleCount > 0) add("Субтитров: $subtitleCount")
                        }.joinToString(" · ")
                    } else {
                        buildList {
                            selected.kind?.takeIf(String::isNotBlank)?.let(::add)
                            if (selected.episodeCount > 0) add("Серий: ${selected.episodeCount}")
                        }.distinct().joinToString(" · ")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            selected?.qualityLabel?.let { label ->
                TranslationBadge(label)
                Spacer(Modifier.width(6.dp))
            }
            if (selected?.isSubtitles == true) {
                TranslationBadge("SUB")
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TranslationPickerSheet(
    options: List<OnlineTranslationOption>,
    selectedKey: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    val normalizedQuery = query.trim()
    val filteredOptions = if (normalizedQuery.isBlank()) {
        options
    } else {
        options.filter { option ->
            option.name.contains(normalizedQuery, ignoreCase = true) ||
                option.kind.orEmpty().contains(normalizedQuery, ignoreCase = true)
        }
    }
    val voices = filteredOptions.filterNot { it.isSubtitles }
    val subtitles = filteredOptions.filter { it.isSubtitles }
    val totalVoiceCount = options.count { !it.isSubtitles }
    val totalSubtitleCount = options.count { it.isSubtitles }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = "Выберите перевод",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = buildList {
                    if (totalVoiceCount > 0) add("Озвучек: $totalVoiceCount")
                    if (totalSubtitleCount > 0) add("Субтитров: $totalSubtitleCount")
                }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (options.size >= TRANSLATION_SEARCH_THRESHOLD) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Найти озвучку") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                        )
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            if (normalizedQuery.isBlank()) {
                item {
                    TranslationOptionRow(
                        option = null,
                        selected = selectedKey == null,
                        onClick = { onSelect(null) },
                    )
                }
            }
            if (voices.isNotEmpty()) {
                item { TranslationSectionHeader("Озвучка") }
                items(voices, key = { "voice:${it.key}" }) { option ->
                    TranslationOptionRow(
                        option = option,
                        selected = option.key == selectedKey,
                        onClick = { onSelect(option.key) },
                    )
                }
            }
            if (subtitles.isNotEmpty()) {
                item { TranslationSectionHeader("Субтитры") }
                items(subtitles, key = { "sub:${it.key}" }) { option ->
                    TranslationOptionRow(
                        option = option,
                        selected = option.key == selectedKey,
                        onClick = { onSelect(option.key) },
                    )
                }
            }
            if (filteredOptions.isEmpty()) {
                item {
                    Text(
                        text = "По этому запросу переводов не найдено",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private const val TRANSLATION_SEARCH_THRESHOLD = 10

@Composable
private fun TranslationSectionHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 6.dp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun TranslationOptionRow(
    option: OnlineTranslationOption?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = option?.name ?: "Авто",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = if (option == null) {
                    "Лучший доступный вариант"
                } else {
                    buildList {
                        option.kind?.takeIf(String::isNotBlank)?.let(::add)
                        if (option.episodeCount > 0) add("Серий: ${option.episodeCount}")
                    }.distinct().joinToString(" · ")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        option?.qualityLabel?.let { label ->
            TranslationBadge(label)
            Spacer(Modifier.width(6.dp))
        }
        if (option?.isSubtitles == true) {
            TranslationBadge("SUB")
            Spacer(Modifier.width(10.dp))
        }
        Icon(
            imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun TranslationBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
        ),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun ExpandableDescription(description: String) {
    var expanded by rememberSaveable(description) { mutableStateOf(false) }
    val canCollapse = description.length > 520 || description.count { it == '\n' } > 5
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .animateContentSize(animationSpec = tween(vaultMotionDuration(VaultMotion.standard))),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.76f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.66f),
        ),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
            Text(
                text = "О тайтле",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                maxLines = if (expanded || !canCollapse) Int.MAX_VALUE else 6,
                overflow = TextOverflow.Ellipsis,
            )
            if (canCollapse) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(if (expanded) "Свернуть" else "Читать полностью")
                }
            }
        }
    }
}

@Composable
private fun AnimeMusicSection(
    info: AnimeThemeInfo?,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
) {
    var expanded by rememberSaveable(info?.malId) { mutableStateOf(false) }
    val collapsedLimit = 3
    val visibleOpenings = when {
        info == null -> emptyList()
        expanded -> info.openings
        else -> info.openings.take(collapsedLimit)
    }
    val visibleEndings = when {
        info == null -> emptyList()
        expanded -> info.endings
        else -> info.endings.take(collapsedLimit)
    }
    val hasHiddenItems = info != null && (
        info.openings.size > collapsedLimit || info.endings.size > collapsedLimit
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.62f),
        ),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Музыка",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (info != null) {
                        Text(
                            text = buildString {
                                append(info.sourceLabel)
                                if (info.malId > 0L) append(" · MAL ${info.malId}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                }
            }

            Spacer(Modifier.height(10.dp))
            when {
                isLoading && info == null -> Text(
                    text = "Ищу названия опенингов и эндингов…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                errorMessage != null && info == null -> {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onRetry) { Text("Повторить") }
                }
                info == null -> Unit
                info.isEmpty -> Text(
                    text = "Для этого тайтла названия OP/ED в каталоге пока не найдены.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> {
                    ThemeSongGroup(
                        title = "Опенинги",
                        kind = AnimeThemeKind.OPENING,
                        songs = visibleOpenings,
                    )
                    if (visibleOpenings.isNotEmpty() && visibleEndings.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                    }
                    ThemeSongGroup(
                        title = "Эндинги",
                        kind = AnimeThemeKind.ENDING,
                        songs = visibleEndings,
                    )
                    if (hasHiddenItems || expanded) {
                        TextButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(
                                if (expanded) "Свернуть" else "Показать все (${info.totalCount})",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSongGroup(
    title: String,
    kind: AnimeThemeKind,
    songs: List<AnimeThemeSong>,
) {
    if (songs.isEmpty()) return
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(4.dp))
    songs.forEachIndexed { index, song ->
        if (index > 0) Spacer(Modifier.height(8.dp))
        ThemeSongRow(song = song, kind = kind)
    }
}

@Composable
private fun ThemeSongRow(
    song: AnimeThemeSong,
    kind: AnimeThemeKind,
) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        ) {
            Text(
                text = when (kind) {
                    AnimeThemeKind.OPENING -> "OP ${song.number ?: ""}".trim()
                    AnimeThemeKind.ENDING -> "ED ${song.number ?: ""}".trim()
                },
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            song.artist?.let { artist ->
                Text(
                    text = artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            song.episodeRange?.let { range ->
                Text(
                    text = range,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun OnlineEpisodeCard(
    episode: OnlineEpisode,
    tenraiMetadata: TenraiEpisodeMetadata?,
    progress: OnlineWatchProgress,
    download: DownloadEntry?,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onPauseDownload: () -> Unit,
    onResumeDownload: () -> Unit,
    onRemoveDownload: () -> Unit,
    onSetWatched: (Boolean) -> Unit,
) {
    val preview = androidx.compose.ui.platform.LocalInspectionMode.current
    var showMenu by rememberSaveable(episode.id) { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .vaultClickable(enabled = episode.hasStream, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (progress.isCompleted) MaterialTheme.colorScheme.surface else LocalVaultColors.current.card,

    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(if (LocalDensity.current.fontScale > 1.3f) 48.dp else 80.dp)
                    .height(56.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                episode.previewUrl?.takeIf { !preview }?.let { previewUrl ->
                    AsyncImage(
                        model = previewUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.36f)),
                                ),
                            ),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.64f),
                ) {
                    Icon(
                        imageVector = when {
                            progress.isCompleted -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.PlayArrow
                        },
                        contentDescription = null,
                        modifier = Modifier.padding(7.dp).size(18.dp),
                        tint = if (progress.isCompleted) MaterialTheme.colorScheme.secondary else Color.White,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = episode.ordinal?.let { "Серия ${formatEpisodeNumber(it)}" } ?: "Серия",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val episodeTitle = tenraiMetadata?.title?.trim()?.takeIf(String::isNotBlank)
                    ?: episode.name?.trim()?.takeIf(String::isNotBlank)
                episodeTitle?.let { title ->
                    Text(
                        text = title,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                tenraiMetadata?.let { metadata ->
                    val details = buildList {
                        formatTenraiAirDate(metadata.airedAt)?.let(::add)

                    }
                    if (details.isNotEmpty()) {
                        Text(
                            text = details.joinToString(" · "),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (tenraiMetadata?.filler == true || tenraiMetadata?.recap == true) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (tenraiMetadata?.filler == true) VaultStatusPill("Филлер")
                        if (tenraiMetadata?.recap == true) VaultStatusPill("Рекап")
                    }
                }
                if (progress.isCompleted) Text("Просмотрено", style = MaterialTheme.typography.labelMedium,
                    color = LocalVaultColors.current.success)
                val bestQuality = episode.streams.mapNotNull { it.quality }.maxOrNull()
                val translations = episode.streams.mapNotNull { it.translation?.trim()?.takeIf(String::isNotBlank) }.distinct()
                val sourceNames = episode.streams.mapNotNull { it.sourceName?.trim()?.takeIf(String::isNotBlank) }.distinct()
                Text(
                    text = buildString {
                        bestQuality?.let { append("${it}p") }
                        if (translations.isNotEmpty()) {
                            if (isNotEmpty()) append(" · ")
                            append(if (translations.size == 1) translations.first() else "${translations.size} озвучки")
                        }
                        sourceNames.firstOrNull()?.let { source ->
                            if (isNotEmpty()) append(" · ")
                            append(source)
                        }
                        if (isEmpty() && episode.hasStream) append("Авто качество")
                    },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                    modifier = Modifier.padding(top = 3.dp),
                )
                Text(
                    text = when {
                        download?.status == DownloadStatus.COMPLETED -> "офлайн"
                        download != null && download.status in setOf(
                            DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.RESOLVING,
                            DownloadStatus.RETRY_WAIT, DownloadStatus.VERIFYING,
                        ) -> if (hasMeasuredDownloadProgress(download)) "${download.progressPercent.toInt()}%" else "Загрузка"
                        episode.streams.size > 1 -> "${episode.streams.size} вариантов"
                        else -> if (episode.hasStream) formatDuration(episode.durationMs) else "нет видео"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (download?.status == DownloadStatus.COMPLETED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                WatchProgressBar(
                    progress = progress.fraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box {
                    IconButton(onClick = { showMenu = true }) { Icon(Icons.Outlined.MoreVert, "Действия с серией") }
                    DropdownMenu(showMenu, { showMenu = false }) {
                        DropdownMenuItem(text = { Text("Смотреть") }, enabled = episode.hasStream, onClick = { showMenu = false; onClick() })
                        DropdownMenuItem(text = { Text("Скачать") }, enabled = episode.hasStream, onClick = { showMenu = false; onDownload() })
                        DropdownMenuItem(text = { Text(if (progress.isCompleted) "Отметить непросмотренной" else "Отметить просмотренной") },
                            onClick = { showMenu = false; onSetWatched(!progress.isCompleted) })
                    }
                }
                DownloadEpisodeAction(
                    download = download,
                    enabled = episode.hasStream,
                    onDownload = onDownload,
                    onPause = onPauseDownload,
                    onResume = onResumeDownload,
                    onRemove = onRemoveDownload,
                )

            }
        }
    }
}

@Composable
private fun DownloadEpisodeAction(
    download: DownloadEntry?,
    enabled: Boolean,
    onDownload: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRemove: () -> Unit,
) {
    val icon = when (download?.status) {
        DownloadStatus.COMPLETED -> Icons.Outlined.DownloadDone
        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.RESOLVING,
        DownloadStatus.RETRY_WAIT, DownloadStatus.VERIFYING -> Icons.Outlined.PauseCircleOutline
        DownloadStatus.PAUSED, DownloadStatus.FAILED, DownloadStatus.MISSING -> Icons.Outlined.Refresh
        DownloadStatus.REMOVING -> Icons.Outlined.DeleteOutline
        null -> Icons.Outlined.Download
    }
    val description = when (download?.status) {
        DownloadStatus.COMPLETED -> "Удалить офлайн-копию"
        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.RESOLVING,
        DownloadStatus.RETRY_WAIT, DownloadStatus.VERIFYING -> "Поставить загрузку на паузу"
        DownloadStatus.PAUSED, DownloadStatus.FAILED, DownloadStatus.MISSING -> "Скачать повторно"
        DownloadStatus.REMOVING -> "Удаление"
        null -> "Скачать серию"
    }
    IconButton(
        enabled = enabled && download?.status != DownloadStatus.REMOVING,
        onClick = {
            when (download?.status) {
                DownloadStatus.COMPLETED -> onRemove()
                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.RESOLVING,
                DownloadStatus.RETRY_WAIT, DownloadStatus.VERIFYING -> onPause()
                DownloadStatus.PAUSED, DownloadStatus.FAILED, DownloadStatus.MISSING -> onResume()
                DownloadStatus.REMOVING -> Unit
                null -> onDownload()
            }
        },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (download?.status == DownloadStatus.COMPLETED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnlineTitleLoading(
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.58f),
                ),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    VaultSkeletonBlock(
                        modifier = Modifier
                            .width(106.dp)
                            .height(154.dp),
                        shape = RoundedCornerShape(18.dp),
                    )
                    Spacer(Modifier.width(15.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        VaultSkeletonBlock(Modifier.fillMaxWidth().height(24.dp), RoundedCornerShape(8.dp))
                        VaultSkeletonBlock(Modifier.fillMaxWidth(0.72f).height(24.dp), RoundedCornerShape(8.dp))
                        VaultSkeletonBlock(Modifier.fillMaxWidth(0.56f).height(12.dp), RoundedCornerShape(50))
                        Spacer(Modifier.height(10.dp))
                        VaultSkeletonBlock(Modifier.fillMaxWidth().height(44.dp), RoundedCornerShape(16.dp))
                    }
                }
            }
        }
        items(4) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VaultSkeletonBlock(
                    modifier = Modifier
                        .width(112.dp)
                        .height(68.dp),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VaultSkeletonBlock(Modifier.fillMaxWidth(0.55f).height(14.dp), RoundedCornerShape(50))
                    VaultSkeletonBlock(Modifier.fillMaxWidth().height(10.dp), RoundedCornerShape(50))
                }
            }
        }
    }
}

@Composable
private fun OnlineTitleError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        VaultEmptyState(
            icon = Icons.Outlined.CloudOff,
            title = "Не удалось открыть релиз",
            body = message,
            actionLabel = "Повторить",
            onAction = onRetry,
        )
    }
}

private enum class TitleContentTab(val title: String) { EPISODES("Серии"), ABOUT("Описание"), EXTRAS("Дополнительно"), COMMUNITY("Обсуждение") }
