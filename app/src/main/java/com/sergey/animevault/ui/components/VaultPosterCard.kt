package com.sergey.animevault.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import com.sergey.animevault.ui.design.VaultSpacing
import com.sergey.animevault.ui.design.VaultRadius
import com.sergey.animevault.ui.navigation.VaultSharedPosterKey
import com.sergey.animevault.ui.navigation.vaultSharedPoster

/** Poster-led media card used by Home, discovery and the library. */
@Composable
fun VaultPosterCard(
    title: String,
    poster: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    metadata: String? = null,
    badge: String? = null,
    sharedKey: VaultSharedPosterKey? = null,
    imageFirst: Boolean = false,
) {
    val artwork = remember(poster) { vaultTitleArtwork(providerPoster = poster) }
    val cardShape = MaterialTheme.shapes.large
    val styled = modifier.clip(if (imageFirst) MaterialTheme.shapes.small else cardShape)
        .then(if (imageFirst) Modifier else Modifier.background(MaterialTheme.colorScheme.surfaceContainer))
        .semantics(mergeDescendants = true) { }
        .vaultClickable(onClick = onClick)
        .then(if (imageFirst) Modifier else Modifier.padding(VaultSpacing.sm))
    Column(styled, verticalArrangement = Arrangement.spacedBy(VaultSpacing.xs)) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f)) {
            VaultArtwork(
                sources = artwork,
                modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                    .vaultSharedPoster(sharedKey).clip(MaterialTheme.shapes.small),
                contentDescription = null,
            )
            badge?.let {
                androidx.compose.material3.Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(VaultSpacing.xs),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Text(it, Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
        val largeText = LocalDensity.current.fontScale > 1.3f
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
            modifier = if (imageFirst && !largeText) Modifier.heightIn(min = 38.dp) else Modifier,
            maxLines = if (largeText) 3 else 2, overflow = TextOverflow.Ellipsis)
        metadata?.takeIf(String::isNotBlank)?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
