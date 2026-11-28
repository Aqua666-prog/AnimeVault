package com.sergey.animevault.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.sergey.animevault.ui.preferences.VaultThemeMode

/** Every historical theme key resolves to the only supported design. */
@Suppress("UNUSED_PARAMETER")
internal fun vaultStaticColorScheme(mode: VaultThemeMode): ColorScheme = editorialColorScheme()

// Keep the persisted VAULT key so existing standard-theme users receive the new design.
private fun editorialColorScheme() = darkColorScheme(
    primary = EditorialGold, onPrimary = EditorialInk,
    primaryContainer = Color(0xFF49351F), onPrimaryContainer = EditorialText,
    secondary = EditorialGold, onSecondary = EditorialInk,
    secondaryContainer = Color(0xFF49351F), onSecondaryContainer = EditorialText,
    tertiary = Color(0xFF9CC7DE), onTertiary = Color(0xFF10232D),
    tertiaryContainer = Color(0xFF284453), onTertiaryContainer = EditorialText,
    background = EditorialBackground, onBackground = EditorialText,
    surface = EditorialSurface, onSurface = EditorialText,
    surfaceVariant = EditorialCard, onSurfaceVariant = EditorialMuted,
    surfaceContainerLowest = EditorialBackground,
    surfaceContainerLow = EditorialSurface, surfaceContainer = EditorialCard,
    surfaceContainerHigh = EditorialElevated, surfaceContainerHighest = Color(0xFF353B45),
    surfaceBright = EditorialElevated, surfaceDim = EditorialBackground,
    outline = EditorialOutline, outlineVariant = EditorialEdge, surfaceTint = Color.Transparent,
    scrim = Color.Black, error = VaultError, onError = EditorialInk,
    errorContainer = Color(0xFF48232B), onErrorContainer = EditorialText,
    inverseSurface = EditorialText, inverseOnSurface = EditorialBackground,
    inversePrimary = Color(0xFF785324),
)
