package com.sergey.animevault.ui.preferences

enum class VaultThemeMode(val title: String, val description: String) {
    VAULT("Стандартная AnimeVault", "Тёмный фон, фиолетовая навигация и лимонные действия"),
    EUTHYMIA("Обитель Эвтюмии", "Аметистовое стекло, золотые детали и спокойное движение"),
    MUSOU("Мусо но Хитотати", "Электрический фиолетовый, мягкие импульсы и сакура"),
    MIDNIGHT("Midnight", "Более холодная синяя палитра и глубокие поверхности"),
    OLED("AMOLED Lemon Purple", "Чёрный фон и более тёмные карточки"),
    DYNAMIC("Dynamic", "Цвета Android из системной динамической палитры"),
}

val VaultThemeMode.isRaiden: Boolean get() = this == VaultThemeMode.EUTHYMIA || this == VaultThemeMode.MUSOU

/** All historical theme identifiers now resolve to the original Vault edition. */
@Suppress("UNUSED_PARAMETER")
fun storedVaultTheme(raw: String?): VaultThemeMode = VaultThemeMode.VAULT

fun AppearanceSettings.allowDecorativeMotion(systemEnabled: Boolean): Boolean =
    systemEnabled && decorativeAnimations && effectiveMotion == VaultMotionMode.FULL

enum class VaultAccentMode(val title: String) {
    VIOLET("Фиолетовый"),
    BLUE("Синий"),
    RED("Красный"),
    SYSTEM("Системный"),
}

enum class VaultMotionMode(val title: String, val durationScale: Float) {
    FULL("Полные", 1f),
    REDUCED("Уменьшенные", 0.45f),
    MINIMAL("Минимальные", 0.12f),
    OFF("Отключены", 0f),
}

data class AppearanceSettings(
    val theme: VaultThemeMode = VaultThemeMode.VAULT,
    val accent: VaultAccentMode = VaultAccentMode.VIOLET,
    val blurEnabled: Boolean = false,
    val motion: VaultMotionMode = VaultMotionMode.FULL,
    val dynamicArtwork: Boolean = false,
    val reducedMotion: Boolean = false,
    val decorativeAnimations: Boolean = true,
) {
    val effectiveMotion: VaultMotionMode
        get() = when {
            motion == VaultMotionMode.OFF -> VaultMotionMode.OFF
            motion == VaultMotionMode.MINIMAL -> VaultMotionMode.REDUCED
            reducedMotion -> VaultMotionMode.REDUCED
            else -> motion
        }
}

enum class DefaultVideoScale(val title: String) {
    FIT("Вписать"),
    FILL("Заполнить"),
    ZOOM("Увеличить"),
}

enum class DefaultNextEpisode(val title: String) {
    OFF("Не переходить"),
    COUNTDOWN("С отсчётом"),
    IMMEDIATE("Сразу"),
}

enum class DefaultEqualizer(val title: String) {
    OFF("Выкл."),
    FLAT("Ровный"),
    DIALOGUE("Речь"),
    BASS("Бас"),
    BRIGHT("Ясность"),
    NIGHT("Ночной"),
    CINEMA("Кино"),
    LOUD("LOUD"),
    MAX("MAX"),
}

data class PlaybackDefaults(
    val speed: Float = 1f,
    val videoScale: DefaultVideoScale = DefaultVideoScale.FIT,
    val nextEpisode: DefaultNextEpisode = DefaultNextEpisode.COUNTDOWN,
    val equalizer: DefaultEqualizer = DefaultEqualizer.OFF,
    val subtitlesEnabled: Boolean = true,
    /** Null means automatic, independent from download quality. */
    val onlineQuality: Int? = null,
    val downloadQuality: Int? = 1080,
    /** Cross-season autoplay works only for an unambiguous, ID-verified AniList SEQUEL. */
    val autoNextSeason: Boolean = true,
)
