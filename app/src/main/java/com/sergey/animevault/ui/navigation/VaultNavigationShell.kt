package com.sergey.animevault.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class VaultRootNavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun VaultBottomNavigation(items: List<VaultRootNavItem>, currentRoute: String?, onNavigate: (String) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                val showLabels = LocalDensity.current.fontScale <= 1.25f
                items.forEach { item ->
                    NavigationEntry(item, currentRoute == item.route, onNavigate, Modifier.weight(1f), showLabels)
                }
            }
        }
    }
}

@Composable
fun VaultNavigationRail(items: List<VaultRootNavItem>, currentRoute: String?, onNavigate: (String) -> Unit) {
    val width = 108.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.width(width).statusBarsPadding().navigationBarsPadding()
                .selectableGroup().verticalScroll(rememberScrollState()),
        ) {
            items.forEach { item ->
                NavigationEntry(item, currentRoute == item.route, onNavigate, Modifier.fillMaxWidth(), showLabel = true)
            }
        }
    }
}

@Composable
private fun NavigationEntry(
    item: VaultRootNavItem,
    selected: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier,
    showLabel: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val foreground = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
    Column(
        modifier.heightIn(min = 56.dp).testTag("vault-route-${item.route}")
            .background(if (selected) colors.primaryContainer else colors.surface)
            .selectable(selected, role = Role.Tab, onClick = { if (!selected) onNavigate(item.route) })
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(item.icon, if (showLabel) null else item.label, Modifier.size(20.dp), tint = foreground)
        if (showLabel) {
            Text(item.label, color = foreground, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}
