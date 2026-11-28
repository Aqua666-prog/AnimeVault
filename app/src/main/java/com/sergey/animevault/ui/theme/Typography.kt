package com.sergey.animevault.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import com.sergey.animevault.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * AnimeVault UI 2.0 typography.
 *
 * No bundled font assets are required. Hierarchy comes from restrained weight,
 * tight display tracking and generous reading line-height.
 */
val AnimeVaultFontFamily = FontFamily.SansSerif

private fun vaultText(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: Float = 0f,
) = TextStyle(
    fontFamily = AnimeVaultFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

val AnimeVaultTypography = Typography(
    displayLarge = vaultText(46, 52, FontWeight.SemiBold, -0.96f),
    displayMedium = vaultText(38, 44, FontWeight.SemiBold, -0.72f),
    displaySmall = vaultText(31, 37, FontWeight.SemiBold, -0.48f),
    headlineLarge = vaultText(28, 34, FontWeight.SemiBold, -0.34f),
    headlineMedium = vaultText(24, 30, FontWeight.SemiBold, -0.22f),
    headlineSmall = vaultText(21, 27, FontWeight.SemiBold, -0.12f),
    titleLarge = vaultText(20, 26, FontWeight.SemiBold, -0.14f),
    titleMedium = vaultText(16, 22, FontWeight.SemiBold, -0.04f),
    titleSmall = vaultText(14, 19, FontWeight.SemiBold, 0f),
    bodyLarge = vaultText(16, 25, FontWeight.Normal, -0.02f),
    bodyMedium = vaultText(14, 21, FontWeight.Normal, 0f),
    bodySmall = vaultText(12, 18, FontWeight.Normal, 0.04f),
    labelLarge = vaultText(14, 18, FontWeight.Medium, 0.04f),
    labelMedium = vaultText(12, 16, FontWeight.Medium, 0.08f),
    labelSmall = vaultText(11, 15, FontWeight.Medium, 0.12f),
)

// Unmodified OFL-licensed Manrope resources are bundled offline (regular, semibold, bold).
private val EditorialFontFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
)
private fun editorialText(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal,
    letterSpacing: Float = 0f) = vaultText(size, lineHeight, weight, letterSpacing)
        .copy(fontFamily = EditorialFontFamily)

val EditorialTypography = AnimeVaultTypography.copy(
    displayLarge = editorialText(44, 49, FontWeight.Bold, -1.1f),
    displayMedium = editorialText(36, 40, FontWeight.Bold, -.8f),
    displaySmall = editorialText(30, 34, FontWeight.Bold, -.6f),
    headlineLarge = editorialText(28, 32, FontWeight.Bold, -.5f),
    headlineMedium = editorialText(24, 28, FontWeight.Bold, -.4f),
    headlineSmall = editorialText(21, 25, FontWeight.Bold, -.25f),
    titleLarge = editorialText(18, 23, FontWeight.SemiBold, -.2f),
    titleMedium = editorialText(16, 21, FontWeight.SemiBold, -.1f),
    titleSmall = editorialText(14, 19, FontWeight.SemiBold),
    bodyLarge = editorialText(16, 23),
    bodyMedium = editorialText(14, 20),
    bodySmall = editorialText(12, 17),
    labelLarge = editorialText(14, 19, FontWeight.SemiBold),
    labelMedium = editorialText(12, 16, FontWeight.Medium),
    labelSmall = editorialText(11, 14, FontWeight.Medium),
)
