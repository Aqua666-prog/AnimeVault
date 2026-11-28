package com.sergey.animevault.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Editorial standard: neutral graphite and one warm action accent.
val EditorialBackground = Color(0xFF101216)
val EditorialSurface = Color(0xFF181B21)
val EditorialCard = Color(0xFF20242B)
val EditorialElevated = Color(0xFF2B3039)
val EditorialInk = Color(0xFF241A0D)
val EditorialGold = Color(0xFFF3CB91)
val EditorialGoldPressed = Color(0xFFE2B67B)
val EditorialText = Color(0xFFF7F4EE)
val EditorialMuted = Color(0xFFB9BEC8)
val EditorialOutline = Color(0xFF737A86)
val EditorialEdge = Color(0xFF353B45)

// Legacy symbol names remain source-compatible, but never restore the retired palette.
val VaultViolet = EditorialGold
val VaultVioletBright = EditorialGold
val VaultVioletDark = Color(0xFF916935)
val VaultVioletContainer = Color(0xFF49351F)
val VaultLemon = EditorialGold
val VaultLemonPressed = EditorialGoldPressed
val VaultLemonHighlight = EditorialText
val VaultNight = EditorialBackground
val VaultNightDeep = Color.Black
val VaultNightMiddle = EditorialSurface
val VaultSurface = EditorialSurface
val VaultSurfaceLow = EditorialSurface
val VaultSurfaceHigh = EditorialCard
val VaultSurfaceHighest = EditorialElevated
val VaultSurfaceGlass = EditorialElevated.copy(alpha = .95f)
val VaultWhite = EditorialText
val VaultInk = EditorialInk
val VaultMuted = EditorialMuted
val VaultMutedDim = EditorialOutline
val VaultOutline = EditorialOutline
val VaultOutlineSoft = EditorialEdge
val VaultHairline = EditorialEdge
val VaultSuccess = Color(0xFF4FD1A1)
val VaultWarning = Color(0xFFF3B74A)
val VaultError = Color(0xFFFF647C)
val VaultInfo = Color(0xFF9CC7DE)
val VaultAqua = VaultInfo
val VaultAquaContainer = Color(0xFF284453)
val VaultRose = EditorialGold
val VaultRoseContainer = VaultVioletContainer
val VaultGold = EditorialGold
val VaultLavender = EditorialGold
val VaultLavenderContainer = VaultVioletContainer

@Immutable
data class VaultColors(
    val action: Color = VaultLemon,
    val actionPressed: Color = VaultLemonPressed,
    val onAction: Color = VaultInk,
    val navigation: Color = EditorialGold,
    val highlight: Color = VaultLemonHighlight,
    val card: Color = VaultSurfaceHigh,
    val elevated: Color = VaultSurfaceHighest,
    val inactive: Color = VaultMutedDim,
    val success: Color = VaultSuccess,
    val warning: Color = VaultWarning,
)

val LocalVaultColors = staticCompositionLocalOf { VaultColors() }
