package com.sergey.animevault.ui.settings

import com.sergey.animevault.ui.notifications.rememberNotificationAccess
import com.sergey.animevault.ui.title.LocalAnimeTitles
import com.sergey.animevault.data.titles.AnimeTitleLanguage
import androidx.compose.ui.res.stringResource
import com.sergey.animevault.R
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergey.animevault.BuildConfig
import com.sergey.animevault.data.db.LibraryFolderEntity
import com.sergey.animevault.data.anilist.AniListAccountState
import com.sergey.animevault.data.anilist.AniListSyncRepository
import com.sergey.animevault.data.online.OnlineProviderDescriptor
import com.sergey.animevault.data.online.OnlineProviderIds
import com.sergey.animevault.data.online.ProviderHealthState
import com.sergey.animevault.data.online.ProviderHealthChannel
import com.sergey.animevault.data.online.healthScoreFor
import com.sergey.animevault.data.online.ProviderHealthStatus
import com.sergey.animevault.data.online.healthScore
import com.sergey.animevault.data.online.ProviderAccountState
import com.sergey.animevault.data.repository.StorageCleanupResult
import com.sergey.animevault.data.repository.StorageSummary
import com.sergey.animevault.ui.components.AnimeVaultBrandImage
import com.sergey.animevault.ui.components.AnimeBrandTitle
import com.sergey.animevault.ui.components.VaultTopBarAction
import com.sergey.animevault.ui.components.VaultStatusPill
import com.sergey.animevault.ui.design.VaultPanel
import com.sergey.animevault.ui.design.VaultSurfaceRole
import com.sergey.animevault.ui.preferences.AppearanceSettings
import com.sergey.animevault.ui.preferences.DefaultEqualizer
import com.sergey.animevault.ui.preferences.DefaultNextEpisode
import com.sergey.animevault.ui.preferences.DefaultVideoScale
import com.sergey.animevault.ui.preferences.PlaybackDefaults
import com.sergey.animevault.ui.preferences.VaultAccentMode
import com.sergey.animevault.ui.preferences.VaultMotionMode
import com.sergey.animevault.ui.preferences.GraphicsPreset
import com.sergey.animevault.ui.theme.LocalVaultVisualSettings
import com.sergey.animevault.ui.preferences.VaultThemeMode
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.util.Date
import com.sergey.animevault.ui.navigation.LocalVaultGlassBarPadding

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    accountViewModel: AccountViewModel,
    updaterContent: @Composable () -> Unit = {},
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit = {},
    onOpenShikimori: () -> Unit = {},
) {
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val periodicScanEnabled by viewModel.periodicScanEnabled.collectAsStateWithLifecycle()
    val sourceHealth by viewModel.sourceHealth.collectAsStateWithLifecycle()
    val aniListState by viewModel.aniListState.collectAsStateWithLifecycle()
    val storageSummary by viewModel.storageSummary.collectAsStateWithLifecycle()
    val storageCleanup by viewModel.storageCleanup.collectAsStateWithLifecycle()
    val backupMessage by viewModel.backupMessage.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val graphicsPreset by viewModel.graphicsPreset.collectAsStateWithLifecycle()
    val graphicsSaveError by viewModel.graphicsSaveError.collectAsStateWithLifecycle()
    val playbackDefaults by viewModel.playbackDefaults.collectAsStateWithLifecycle()
    val downloadQualityFallback by viewModel.downloadQualityFallback.collectAsStateWithLifecycle()
    val scanConfirmation by viewModel.scanConfirmation.collectAsStateWithLifecycle()
    val scanError by viewModel.scanError.collectAsStateWithLifecycle()
    scanConfirmation?.let { confirmation ->
        AlertDialog(
            onDismissRequest = viewModel::dismissScanOutcome,
            title = { Text("Подтвердите изменения в папке") },
            text = {
                Text("«${confirmation.folderName}»: не найдено видео — ${confirmation.missingCount}. " +
                    "Проверьте подключение хранилища. Подтверждение повторит сканирование и удалит " +
                    "записи и прогресс этих видео, если результат совпадёт.")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmScanRemoval(confirmation) }) {
                    Text("Повторить и обновить")
                }
            },
            dismissButton = { TextButton(onClick = viewModel::dismissScanOutcome) { Text("Сохранить записи") } },
        )
    }
    scanError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissScanOutcome,
            title = { Text("Сканирование папки") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = viewModel::dismissScanOutcome) { Text("Понятно") } },
        )
    }
    SettingsScreen(
        accountContent = { GoogleAccountRoute(accountViewModel) },
        updaterContent = updaterContent,
        folders = folders,
        onBack = onBack,
        onRescanFolder = viewModel::rescanFolder,
        onRemoveFolder = viewModel::removeFolder,
        onClearProgress = viewModel::clearProgress,
        storageSummary = storageSummary,
        storageCleanup = storageCleanup,
        onDeleteCompletedFiles = viewModel::deleteCompletedFiles,
        onConsumeStorageCleanup = viewModel::consumeStorageCleanupResult,
        backupMessage = backupMessage,
        onExportBackup = viewModel::exportBackup,
        onImportBackup = viewModel::importBackup,
        onConsumeBackupMessage = viewModel::consumeBackupMessage,
        periodicScanEnabled = periodicScanEnabled,
        onPeriodicScanChange = viewModel::setPeriodicScanEnabled,
        sourceProviders = viewModel.sourceProviders,
        sourceHealth = sourceHealth,
        onCheckOnlineSources = viewModel::checkOnlineSources,
        accounts = accounts.accounts,
        accountMessage = accounts.message,
        accountMessageIsError = accounts.isError,
        onSaveKodikToken = viewModel::saveKodikToken,
        onSaveAnimeLibToken = viewModel::saveAnimeLibToken,
        onSaveYummyToken = viewModel::saveYummyToken,
        onSignOut = viewModel::signOut,
        onConsumeAccountMessage = viewModel::consumeAccountMessage,
        aniListState = aniListState,
        aniListClientId = viewModel.aniListClientId,
        onSaveAniListClientId = viewModel::saveAniListClientId,
        onAniListLogin = viewModel::aniListAuthorizationUrl,
        onRefreshAniList = viewModel::refreshAniList,
        onSignOutAniList = viewModel::signOutAniList,
        appearance = appearance,
        graphicsPreset = graphicsPreset ?: GraphicsPreset.BALANCED,
        graphicsSaveError = graphicsSaveError,
        onGraphicsPresetChange = viewModel::setGraphicsPreset,
        playbackDefaults = playbackDefaults,
        downloadQualityFallback = downloadQualityFallback,
        onThemeModeChange = viewModel::setThemeMode,
        onAccentModeChange = viewModel::setAccentMode,
        onBlurEnabledChange = viewModel::setBlurEnabled,
        onMotionModeChange = viewModel::setMotionMode,
        onDynamicArtworkChange = viewModel::setDynamicArtwork,
        onReducedMotionChange = viewModel::setReducedMotion,
        onDecorativeAnimationsChange = viewModel::setDecorativeAnimations,
        onDefaultSpeedChange = viewModel::setDefaultSpeed,
        onDefaultVideoScaleChange = viewModel::setDefaultVideoScale,
        onDefaultNextEpisodeChange = viewModel::setDefaultNextEpisode,
        onDefaultEqualizerChange = viewModel::setDefaultEqualizer,
        onDefaultSubtitlesChange = viewModel::setDefaultSubtitlesEnabled,
        onDownloadQualityFallbackChange = viewModel::setDownloadQualityFallback,
        onOnlineQualityChange = viewModel::setOnlineQuality,
        onDownloadQualityChange = viewModel::setDownloadQuality,
        onOpenCalendar = onOpenCalendar,
        onOpenShikimori = onOpenShikimori,
        onAutoNextSeasonChange = viewModel::setAutoNextSeason,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    folders: List<LibraryFolderEntity>,
    onBack: () -> Unit,
    onRescanFolder: (String) -> Unit,
    onRemoveFolder: (String) -> Unit,
    onClearProgress: () -> Unit,
    storageSummary: StorageSummary,
    storageCleanup: StorageCleanupResult?,
    onDeleteCompletedFiles: () -> Unit,
    onConsumeStorageCleanup: () -> Unit,
    backupMessage: String?,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onConsumeBackupMessage: () -> Unit,
    periodicScanEnabled: Boolean,
    onPeriodicScanChange: (Boolean) -> Unit,
    sourceProviders: List<OnlineProviderDescriptor>,
    sourceHealth: Map<String, ProviderHealthState>,
    onCheckOnlineSources: () -> Unit,
    accounts: Map<String, ProviderAccountState>,
    accountMessage: String?,
    accountMessageIsError: Boolean,
    onSaveKodikToken: (String) -> Unit,
    onSaveAnimeLibToken: (String) -> Unit,
    onSaveYummyToken: (String) -> Unit,
    onSignOut: (String) -> Unit,
    onConsumeAccountMessage: () -> Unit,
    aniListState: AniListAccountState,
    aniListClientId: String?,
    onSaveAniListClientId: (String) -> Unit,
    onAniListLogin: () -> String?,
    onRefreshAniList: () -> Unit,
    onSignOutAniList: () -> Unit,
    appearance: AppearanceSettings,
    graphicsPreset: GraphicsPreset,
    graphicsSaveError: Boolean,
    onGraphicsPresetChange: (GraphicsPreset) -> Unit,
    playbackDefaults: PlaybackDefaults,
    downloadQualityFallback: Boolean,
    onThemeModeChange: (VaultThemeMode) -> Unit,
    onAccentModeChange: (VaultAccentMode) -> Unit,
    onBlurEnabledChange: (Boolean) -> Unit,
    onMotionModeChange: (VaultMotionMode) -> Unit,
    onDynamicArtworkChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onDefaultSpeedChange: (Float) -> Unit,
    onDefaultVideoScaleChange: (DefaultVideoScale) -> Unit,
    onDefaultNextEpisodeChange: (DefaultNextEpisode) -> Unit,
    onDefaultEqualizerChange: (DefaultEqualizer) -> Unit,
    onDefaultSubtitlesChange: (Boolean) -> Unit,
    onDownloadQualityFallbackChange: (Boolean) -> Unit,
    onOnlineQualityChange: (Int?) -> Unit = {},
    onDownloadQualityChange: (Int?) -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenShikimori: () -> Unit = {},
    onAutoNextSeasonChange: (Boolean) -> Unit = {},
    onDecorativeAnimationsChange: (Boolean) -> Unit = {},
    accountContent: @Composable () -> Unit = {},
    updaterContent: @Composable () -> Unit = {},
) {
    val notificationAccess = rememberNotificationAccess()
    var pendingRemoval by remember { mutableStateOf<LibraryFolderEntity?>(null) }
    var confirmClearProgress by remember { mutableStateOf(false) }
    var confirmDeleteCompleted by remember { mutableStateOf(false) }
    var showKodikToken by remember { mutableStateOf(false) }
    var showAnimeLibToken by remember { mutableStateOf(false) }
    var showYummyToken by remember { mutableStateOf(false) }
    var showAniListClientId by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    val context = LocalContext.current
    var mediaPermissionGranted by remember {
        mutableStateOf(context.hasGlobalVideoPermission())
    }
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        mediaPermissionGranted = granted || context.hasGlobalVideoPermission()
    }
    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(onExportBackup) }
    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(onImportBackup) }

    LaunchedEffect(accountMessage) {
        if (accountMessage != null) {
            delay(5_000)
            onConsumeAccountMessage()
        }
    }
    LaunchedEffect(backupMessage) {
        if (backupMessage != null) {
            delay(7_000)
            onConsumeBackupMessage()
        }
    }

    VaultSettingsFrame(
        subtitle = selectedCategory?.title ?: "Настройки",
        onBack = { if (selectedCategory == null) onBack() else selectedCategory = null },
        backDescription = if (selectedCategory == null) "Назад" else "К категориям",
    ) { innerPadding ->
        val barPadding = LocalVaultGlassBarPadding.current.calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding).consumeWindowInsets(innerPadding).clipToBounds(),
            contentPadding = PaddingValues(bottom = barPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (selectedCategory) {
                null -> {
                    item {
                        ListItem(
                            headlineContent = { Text("Уведомления") },
                            supportingContent = { Text(if (notificationAccess.enabled) "Разрешены: загрузки и новые серии" else "Отключены. Нажмите, чтобы разрешить") },
                            modifier = Modifier.clickable(onClick = notificationAccess.request),
                        )
                    }
                    item {
                        Text(
                            text = "Настройте AnimeVault как единое медиапространство: от поведения плеера до глубины интерфейса.",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(SettingsCategory.entries, key = SettingsCategory::name) { category ->
                        SettingsCategoryItem(
                            category = category,
                            onClick = { selectedCategory = category },
                        )
                    }
                }

                SettingsCategory.ACCOUNT -> {
                    item { SectionTitle("Аккаунт") }
                    item { accountContent() }
                    item { com.sergey.animevault.ui.community.CommunityAccountEntry() }
                }

                SettingsCategory.PLAYER -> {
                    item { SectionTitle("Видео · AnimeVault 3.0") }
                    item {
                        VaultQualitySettingsCard(
                            selected = playbackDefaults.onlineQuality,
                            title = "Онлайн-просмотр",
                            subtitle = "Авто, Full HD, 2K или 4K. Приоритет каждого тайтла сохраняется.",
                            onSelect = onOnlineQualityChange,
                        )
                    }
                    item { SectionTitle("Поведение воспроизведения") }
                    item {
                        ChoiceSettingsCard(
                            title = "Скорость по умолчанию",
                            subtitle = "Используется для тайтлов, где скорость ещё не менялась вручную.",
                            options = listOf(0.75f, 1f, 1.25f, 1.5f, 2f),
                            selected = playbackDefaults.speed,
                            label = { "${it}×" },
                            onSelect = onDefaultSpeedChange,
                        )
                    }
                    item {
                        ChoiceSettingsCard(
                            title = "Масштаб видео",
                            subtitle = "Начальный режим кадрирования для новых тайтлов.",
                            options = DefaultVideoScale.entries,
                            selected = playbackDefaults.videoScale,
                            label = { it.title },
                            onSelect = onDefaultVideoScaleChange,
                        )
                    }
                    item {
                        ChoiceSettingsCard(
                            title = "Следующая серия",
                            subtitle = "Что делать после полного завершения эпизода.",
                            options = DefaultNextEpisode.entries,
                            selected = playbackDefaults.nextEpisode,
                            label = { it.title },
                            onSelect = onDefaultNextEpisodeChange,
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Автоматически включать следующий сезон",
                            subtitle = "Только при точном совпадении AniList/MAL ID и однозначной связи SEQUEL. Если продолжение не найдено — остановиться.",
                            checked = playbackDefaults.autoNextSeason,
                            onCheckedChange = onAutoNextSeasonChange,
                            icon = Icons.Outlined.PlayCircleOutline,
                        )
                    }
                    item {
                        SettingsHintCard(
                            title = "Настройки тайтла имеют приоритет",
                            body = "Если вы изменили скорость, масштаб или переход к следующей серии внутри плеера, AnimeVault запомнит это отдельно для конкретного тайтла.",
                        )
                    }
                }

                SettingsCategory.DOWNLOADS -> {
                    item { SectionTitle("Офлайн-загрузки") }
                    item {
                        VaultQualitySettingsCard(
                            selected = playbackDefaults.downloadQuality,
                            title = "Качество скачивания",
                            subtitle = "Независимо от онлайн-просмотра. Выбор доступен и при скачивании сезона.",
                            onSelect = onDownloadQualityChange,
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Автоматически снижать качество",
                            subtitle = "Если выбранное качество или CDN недоступны, AnimeVault может перейти на ближайший доступный вариант. Более высокое качество не выбирается автоматически.",
                            checked = downloadQualityFallback,
                            onCheckedChange = onDownloadQualityFallbackChange,
                            icon = Icons.Outlined.Download,
                        )
                    }
                    item {
                        SettingsHintCard(
                            title = "Multi-source fallback",
                            body = "Перед загрузкой поток проверяется. При временном отказе CDN AnimeVault пробует зеркало, обновляет устаревшую ссылку и затем ищет ту же серию у других подключённых источников.",
                        )
                    }
                }

                SettingsCategory.AUDIO -> {
                    item { SectionTitle("Аудио") }
                    item {
                        ChoiceSettingsCard(
                            title = "Эквалайзер по умолчанию",
                            subtitle = "Пресет применяется к тайтлам, где собственный EQ ещё не выбран.",
                            options = DefaultEqualizer.entries,
                            selected = playbackDefaults.equalizer,
                            label = { it.title },
                            onSelect = onDefaultEqualizerChange,
                        )
                    }
                    item {
                        SettingsHintCard(
                            title = "Точная настройка остаётся в плеере",
                            body = "Полосы эквалайзера, усиление громкости и бас сохраняются отдельно для конкретного тайтла, чтобы разные релизы не звучали одинаково искусственно.",
                        )
                    }
                }

                SettingsCategory.SUBTITLES -> {
                    item { SectionTitle("Субтитры") }
                    item {
                        SettingsToggleCard(
                            title = "Включать субтитры по умолчанию",
                            subtitle = "Если файл или HLS-поток содержит текстовую дорожку, плеер не будет глобально отключать её при старте.",
                            checked = playbackDefaults.subtitlesEnabled,
                            onCheckedChange = onDefaultSubtitlesChange,
                            icon = Icons.Outlined.Subtitles,
                        )
                    }
                    item {
                        SettingsHintCard(
                            title = "Выбор дорожки",
                            body = "Конкретную дорожку и язык по-прежнему можно менять в bottom sheet «Аудио и субтитры» во время просмотра.",
                        )
                    }
                }

                SettingsCategory.LIBRARY -> {
                    item { SectionTitle("Папки видеотеки") }
                    if (folders.isEmpty()) {
                        item {
                            Text(
                                text = "Папки ещё не добавлены.",
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        items(folders, key = LibraryFolderEntity::treeUri) { folder ->
                            FolderItem(
                                folder = folder,
                                onRescan = { onRescanFolder(folder.treeUri) },
                                onRemove = { pendingRemoval = folder },
                            )
                        }
                    }
                    item {
                        SettingsToggleCard(
                            title = "Фоновое пересканирование",
                            subtitle = "Раз в сутки, когда заряд и свободное место не на исходе.",
                            checked = periodicScanEnabled,
                            onCheckedChange = onPeriodicScanChange,
                            icon = Icons.Outlined.Sync,
                        )
                    }
                    item {
                        SettingsCard {
                            ListItem(
                                headlineContent = { Text("Метаданные MediaStore") },
                                supportingContent = {
                                    Text(
                                        if (mediaPermissionGranted) {
                                            "Системный индекс может дополнять SAF длительностью и MIME."
                                        } else {
                                            "Необязательно: SAF работает без глобального доступа к медиатеке."
                                        },
                                    )
                                },
                                leadingContent = { Icon(Icons.Outlined.VideoLibrary, contentDescription = null) },
                                trailingContent = if (mediaPermissionGranted) {
                                    { Text("Включено", color = MaterialTheme.colorScheme.secondary) }
                                } else {
                                    {
                                        OutlinedButton(onClick = { mediaPermissionLauncher.launch(requiredMediaPermission()) }) {
                                            Text("Разрешить")
                                        }
                                    }
                                },
                                colors = transparentListItemColors(),
                            )
                        }
                    }
                    item { SectionTitle("Хранилище") }
                    item {
                        SettingsCard {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                Text("Локальная медиатека", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.size(8.dp))
                                Text("Занято: ${formatStorageSize(storageSummary.totalBytes)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Можно освободить: ${formatStorageSize(storageSummary.reclaimableBytes)} · ${storageSummary.completedFiles} файлов",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.size(12.dp))
                                OutlinedButton(
                                    onClick = { confirmDeleteCompleted = true },
                                    enabled = storageSummary.completedFiles > 0L,
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                                    Spacer(Modifier.size(8.dp))
                                    Text("Удалить просмотренные")
                                }
                            }
                        }
                    }
                }

                SettingsCategory.ONLINE -> {
                    item { SectionTitle("Коллекции · Shikimori") }
                    item {
                        SettingsCard {
                            ListItem(
                                headlineContent = { Text("Подборки Shikimori") },
                                supportingContent = { Text("Автоматический каталог, постеры, избранные подборки и импорт по ссылке") },
                                trailingContent = {
                                    OutlinedButton(onClick = onOpenShikimori) { Text("Открыть") }
                                },
                                colors = transparentListItemColors(),
                            )
                        }
                    }
                    item { SectionTitle("Календарь · AniList") }
                    item {
                        SettingsCard {
                            ListItem(
                                headlineContent = { Text("Календарь серий и премьер") },
                                supportingContent = { Text("Эфиры на 7 дней, местное время") },
                                trailingContent = {
                                    OutlinedButton(onClick = onOpenCalendar) { Text("Открыть") }
                                },
                                colors = transparentListItemColors(),
                            )
                        }
                    }
                    item { SectionTitle("AniList") }
                    item {
                        AniListAccountCard(
                            state = aniListState,
                            clientId = aniListClientId,
                            onConfigure = { showAniListClientId = true },
                            onLogin = {
                                onAniListLogin()?.let { url ->
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                }
                            },
                            onRefresh = onRefreshAniList,
                            onSignOut = onSignOutAniList,
                        )
                    }
                    item {
                        Text(
                            text = "Redirect URI: ${AniListSyncRepository.REDIRECT_URI}",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    item {
                        SettingsHintCard(
                            title = "Поиск и каталог",
                            body = "История успешных поисков и выбранный режим каталога сохраняются локально на устройстве.",
                        )
                    }
                }

                SettingsCategory.SOURCES -> {
                    item { SectionTitle("Состояние источников") }
                    item {
                        SourceHealthCard(
                            providers = sourceProviders,
                            health = sourceHealth,
                            onCheck = onCheckOnlineSources,
                        )
                    }
                    accountMessage?.let { message ->
                        item {
                            Text(
                                text = message,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                color = if (accountMessageIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                    item {
                        AccountItem(
                            title = "Kodik",
                            description = "Автоматический доступ: вводить ключ не нужно. При необходимости можно сохранить собственный.",
                            icon = { Icon(Icons.Outlined.Key, contentDescription = null) },
                            automaticAccess = true,
                            account = accounts[OnlineProviderIds.KODIK],
                            onConnect = { showKodikToken = true },
                            onSignOut = { onSignOut(OnlineProviderIds.KODIK) },
                        )
                    }
                    item {
                        AccountItem(
                            title = "AnimeLib",
                            description = "Bearer-токен необязателен для доступных внешних плееров.",
                            icon = { Icon(Icons.Outlined.Key, contentDescription = null) },
                            account = accounts[OnlineProviderIds.ANIME_LIB],
                            onConnect = { showAnimeLibToken = true },
                            onSignOut = { onSignOut(OnlineProviderIds.ANIME_LIB) },
                        )
                    }
                    item {
                        AccountItem(
                            title = "YummyAnime",
                            description = "Нужен публичный X-Application ключ AnimeVault/пользователя; Bearer авторизации хранится отдельно.",
                            icon = { Icon(Icons.Outlined.Key, contentDescription = null) },
                            account = accounts[OnlineProviderIds.YUMMY],
                            onConnect = { showYummyToken = true },
                            onSignOut = { onSignOut(OnlineProviderIds.YUMMY) },
                        )
                    }
                }

                SettingsCategory.APPEARANCE -> {
                    item { SectionTitle("Интерфейс") }
                    item {
                        val titles = LocalAnimeTitles.current
                        val labels = mapOf(
                            AnimeTitleLanguage.RUSSIAN to stringResource(R.string.title_language_russian),
                            AnimeTitleLanguage.INTERNATIONAL to stringResource(R.string.title_language_international),
                            AnimeTitleLanguage.JAPANESE to stringResource(R.string.title_language_japanese),
                        )
                        ChoiceSettingsCard(
                            title = stringResource(R.string.title_language_preference),
                            subtitle = stringResource(R.string.title_language_fallback),
                            options = AnimeTitleLanguage.entries.toList(), selected = titles.language,
                            label = { labels.getValue(it) }, description = { "" }, onSelect = titles.setLanguage,
                        )
                    }
                    item { GraphicsPresetSettingsCard(graphicsPreset, graphicsSaveError, onGraphicsPresetChange) }
                    item {
                        VaultThemePicker(appearance.theme, onThemeModeChange)
                    }
                    item {
                        SettingsToggleCard("Декоративные анимации", "Заставка приложения. Учитывается системное отключение движения.",
                            appearance.decorativeAnimations, onDecorativeAnimationsChange, Icons.Outlined.Palette)
                    }
                    item {
                        SettingsToggleCard(
                            title = "Динамический цвет из постера",
                            subtitle = stringResource(R.string.graphics_dynamic_artwork_description),
                            checked = appearance.dynamicArtwork,
                            onCheckedChange = onDynamicArtworkChange,
                            icon = Icons.Outlined.Palette,
                        )
                    }
                    item {
                        ChoiceSettingsCard(
                            title = "Анимации",
                            subtitle = "Системное отключение анимаций учитывается автоматически.",
                            options = listOf(VaultMotionMode.FULL, VaultMotionMode.REDUCED, VaultMotionMode.OFF),
                            selected = if (appearance.motion == VaultMotionMode.MINIMAL) VaultMotionMode.REDUCED else appearance.motion,
                            label = { it.title },
                            onSelect = onMotionModeChange,
                        )
                    }
                    item {
                        SettingsToggleCard(
                            title = "Уменьшенное движение",
                            subtitle = "Убирает декоративные движения, переходы постеров и полную заставку.",
                            checked = appearance.reducedMotion,
                            onCheckedChange = onReducedMotionChange,
                            icon = Icons.Outlined.Palette,
                        )
                    }
                }

                SettingsCategory.DATA -> {
                    item { SectionTitle("Резервная копия") }
                    item {
                        SettingsCard {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                Text("Резервная копия AnimeVault", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Сохраняет прогресс, историю, метаданные, онлайн-связи и ручную группировку. Видео и секретные API-токены не экспортируются.",
                                    modifier = Modifier.padding(top = 5.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { backupExportLauncher.launch("AnimeVault-backup.avb") }) { Text("Экспорт") }
                                    OutlinedButton(onClick = { backupImportLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }) {
                                        Text("Восстановить")
                                    }
                                }
                                backupMessage?.let { message ->
                                    Text(message, modifier = Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                    item {
                        SettingsCard {
                            ListItem(
                                headlineContent = { Text("Сбросить прогресс просмотра") },
                                supportingContent = { Text("Файлы и каталог останутся без изменений") },
                                leadingContent = { Icon(Icons.Outlined.History, contentDescription = null) },
                                trailingContent = { OutlinedButton(onClick = { confirmClearProgress = true }) { Text("Сбросить") } },
                                colors = transparentListItemColors(),
                            )
                        }
                    }
                }

                SettingsCategory.EXPERIMENTAL -> {
                    item { SectionTitle("Экспериментальные") }
                    item {
                        SettingsHintCard(
                            title = "Лаборатория пока спокойна",
                            body = "В 1.4.5 здесь нет скрытых флагов, влияющих на данные или источники. Экспериментальные функции будут появляться здесь только когда их можно безопасно выключить без миграций.",
                        )
                    }
                }

                SettingsCategory.ABOUT -> {
                    item { SectionTitle("О приложении") }
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            AnimeVaultBrandImage(modifier = Modifier.size(200.dp))
                        }
                    }
                    item { updaterContent() }
                    item {
                        SettingsCard {
                            ListItem(
                                headlineContent = { Text("AnimeVault ${BuildConfig.VERSION_NAME}") },
                                supportingContent = {
                                    Text("Личная офлайн/онлайн-медиатека, Unified Title, собственный Media3-плеер, история, резервные копии и диагностика источников.")
                                },
                                colors = transparentListItemColors(),
                            )
                        }
                    }
                    item {
                        SettingsHintCard(
                            title = "Vault Nocturne",
                            body = "Визуальная система AnimeVault строится вокруг тёмного медиатеатра, архивной структуры и мягкой глубины вместо стандартного набора Android-карточек.",
                        )
                    }
                }
            }
            item { Spacer(Modifier.size(24.dp)) }
        }
    }

    pendingRemoval?.let { folder ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("Убрать папку?") },
            text = { Text("${folder.displayName} исчезнет из каталога. Сами видеофайлы не удаляются.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveFolder(folder.treeUri)
                        pendingRemoval = null
                    },
                ) { Text("Убрать") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) { Text("Отмена") }
            },
        )
    }

    if (confirmDeleteCompleted) {
        AlertDialog(
            onDismissRequest = { confirmDeleteCompleted = false },
            title = { Text("Удалить просмотренные видео?") },
            text = {
                Text(
                    "Будет удалено до ${storageSummary.completedFiles} файлов (${formatStorageSize(storageSummary.reclaimableBytes)}). " +
                        "Это действие нельзя отменить. Непросмотренные серии останутся на месте.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCompletedFiles()
                        confirmDeleteCompleted = false
                    },
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteCompleted = false }) { Text("Отмена") }
            },
        )
    }

    storageCleanup?.let { result ->
        AlertDialog(
            onDismissRequest = onConsumeStorageCleanup,
            title = { Text("Очистка завершена") },
            text = {
                Text(
                    buildString {
                        append("Удалено: ${result.deletedFiles} файлов, ${formatStorageSize(result.deletedBytes)}.")
                        if (result.failedFiles > 0) append(" Не удалось удалить: ${result.failedFiles}.")
                        if (result.foldersNeedingWriteAccess.isNotEmpty()) {
                            append(" Для ${result.foldersNeedingWriteAccess.size} папок нужно заново выдать доступ на запись.")
                        }
                    },
                )
            },
            confirmButton = { TextButton(onClick = onConsumeStorageCleanup) { Text("Готово") } },
        )
    }

    if (confirmClearProgress) {
        AlertDialog(
            onDismissRequest = { confirmClearProgress = false },
            title = { Text("Сбросить весь прогресс?") },
            text = { Text("Статусы и позиции воспроизведения будут удалены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearProgress()
                        confirmClearProgress = false
                    },
                ) { Text("Сбросить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearProgress = false }) { Text("Отмена") }
            },
        )
    }

    if (showAniListClientId) {
        AniListClientIdDialog(
            initialValue = aniListClientId.orEmpty(),
            onDismiss = { showAniListClientId = false },
            onSave = { value ->
                onSaveAniListClientId(value)
                showAniListClientId = false
            },
        )
    }

    if (showKodikToken) {
        ApiTokenDialog(
            title = "API-токен Kodik",
            explanation = "Kodik работает автоматически без ввода ключа. Необязательно: здесь можно добавить собственный токен с приоритетом над встроенным. Он сохранится в Android Keystore.",
            fieldLabel = "Kodik API-токен",
            onDismiss = { showKodikToken = false },
            onSave = { token ->
                onSaveKodikToken(token)
                showKodikToken = false
            },
        )
    }

    if (showAnimeLibToken) {
        ApiTokenDialog(
            title = "Токен AnimeLib",
            explanation = "Вставьте Bearer-токен из своего отдельного аккаунта AnimeLib. Он будет зашифрован Android Keystore.",
            fieldLabel = "Bearer-токен",
            onDismiss = { showAnimeLibToken = false },
            onSave = { token ->
                onSaveAnimeLibToken(token)
                showAnimeLibToken = false
            },
        )
    }

    if (showYummyToken) {
        ApiTokenDialog(
            title = "Application token YummyAnime",
            explanation = "Обязательно для API YummyAnime: укажите публичный X-Application ключ вашего приложения. Ключ хранится через Android Keystore и не вшивается в сборку.",
            fieldLabel = "X-Application token",
            onDismiss = { showYummyToken = false },
            onSave = { token ->
                onSaveYummyToken(token)
                showYummyToken = false
            },
        )
    }
}


private enum class SettingsCategory(
    val title: String,
    val description: String,
) {
    ACCOUNT("Аккаунт", "Вход через Google и профиль"),
    PLAYER("Плеер", "Качество до 4K, скорость, автопереходы"),
    DOWNLOADS("Загрузки", "Независимое качество, fallback и устойчивость очереди"),
    AUDIO("Аудио", "Глобальный стартовый пресет эквалайзера"),
    SUBTITLES("Субтитры", "Поведение текстовых дорожек при запуске"),
    LIBRARY("Библиотека", "Папки, сканирование и локальное хранилище"),
    ONLINE("Онлайн", "Коллекции Shikimori, AniList и календарь"),
    SOURCES("Источники", "Диагностика, токены и состояние адаптеров"),
    APPEARANCE("Интерфейс", "Lemon Purple и анимации"),
    DATA("Данные", "Резервные копии и сброс прогресса"),
    EXPERIMENTAL("Экспериментальные", "Безопасные тестовые возможности"),
    ABOUT("О приложении", "Версия и сведения об AnimeVault"),
}

private fun SettingsCategory.icon(): ImageVector = when (this) {
    SettingsCategory.ACCOUNT -> Icons.Outlined.AccountCircle
    SettingsCategory.PLAYER -> Icons.Outlined.PlayCircleOutline
    SettingsCategory.DOWNLOADS -> Icons.Outlined.Download
    SettingsCategory.AUDIO -> Icons.Outlined.GraphicEq
    SettingsCategory.SUBTITLES -> Icons.Outlined.Subtitles
    SettingsCategory.LIBRARY -> Icons.Outlined.Folder
    SettingsCategory.ONLINE -> Icons.Outlined.CloudQueue
    SettingsCategory.SOURCES -> Icons.Outlined.Tune
    SettingsCategory.APPEARANCE -> Icons.Outlined.Palette
    SettingsCategory.DATA -> Icons.Outlined.Storage
    SettingsCategory.EXPERIMENTAL -> Icons.Outlined.Science
    SettingsCategory.ABOUT -> Icons.Outlined.Info
}

@Composable
private fun SettingsCategoryItem(
    category: SettingsCategory,
    onClick: () -> Unit,
) {
    SettingsCard {
        ListItem(
            modifier = Modifier.clickable(onClick = onClick),
            headlineContent = {
                Text(category.title, fontWeight = FontWeight.SemiBold)
            },
            supportingContent = { Text(category.description) },
            leadingContent = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f),
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(category.icon(), contentDescription = null)
                    }
                }
            },
            trailingContent = {
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            colors = transparentListItemColors(),
        )
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
) {
    SettingsCard {
        ListItem(
            headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text(subtitle) },
            leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
            colors = transparentListItemColors(),
        )
    }
}

@Composable
private fun SettingsHintCard(
    title: String,
    body: String,
) {
    SettingsCard {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                body,
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun GraphicsPresetSettingsCard(preset: GraphicsPreset, saveError: Boolean, onChange: (GraphicsPreset) -> Unit) {
    val powerSaveMode = LocalVaultVisualSettings.current.powerSaveMode
    ChoiceSettingsCard(
        title = stringResource(R.string.graphics_preset_title),
        subtitle = when {
            saveError -> stringResource(R.string.graphics_preset_save_error)
            powerSaveMode -> stringResource(R.string.graphics_preset_power_save)
            else -> stringResource(R.string.graphics_preset_subtitle)
        },
        options = listOf(GraphicsPreset.PERFORMANCE, GraphicsPreset.BALANCED),
        selected = GraphicsPreset.fromStorage(preset.storageId),
        label = { preset ->
            stringResource(when (preset) {
                GraphicsPreset.PERFORMANCE -> R.string.graphics_performance
                GraphicsPreset.BALANCED -> R.string.graphics_balanced
                GraphicsPreset.CINEMATIC_ULTRA -> R.string.graphics_cinematic_ultra
            })
        },
        description = { preset ->
            stringResource(when (preset) {
                GraphicsPreset.PERFORMANCE -> R.string.graphics_performance_description
                GraphicsPreset.BALANCED -> R.string.graphics_balanced_description
                GraphicsPreset.CINEMATIC_ULTRA -> R.string.graphics_cinematic_ultra_description
            })
        },
        onSelect = onChange,
    )
}

@Composable
private fun <T> ChoiceSettingsCard(
    title: String,
    subtitle: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    description: (@Composable (T) -> String)? = null,
    onSelect: (T) -> Unit,
) {
    SettingsCard {
        Column(modifier = Modifier.selectableGroup().padding(vertical = 7.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            options.forEach { option ->
                val isSelected = option == selected
                ListItem(
                    modifier = Modifier.selectable(selected = isSelected, role = Role.RadioButton) { onSelect(option) },
                    headlineContent = {
                        Text(
                            label(option),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    supportingContent = description?.let { describe ->
                        { Text(describe(option)) }
                    },
                    trailingContent = if (isSelected) {
                        { Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    } else null,
                    colors = transparentListItemColors(),
                )
            }
        }
    }
}

@Composable
private fun SourceHealthCard(
    providers: List<OnlineProviderDescriptor>,
    health: Map<String, ProviderHealthState>,
    onCheck: () -> Unit,
) {
    val isChecking = health.values.any { it.status == ProviderHealthStatus.CHECKING }
    val availableCount = providers.count { health[it.id]?.status == ProviderHealthStatus.AVAILABLE }
    val degradedCount = providers.count { health[it.id]?.status == ProviderHealthStatus.DEGRADED }
    val unavailableCount = providers.count { health[it.id]?.status == ProviderHealthStatus.UNAVAILABLE }
    val needsConfigCount = providers.count { health[it.id]?.status == ProviderHealthStatus.NEEDS_CONFIGURATION }
    SettingsCard {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            ListItem(
                headlineContent = { Text("Диагностика источников") },
                supportingContent = {
                    Text("Живое состояние по реальным запросам; ниже показано, что умеет каждый адаптер")
                },
                leadingContent = { Icon(Icons.Outlined.Tune, contentDescription = null) },
                trailingContent = {
                    OutlinedButton(onClick = onCheck, enabled = !isChecking) {
                        Text(if (isChecking) "Проверяем…" else "Проверить")
                    }
                },
                colors = transparentListItemColors(),
            )
            if (isChecking) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 3.dp),
                )
            } else if (health.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    VaultStatusPill("Доступно $availableCount", accent = MaterialTheme.colorScheme.secondary)
                    if (degradedCount > 0) {
                        VaultStatusPill("Нестабильно $degradedCount", accent = MaterialTheme.colorScheme.tertiary)
                    }
                    if (unavailableCount > 0) {
                        VaultStatusPill("Ошибки $unavailableCount", accent = MaterialTheme.colorScheme.error)
                    }
                    if (needsConfigCount > 0) {
                        VaultStatusPill("Настройка $needsConfigCount", accent = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
            providers.forEach { provider ->
                val state = health[provider.id] ?: ProviderHealthState(providerId = provider.id)
                val statusColor = when (state.status) {
                    ProviderHealthStatus.AVAILABLE -> MaterialTheme.colorScheme.secondary
                    ProviderHealthStatus.DEGRADED -> MaterialTheme.colorScheme.tertiary
                    ProviderHealthStatus.UNAVAILABLE -> MaterialTheme.colorScheme.error
                    ProviderHealthStatus.NEEDS_CONFIGURATION -> MaterialTheme.colorScheme.tertiary
                    ProviderHealthStatus.CHECKING -> MaterialTheme.colorScheme.primary
                    ProviderHealthStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = when (state.status) {
                            ProviderHealthStatus.AVAILABLE -> Icons.Outlined.CheckCircle
                            ProviderHealthStatus.DEGRADED -> Icons.Outlined.ErrorOutline
                            ProviderHealthStatus.UNAVAILABLE -> Icons.Outlined.ErrorOutline
                            ProviderHealthStatus.CHECKING -> Icons.Outlined.HourglassTop
                            ProviderHealthStatus.NEEDS_CONFIGURATION -> Icons.Outlined.Key
                            ProviderHealthStatus.UNKNOWN -> Icons.Outlined.Tune
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(provider.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = sourceHealthLabel(state),
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = sourceChannelSummary(state),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val checkedAt = (listOfNotNull(state.checkedAt) + state.channels.values.mapNotNull { it.checkedAt }).maxOrNull()
                        checkedAt?.let { timestamp ->
                            Text("Проверено: " + java.text.DateFormat.getDateTimeInstance(
                                java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = provider.capabilities.compactLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun sourceChannelSummary(state: ProviderHealthState): String = listOf(
    "каталог" to ProviderHealthChannel.CATALOG,
    "плеер" to ProviderHealthChannel.PLAYBACK,
    "скачивание" to ProviderHealthChannel.DOWNLOAD,
).joinToString(" · ") { (label, channel) ->
    val channelState = state.channel(channel)
    val marker = when (channelState.status) {
        ProviderHealthStatus.AVAILABLE -> "✓"
        ProviderHealthStatus.DEGRADED -> "~"
        ProviderHealthStatus.UNAVAILABLE -> "✕"
        ProviderHealthStatus.NEEDS_CONFIGURATION -> "ключ"
        ProviderHealthStatus.CHECKING -> "…"
        ProviderHealthStatus.UNKNOWN -> "?"
    }
    val score = if (channelState.status == ProviderHealthStatus.UNKNOWN) "" else " ${state.healthScoreFor(channel)}"
    "$label $marker$score"
}

private fun sourceHealthLabel(state: ProviderHealthState): String = when (state.status) {
    ProviderHealthStatus.UNKNOWN -> "Не проверен"
    ProviderHealthStatus.CHECKING -> "Проверка соединения"
    ProviderHealthStatus.AVAILABLE -> buildString {
        append("Работает · ${state.healthScore}/100")
        state.latencyMs?.let { append(" · ${it} мс") }
    }
    ProviderHealthStatus.DEGRADED -> buildString {
        append("Нестабильно · ${state.healthScore}/100 · ")
        append(state.message?.take(65) ?: "часть запросов завершается ошибкой")
        appendCooldown(state)
    }
    ProviderHealthStatus.NEEDS_CONFIGURATION -> state.message ?: "Нужна настройка"
    ProviderHealthStatus.UNAVAILABLE -> buildString {
        append("${state.healthScore}/100 · ")
        append(state.message?.take(75) ?: "Источник не ответил")
        appendCooldown(state)
    }
}

private fun StringBuilder.appendCooldown(state: ProviderHealthState) {
    val remaining = ((state.cooldownUntilMs ?: return) - System.currentTimeMillis()).coerceAtLeast(0L)
    if (remaining > 0L) append(" · пауза ${((remaining + 999L) / 1_000L)}с")
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    VaultPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp),
        role = VaultSurfaceRole.Card,
        shape = RoundedCornerShape(22.dp),
    ) {
        content()
    }
}

@Composable
private fun transparentListItemColors() = androidx.compose.material3.ListItemDefaults.colors(
    containerColor = Color.Transparent,
)

@Composable
private fun AniListAccountCard(
    state: AniListAccountState,
    clientId: String?,
    onConfigure: () -> Unit,
    onLogin: () -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
) {
    val connected = state as? AniListAccountState.Connected
    SettingsCard {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            ListItem(
                headlineContent = { Text("AniList Sync") },
                supportingContent = {
                    Text(
                        when (state) {
                            AniListAccountState.NotConfigured -> "Укажите client ID своего AniList API-приложения"
                            AniListAccountState.SignedOut -> "Готово к авторизации через браузер"
                            is AniListAccountState.Connected -> state.viewer?.name?.let { "Подключено: $it" }
                                ?: if (state.syncing) "Проверяем аккаунт…" else "Токен сохранён; обновите профиль"
                            is AniListAccountState.Error -> state.message
                        },
                    )
                },
                leadingContent = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
                trailingContent = {
                    when {
                        connected != null -> TextButton(onClick = onSignOut) { Text("Выйти") }
                        clientId.isNullOrBlank() -> OutlinedButton(onClick = onConfigure) { Text("Настроить") }
                        else -> OutlinedButton(onClick = onLogin) {
                            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Войти")
                        }
                    }
                },
                colors = transparentListItemColors(),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = onConfigure) { Text(if (clientId.isNullOrBlank()) "Client ID" else "Изменить client ID") }
                if (connected != null) TextButton(onClick = onRefresh, enabled = !connected.syncing) { Text("Обновить профиль") }
            }
        }
    }
}

@Composable
private fun AniListClientIdDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("AniList client ID") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Создайте приложение в AniList Developer Settings и укажите redirect URI ${AniListSyncRepository.REDIRECT_URI}. Client secret в AnimeVault не нужен.")
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter(Char::isDigit) },
                    label = { Text("Client ID") },
                    singleLine = true,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(value) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun AccountItem(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    account: ProviderAccountState?,
    automaticAccess: Boolean = false,
    onConnect: () -> Unit,
    onSignOut: () -> Unit,
) {
    VaultPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp),
        role = VaultSurfaceRole.Card,
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.64f),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) { icon() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        automaticAccess && account?.isSignedIn == true ->
                            "Автоматический доступ · собственный ключ сохранён"
                        automaticAccess -> description
                        account?.isSignedIn == true ->
                            "Подключено${account.displayName?.let { ": $it" }.orEmpty()}"
                        else -> description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (automaticAccess) {
                if (account?.isSignedIn == true) {
                    TextButton(onClick = onSignOut) { Text("Сбросить") }
                }
                OutlinedButton(onClick = onConnect) { Text("Свой ключ") }
            } else if (account?.isSignedIn == true) {
                TextButton(onClick = onSignOut) { Text("Отключить") }
            } else {
                OutlinedButton(onClick = onConnect) { Text("Ключ") }
            }
        }
    }
}

@Composable
private fun ApiTokenDialog(
    title: String,
    explanation: String,
    fieldLabel: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var token by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(explanation)
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text(fieldLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    minLines = 2,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(token) }, enabled = token.isNotBlank()) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun FolderItem(
    folder: LibraryFolderEntity,
    onRescan: () -> Unit,
    onRemove: () -> Unit,
) {
    VaultPanel(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp),
        role = VaultSurfaceRole.Card,
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(folder.displayName, fontWeight = FontWeight.SemiBold)
                Text(
                    text = folder.lastScannedAt?.let {
                        "Сканирование: ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(it))}"
                    } ?: "Ещё не просканирована",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = folder.treeUri,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRescan) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Пересканировать")
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Убрать папку")
            }
        }
    }
}

internal fun formatStorageSize(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L).toDouble()
    val units = arrayOf("Б", "КБ", "МБ", "ГБ", "ТБ")
    var value = safe
    var unit = 0
    while (value >= 1024.0 && unit < units.lastIndex) {
        value /= 1024.0
        unit++
    }
    return if (unit == 0) {
        "${value.toLong()} ${units[unit]}"
    } else {
        String.format(java.util.Locale.getDefault(), "%.1f %s", value, units[unit])
    }
}

private fun requiredMediaPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

private fun android.content.Context.hasGlobalVideoPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, requiredMediaPermission()) == PackageManager.PERMISSION_GRANTED

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 5.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
    )
}
