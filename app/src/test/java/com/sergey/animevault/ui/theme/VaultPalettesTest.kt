package com.sergey.animevault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.sergey.animevault.ui.preferences.VaultThemeMode
import org.junit.Assert.*
import org.junit.Test

class VaultPalettesTest {
    @Test fun editorialUsesOneActionAccentAndLegiblePressedState() {
        val scheme = vaultStaticColorScheme(VaultThemeMode.VAULT)
        assertEquals(EditorialBackground, scheme.background)
        assertEquals(EditorialGold, scheme.primary)
        assertEquals(scheme.primary, scheme.secondary)
        assertNotEquals(Color(0xFFD9FF4A), scheme.secondary)
        assertEquals(scheme.primary, VaultVioletBright)
        assertEquals(scheme.secondary, VaultLemon)
        fun contrast(a: Color, b: Color): Float {
            val x = a.luminance(); val y = b.luminance()
            return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
        }
        assertTrue(contrast(EditorialInk, EditorialGoldPressed) >= 4.5f)
        assertTrue(contrast(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5f)
        assertTrue(contrast(scheme.primary, scheme.background) >= 4.5f)
    }

    @Test fun everyLegacyPaletteResolvesToEditorial() {
        val vault = vaultStaticColorScheme(VaultThemeMode.VAULT)
        VaultThemeMode.entries.forEach { mode ->
            val restored = vaultStaticColorScheme(mode)
            assertEquals(vault.background, restored.background)
            assertEquals(vault.primary, restored.primary)
            assertEquals(vault.secondary, restored.secondary)
            assertEquals(vault.surfaceContainer, restored.surfaceContainer)
        }
    }

    @Test fun staticPaletteTextPairsMeetNormalTextContrast() {
        fun contrast(a: Color, b: Color): Float {
            val x = a.luminance(); val y = b.luminance()
            return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
        }
        VaultThemeMode.entries.forEach { mode ->
            val c = vaultStaticColorScheme(mode)
            listOf(c.onBackground to c.background, c.onSurface to c.surface,
                c.onSurfaceVariant to c.surfaceVariant, c.onPrimary to c.primary,
                c.onSecondary to c.secondary).forEach { (text, surface) ->
                assertTrue("$mode text contrast", contrast(text, surface) >= 4.5f)
            }
        }
    }
}
