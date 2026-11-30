package com.sergey.animevault.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.sergey.animevault.ui.preferences.VaultThemeMode

/** Historical identifiers resolve to the original Lemon Purple color scheme. */
@Suppress("UNUSED_PARAMETER")
internal fun vaultStaticColorScheme(mode: VaultThemeMode): ColorScheme {
    val background = VaultNight
    val card = VaultSurfaceHigh
    return darkColorScheme(
            primary = VaultVioletBright,
            onPrimary = VaultInk,
            primaryContainer = VaultVioletContainer,
            onPrimaryContainer = VaultWhite,
            secondary = VaultLemon,
            onSecondary = VaultInk,
            secondaryContainer = VaultAquaContainer,
            onSecondaryContainer = VaultLemonHighlight,
            tertiary = VaultViolet,
            onTertiary = VaultWhite,
            tertiaryContainer = VaultVioletContainer,
            onTertiaryContainer = VaultWhite,
            background = background,
            onBackground = VaultWhite,
            surface = VaultSurface,
            onSurface = VaultWhite,
            surfaceVariant = card,
            onSurfaceVariant = VaultMuted,
            surfaceContainerLowest = background,
            surfaceContainerLow = VaultSurface,
            surfaceContainer = card,
            surfaceContainerHigh = VaultSurfaceHighest,
            surfaceContainerHighest = VaultSurfaceHighest,
            surfaceTint = Color.Transparent,
            outline = VaultOutline,
            outlineVariant = VaultOutlineSoft,
            scrim = Color.Black,
            error = VaultError,
            onError = VaultInk,
            errorContainer = Color(0xFF44202A),
            onErrorContainer = VaultWhite,
            inverseSurface = VaultWhite,
            inverseOnSurface = VaultNight,
        )

}
