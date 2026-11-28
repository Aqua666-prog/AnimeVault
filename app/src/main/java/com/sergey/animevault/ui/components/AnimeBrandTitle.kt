package com.sergey.animevault.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.design.VaultSize
import com.sergey.animevault.ui.design.VaultSpacing

/** The supplied portrait stays legible at app-bar sizes; never redraw the brand mark. */
@Composable
fun VaultLogoMark(modifier: Modifier = Modifier) {
    if (com.sergey.animevault.ui.theme.LocalRaiden.current.enabled) {
        com.sergey.animevault.ui.design.RaidenEmblem(modifier.size(VaultSize.logo))
        return
    }
    AnimeVaultBrandImage(
        portrait = true,
        modifier = modifier.size(VaultSize.logo),
        decodeSize = 128,
    )
}

@Composable
fun AnimeBrandTitle(subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        VaultLogoMark(Modifier.size(32.dp))
        Spacer(Modifier.width(VaultSpacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = "AnimeVault",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleLarge,
            )
            if (subtitle.isNotBlank()) Text(
                text = subtitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
