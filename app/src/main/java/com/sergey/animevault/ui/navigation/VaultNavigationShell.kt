package com.sergey.animevault.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sergey.animevault.ui.design.VaultRadius
import com.sergey.animevault.ui.design.VaultSize
import com.sergey.animevault.ui.design.VaultSpacing
import com.sergey.animevault.ui.theme.LocalVaultColors
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

data class VaultRootNavItem(val route: String, val label: String, val icon: ImageVector)

// The bar's measured height becomes trailing scroll padding, not a clipped viewport.
internal val LocalVaultGlassBarPadding = staticCompositionLocalOf<PaddingValues> { PaddingValues(0.dp) }

@OptIn(ExperimentalHazeApi::class)
@Composable
fun VaultBottomNavigation(
    items: List<VaultRootNavItem>,
    currentRoute: String?,
    haze: HazeState? = null,
    onNavigate: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val brand = LocalVaultColors.current
    val shape = RoundedCornerShape(VaultRadius.large)
    val lens = if (haze == null) Modifier else {
        val rim = Brush.verticalGradient(
            listOf(colors.onSurface.copy(alpha = .24f), brand.navigation.copy(alpha = .18f)),
        )
        Modifier
            .padding(horizontal = VaultSpacing.sm, vertical = VaultSpacing.xs)
            .clip(shape)
            .border(VaultSize.hairline, rim, shape)
            .hazeEffect(haze) {
                backgroundColor = colors.surface
                tints = listOf(
                    HazeTint(colors.surface.copy(alpha = .86f)),
                    HazeTint(brand.navigation.copy(alpha = .09f)),
                )
                fallbackTint = HazeTint(colors.surface)
                blurRadius = 16.dp
                inputScale = HazeInputScale.Fixed(.5f)
                noiseFactor = 0f
            }
            .background(Brush.verticalGradient(listOf(
                colors.onSurface.copy(alpha = .07f), Color.Transparent,
            )))
    }
    Surface(color = if (haze == null) colors.surface else Color.Transparent, tonalElevation = 0.dp) {
        Box(Modifier.fillMaxWidth().navigationBarsPadding().then(lens)) {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup()
                    .height(IntrinsicSize.Min).padding(horizontal = 4.dp),
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val tint = if (selected) brand.action else colors.onSurfaceVariant
                    Column(
                        modifier = Modifier.weight(1f).heightIn(min = 68.dp).fillMaxHeight()
                            .testTag("vault-route-${item.route}")
                            .selectable(selected, role = Role.Tab, onClick = { if (!selected) onNavigate(item.route) })
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(item.icon, contentDescription = null, tint = tint,
                            modifier = Modifier.size(24.dp).background(
                                if (selected) brand.navigation.copy(alpha = 0.12f) else Color.Transparent,
                                RoundedCornerShape(8.dp),
                            ))
                        Text(item.label, color = tint, fontSize = 10.sp, lineHeight = 14.sp,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun VaultNavigationRail(items: List<VaultRootNavItem>, currentRoute: String?, onNavigate: (String) -> Unit) {
    val brand = LocalVaultColors.current
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label) },
                modifier = Modifier.padding(vertical = 4.dp).testTag("vault-route-${item.route}"),
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = brand.action,
                    selectedTextColor = brand.action,
                    indicatorColor = brand.navigation.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
