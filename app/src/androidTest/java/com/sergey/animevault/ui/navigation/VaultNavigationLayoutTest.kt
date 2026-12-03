package com.sergey.animevault.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import com.sergey.animevault.ui.theme.LocalVaultVisualSettings
import com.sergey.animevault.ui.theme.VaultVisualSettings
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VaultNavigationLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun wrappedLabelsKeepSameBoundsAndRoutesRemainClickable() = assertTabLayout(useGlass = false)

    @Test
    @SdkSuppress(minSdkVersion = 31)
    fun glassBarKeepsSameBoundsAndClickableRoutesWithLargeText() = assertTabLayout(useGlass = true)

    @Test
    @SdkSuppress(minSdkVersion = 31)
    fun glassLeavesLastItemVisibleAndTappable() = assertLastItemReachable(blur = true)

    @Test
    fun opaqueFallbackLeavesLastItemVisibleAndTappable() = assertLastItemReachable(blur = false)

    private fun assertLastItemReachable(blur: Boolean) {
        var tapped = false
        compose.setContent {
            CompositionLocalProvider(LocalVaultVisualSettings provides VaultVisualSettings(blurEnabled = blur)) {
                VaultRootNavigationScaffold(
                    items = listOf(VaultRootNavItem("home", "Главная", Icons.Outlined.Home)),
                    currentRoute = "home", showRootNavigation = true, useRail = false, onNavigate = {},
                ) { destinationModifier ->
                    val reserve = LocalVaultGlassBarPadding.current.calculateBottomPadding()
                    LazyColumn(
                        modifier = destinationModifier.fillMaxSize().testTag("vault-test-list"),
                        contentPadding = PaddingValues(bottom = reserve),
                    ) {
                        items(30) { index ->
                            TextButton(
                                onClick = { if (index == 29) tapped = true },
                                modifier = Modifier.fillMaxWidth().height(64.dp).testTag("vault-test-item-$index"),
                            ) { Text("Элемент $index") }
                        }
                    }
                }
            }
        }

        val bar = compose.onNodeWithTag(if (blur) "vault-bottom-glass" else "vault-bottom-opaque")
            .assertIsDisplayed()
        compose.onNodeWithTag("vault-test-list").performScrollToIndex(29)
        val last = compose.onNodeWithTag("vault-test-item-29").assertIsDisplayed()
        assertTrue(last.fetchSemanticsNode().boundsInRoot.bottom <= bar.fetchSemanticsNode().boundsInRoot.top + 1f)
        last.performTouchInput { click() }
        compose.runOnIdle { assertTrue(tapped) }
    }

    @OptIn(ExperimentalHazeApi::class)
    private fun assertTabLayout(useGlass: Boolean) {
        val items = listOf("Дом", "Каталог", "Моя библиотека", "Загрузки", "Настройки")
            .mapIndexed { index, label -> VaultRootNavItem("tab$index", label, Icons.Outlined.Home) }
        var opened: String? = null
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 1.8f)) {
                val haze = if (useGlass) rememberHazeState() else null
                Box(Modifier.width(320.dp), contentAlignment = Alignment.BottomCenter) {
                    if (haze != null) {
                        Box(Modifier.matchParentSize().hazeSource(haze).background(Color.DarkGray))
                    }
                    VaultBottomNavigation(items, currentRoute = "tab0", haze = haze, onNavigate = { opened = it })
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
