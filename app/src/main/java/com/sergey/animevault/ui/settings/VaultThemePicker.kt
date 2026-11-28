package com.sergey.animevault.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.preferences.VaultThemeMode

/** Single design; no obsolete theme selection or nested theme providers. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun VaultThemePicker(selected: VaultThemeMode, onSelect: (VaultThemeMode) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Оформление", style = MaterialTheme.typography.headlineSmall)
        Surface(color = c.surfaceContainer, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AnimeVault Editorial", style = MaterialTheme.typography.titleLarge)
                Text("Графит · янтарь · Manrope", style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(c.background, c.surfaceContainerHigh, c.primary, c.onSurface).forEach { color ->
                        Box(Modifier.size(32.dp, 8.dp).background(color, MaterialTheme.shapes.small))
                    }
                }
                Text("Единый стиль приложения", style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceVariant)
            }
        }
    }
}
