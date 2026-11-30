package com.sergey.animevault.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.design.VaultSpacing
import com.sergey.animevault.ui.theme.LocalVaultVisualSettings

@Composable
fun VaultAdaptiveHero(
    title: String,
    posterSources: List<VaultArtworkSource>,
    modifier: Modifier = Modifier,
    posterModifier: Modifier = Modifier,
    bannerSources: List<VaultArtworkSource> = emptyList(),
    details: @Composable () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val visuals = LocalVaultVisualSettings.current
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = VaultSpacing.xl)) {
        val expanded = maxWidth >= 560.dp
        val stacked = maxWidth < 300.dp || LocalDensity.current.fontScale > 1.4f
        val posterWidth = if (expanded) 160.dp else 96.dp
        Column(verticalArrangement = Arrangement.spacedBy(VaultSpacing.lg)) {
            val banner = bannerSources.filter(VaultArtworkSource::isBanner)
            if (banner.isNotEmpty() && (visuals.cinematicEffects || visuals.dynamicArtwork)) {
                VaultArtwork(banner, Modifier.fillMaxWidth().heightIn(max = 228.dp).aspectRatio(3f),
                    backdrop = visuals.dynamicArtwork)
            }
            HorizontalDivider(color = colors.outlineVariant)
            val reading: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(VaultSpacing.sm)) {
                    Text(
                        title,
                        modifier = Modifier.semantics { heading() },
                        style = (if (expanded) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge)
                            .copy(lineBreak = LineBreak.Heading),
                        color = colors.onBackground,
                    )
                    details()
                }
            }
            if (stacked || posterSources.isEmpty()) {
                if (posterSources.isNotEmpty()) {
                    VaultArtwork(posterSources, posterModifier.width(posterWidth).aspectRatio(2f / 3f))
                }
                reading()
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(VaultSpacing.lg)) {
                    VaultArtwork(posterSources, posterModifier.width(posterWidth).aspectRatio(2f / 3f))
                    Column(Modifier.weight(1f)) { reading() }
                }
            }
            actions()
        }
    }
}
