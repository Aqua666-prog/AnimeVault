package com.sergey.animevault.ui.cinematic

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.sergey.animevault.data.download.DownloadStatus
import com.sergey.animevault.ui.downloads.DownloadCard
import com.sergey.animevault.ui.online.PersonalTitlePanel
import com.sergey.animevault.ui.player.PlayerTransportContent
import com.sergey.animevault.ui.player.PlayerUiSnapshot
import com.sergey.animevault.ui.preferences.AppearanceSettings
import com.sergey.animevault.ui.preferences.VaultMotionMode
import com.sergey.animevault.ui.preferences.VaultPersonalTitle
import com.sergey.animevault.ui.preview.DownloadPreviewCases
import com.sergey.animevault.ui.theme.AnimeVaultTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Synthetic UI callbacks only: no provider, real Media3 player or download repository. */
class CinematicInteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun personalPanelExpandsAndStillDispatchesRating() {
        var rating: Int? = null
        compose.setContent {
            AnimeVaultTheme(AppearanceSettings(motion = VaultMotionMode.OFF)) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PersonalTitlePanel(VaultPersonalTitle(), null, { rating = it }, {}, {})
                }
            }
        }
        compose.onNodeWithText("Моя оценка").assertDoesNotExist()
        compose.onNodeWithText("Личные настройки").performClick()
        compose.onNodeWithText("Моя оценка").assertIsDisplayed()
        compose.onNodeWithContentDescription("Оценка 3 из 5").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(3, rating) }
        compose.onNodeWithText("Скрыть личные настройки").performScrollTo().performClick()
        compose.onNodeWithText("Моя оценка").assertDoesNotExist()
    }

    @Test
    fun downloadCardDispatchesActionsForCurrentStatus() {
        val entry = DownloadPreviewCases().values.elementAt(1).first()
        var status by mutableStateOf(DownloadStatus.DOWNLOADING)
        var action = ""
        compose.setContent {
            AnimeVaultTheme(AppearanceSettings(motion = VaultMotionMode.OFF)) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    DownloadCard(entry.copy(status = status), null,
                        onPlay = { action = "play" }, onPause = { action = "pause" },
                        onResume = { action = "resume" }, onRemove = { action = "remove" })
                }
            }
        }
        compose.onNodeWithText("Пауза").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("pause", action); status = DownloadStatus.PAUSED }
        compose.onNodeWithText("Продолжить загрузку").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("resume", action); status = DownloadStatus.COMPLETED }
        compose.onNodeWithText("Смотреть офлайн").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("play", action); status = DownloadStatus.REMOVING }
        compose.onNodeWithContentDescription("Удалить офлайн-копию").assertIsNotEnabled()
        compose.onNodeWithText("Смотреть офлайн").assertDoesNotExist()
    }

    @Test
    fun transportPreservesSeekabilityAndPlaybackCallback() {
        var seekable by mutableStateOf(false)
        var action = ""
        compose.setContent {
            AnimeVaultTheme(AppearanceSettings(motion = VaultMotionMode.OFF)) {
                PlayerTransportContent(
                    PlayerUiSnapshot(isSeekable = seekable),
                    onPlayPause = { action = "play" },
                    onBack = { action = "back" },
                    onForward = { action = "forward" },
                )
            }
        }
        compose.onNodeWithContentDescription("Назад на 10 секунд").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Вперёд на 10 секунд").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Воспроизвести").performClick()
        compose.runOnIdle { assertEquals("play", action); seekable = true }
        compose.onNodeWithContentDescription("Назад на 10 секунд").performClick()
        compose.runOnIdle { assertEquals("back", action) }
        compose.onNodeWithContentDescription("Вперёд на 10 секунд").performClick()
        compose.runOnIdle { assertEquals("forward", action) }
    }
}
