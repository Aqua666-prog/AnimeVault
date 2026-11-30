package com.sergey.animevault.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.preferences.VaultThemeMode

/** The original edition is the only user-facing theme. Legacy arguments remain source-compatible. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun VaultThemePicker(selected: VaultThemeMode, onSelect: (VaultThemeMode) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("AnimeVault · Lemon Purple", style = MaterialTheme.typography.titleMedium)
            Text("Фиолетово-лимонная тема", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
