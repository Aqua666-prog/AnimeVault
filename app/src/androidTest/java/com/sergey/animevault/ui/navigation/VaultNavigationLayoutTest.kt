package com.sergey.animevault.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class VaultNavigationLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun wrappedLabelsKeepSameBoundsAndRoutesRemainClickable() {
        val items = listOf("Дом", "Каталог", "Моя библиотека", "Загрузки", "Настройки")
            .mapIndexed { index, label -> VaultRootNavItem("tab$index", label, Icons.Outlined.Home) }
        var opened: String? = null
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 1.8f)) {
                Box(Modifier.width(320.dp)) {
                    VaultBottomNavigation(items, currentRoute = "tab0", onNavigate = { opened = it })
                }
            }
        }

        val home = compose.onNodeWithTag("vault-route-tab0").assertIsSelected()
        val library = compose.onNodeWithTag("vault-route-tab2")
        val homeBounds = home.fetchSemanticsNode().boundsInRoot
        val libraryBounds = library.fetchSemanticsNode().boundsInRoot
        assertEquals(homeBounds.top, libraryBounds.top, 0.5f)
        assertEquals(homeBounds.bottom, libraryBounds.bottom, 0.5f)
        library.performClick()
        compose.runOnIdle { assertEquals("tab2", opened) }
    }
}
