package com.sergey.animevault.ui.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.preferences.VaultMotionMode
import com.sergey.animevault.ui.preferences.GraphicsPreset
import com.sergey.animevault.ui.theme.LocalVaultVisualSettings
import com.sergey.animevault.ui.theme.LocalVaultColors
import com.sergey.animevault.ui.theme.vaultMotionDuration

/** Semantic surface roles used across AnimeVault instead of arbitrary card colours. */
enum class VaultSurfaceRole {
    Ruled,
    Quiet,
    Card,
    Glass,
    Elevated,
    Accent,
}

@Composable
private fun vaultContainerColor(
    role: VaultSurfaceRole,
    accent: Color,
): Color {
    val colors = MaterialTheme.colorScheme
    return when (role) {
        VaultSurfaceRole.Ruled -> colors.background
        VaultSurfaceRole.Quiet -> colors.surface.copy(alpha = 0.42f)
        VaultSurfaceRole.Card -> LocalVaultColors.current.card
        VaultSurfaceRole.Glass -> colors.surface.copy(alpha = VaultAlpha.glass)
        VaultSurfaceRole.Elevated -> LocalVaultColors.current.elevated
        VaultSurfaceRole.Accent -> accent.copy(alpha = 0.105f)
    }
}

@Composable
private fun vaultBorder(
    role: VaultSurfaceRole,
    accent: Color,
): BorderStroke? {
    val colors = MaterialTheme.colorScheme
    if (role == VaultSurfaceRole.Ruled) return null
    if (com.sergey.animevault.ui.theme.LocalRaiden.current.enabled && role != VaultSurfaceRole.Quiet)
        return BorderStroke(VaultSize.hairline, androidx.compose.ui.graphics.Brush.linearGradient(listOf(
            com.sergey.animevault.ui.theme.LocalRaiden.current.gold.copy(alpha = .32f),
            colors.outlineVariant.copy(alpha = .15f), accent.copy(alpha = .30f))))
    return when (role) {
        // Quiet/Card/Elevated surfaces are separated by tone and depth, not boxes around boxes.
        VaultSurfaceRole.Ruled,
        VaultSurfaceRole.Quiet,
        VaultSurfaceRole.Card,
        VaultSurfaceRole.Elevated -> null

        // Glass keeps a restrained edge so overlays remain legible over artwork.
        VaultSurfaceRole.Glass -> BorderStroke(
            VaultSize.hairline,
            colors.outlineVariant.copy(alpha = 0.30f),
        )

        // Accent is intentionally outlined because the border carries state/selection meaning.
        VaultSurfaceRole.Accent -> BorderStroke(
            VaultSize.hairline,
            accent.copy(alpha = 0.28f),
        )
    }
}

@Composable
private fun vaultShadow(role: VaultSurfaceRole): Dp {
    val visuals = LocalVaultVisualSettings.current
    if (visuals.effectivePreset == GraphicsPreset.PERFORMANCE) return 0.dp
    return when (role) {
        VaultSurfaceRole.Ruled, VaultSurfaceRole.Quiet -> 0.dp
        VaultSurfaceRole.Card -> 1.dp
        VaultSurfaceRole.Glass -> if (visuals.cinematicEffects) 5.dp else 2.dp
        VaultSurfaceRole.Elevated -> if (visuals.cinematicEffects) 8.dp else 4.dp
        VaultSurfaceRole.Accent -> 1.dp
    }
}

@Composable
fun VaultPanel(
    modifier: Modifier = Modifier,
    role: VaultSurfaceRole = VaultSurfaceRole.Card,
    shape: Shape = MaterialTheme.shapes.large,
    accent: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = if (role == VaultSurfaceRole.Ruled) RectangleShape else shape,
        color = vaultContainerColor(role, accent),
        border = vaultBorder(role, accent),
        tonalElevation = 0.dp,
        shadowElevation = vaultShadow(role),
    ) {
        Box(if (role == VaultSurfaceRole.Ruled) Modifier.vaultTopRule() else Modifier.raidenEdge(), content = content)
    }
}

/**
 * Clickable counterpart to [VaultPanel]. Keeping interaction and surface roles in one place
 * prevents every screen from inventing its own border, elevation and pressed silhouette.
 */
@Composable
fun VaultInteractivePanel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: VaultSurfaceRole = VaultSurfaceRole.Card,
    shape: Shape = MaterialTheme.shapes.large,
    accent: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = LocalVaultVisualSettings.current.motion
    val pressDuration = vaultMotionDuration(if (pressed) VaultMotion.pressIn else VaultMotion.pressOut)
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && role != VaultSurfaceRole.Ruled && motion == VaultMotionMode.FULL) 0.985f else 1f,
        animationSpec = tween(durationMillis = pressDuration),
        label = "vault-panel-press",
    )
    Surface(
        modifier = modifier.scale(scale),
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = if (role == VaultSurfaceRole.Ruled) RectangleShape else shape,
        color = vaultContainerColor(role, accent),
        border = vaultBorder(role, accent),
        tonalElevation = 0.dp,
        shadowElevation = vaultShadow(role),
    ) {
        Box(if (role == VaultSurfaceRole.Ruled) Modifier.vaultTopRule() else Modifier.raidenEdge(), content = content)
    }
}

@Composable
fun Modifier.vaultTopRule(): Modifier {
    val rule = MaterialTheme.colorScheme.outlineVariant
    return drawBehind {
        val y = VaultSize.hairline.toPx() / 2
        drawLine(rule, Offset(0f, y), Offset(size.width, y), strokeWidth = y * 2)
    }
}
