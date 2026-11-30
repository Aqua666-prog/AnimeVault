package com.sergey.animevault

import com.sergey.animevault.ui.title.LocalAnimeTitles
import com.sergey.animevault.ui.title.AnimeTitlePresentation
import android.content.Intent
import android.graphics.Color
import androidx.activity.SystemBarStyle
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.ReportDrawnWhen
import com.sergey.animevault.ui.preferences.GraphicsPreset
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergey.animevault.ui.onboarding.LaunchGate
import com.sergey.animevault.ui.onboarding.OnboardingRoute
import com.sergey.animevault.ui.onboarding.OnboardingViewModel
import com.sergey.animevault.ui.settings.AccountViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergey.animevault.ui.notifications.LocalNotificationAccess
import com.sergey.animevault.ui.notifications.rememberNotificationAccess
import com.sergey.animevault.ui.navigation.AnimeVaultApp
import com.sergey.animevault.ui.player.enterPlayerPictureInPicture
import com.sergey.animevault.ui.startup.AnimeVaultLaunchIntro
import com.sergey.animevault.ui.startup.claimVaultReveal
import com.sergey.animevault.ui.startup.shouldShowVaultIntro
import com.sergey.animevault.ui.preferences.VaultMotionMode
import com.sergey.animevault.ui.theme.LocalVaultVisualSettings
import com.sergey.animevault.ui.theme.AnimeVaultTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var isPlayerInPictureInPicture by mutableStateOf(false)
    private var showLaunchIntro by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Starting-window artwork comes from the manifest theme; the real window uses Nocturne.
        setTheme(R.style.Theme_AnimeVault)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 31) {
            splashScreen.setOnExitAnimationListener { it.remove() }
        }
        showLaunchIntro = claimVaultReveal(
            launcherLaunch = intent?.action == Intent.ACTION_MAIN,
            restoredState = savedInstanceState != null,
        )
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        handleAniListIntent(intent)
        handleCommunityIntent(intent)
        setContent {
            val container = (application as AnimeVaultApplication).container
            val titleLanguage by container.uiPreferences.titleLanguage.collectAsStateWithLifecycle()
            val titleIndex by container.animeTitles.index.collectAsStateWithLifecycle()
            val graphicsPreset by container.graphicsPresetStore.preset.collectAsStateWithLifecycle()
            val appearance by container.uiPreferences.appearance.collectAsStateWithLifecycle()
            val onboardingFactory = remember(container) { OnboardingViewModel.Factory(container.onboardingStore) }
            val onboarding: OnboardingViewModel = viewModel(factory = onboardingFactory)
            val firstLaunch by onboarding.state.collectAsStateWithLifecycle()
            AnimeVaultTheme(settings = appearance, graphicsPreset = graphicsPreset ?: GraphicsPreset.BALANCED) {
                // Show callback outcome on cold/warm launch, including failures, without exposing the URI.
                val communityNotice by container.community.sessions.notice.collectAsStateWithLifecycle()
                communityNotice?.let { message ->
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { container.community.sessions.notice.value = null },
                        title = { androidx.compose.material3.Text("Сообщество") },
                        text = { androidx.compose.material3.Text(message) },
                        confirmButton = { androidx.compose.material3.TextButton(onClick = { container.community.sessions.notice.value = null }) { androidx.compose.material3.Text("Понятно") } },
                    )
                }
                val ready = firstLaunch.gate == LaunchGate.READY
                val visualSettings = LocalVaultVisualSettings.current
                // A user-disabled animation is respected; battery saver/Performance only shorten it.
                val introVisible = shouldShowVaultIntro(
                    launcherReveal = showLaunchIntro,
                    ready = ready,
                    graphicsLoaded = graphicsPreset != null,
                    decorativeAnimationsEnabled = appearance.decorativeAnimations,
                    systemMotionEnabled = visualSettings.motion != VaultMotionMode.OFF,
                )
                ReportDrawnWhen { graphicsPreset != null && firstLaunch.gate != LaunchGate.LOADING && !introVisible }
                val notificationAccess = rememberNotificationAccess(
                    autoRequest = ready && graphicsPreset != null && !introVisible,
                )
                CompositionLocalProvider(LocalNotificationAccess provides notificationAccess,
                    LocalAnimeTitles provides AnimeTitlePresentation(titleLanguage, titleIndex, container.uiPreferences::setTitleLanguage)) {
                    Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                        // Keep the existing navigation mounted beneath the short visual overlay.
                        Box(
                            if (introVisible) Modifier.fillMaxSize().clearAndSetSemantics { }
                            else Modifier.fillMaxSize(),
                        ) {
                            if (ready) {
                                AnimeVaultApp(
                                    isInPictureInPictureMode = isPlayerInPictureInPicture,
                                    onEnterPictureInPicture = { enterPlayerPictureInPicture(this@MainActivity) },
                                )
                            } else {
                                val accountFactory = remember(container) {
                                    AccountViewModel.Factory(container.accountRepository)
                                }
                                val account: AccountViewModel = viewModel(
                                    key = "onboarding-account",
                                    factory = accountFactory,
                                )
                                OnboardingRoute(onboarding, account)
                            }
                        }
                        if (introVisible) {
                            AnimeVaultLaunchIntro(
                                motionScale = when (visualSettings.motion) {
                                    VaultMotionMode.MINIMAL -> .5f
                                    VaultMotionMode.REDUCED -> .65f
                                    else -> 1f
                                },
                                onFinished = { showLaunchIntro = false },
                            )
                        } else if (graphicsPreset != null && firstLaunch.gate != LaunchGate.LOADING && showLaunchIntro) {
                            LaunchedEffect(Unit) { showLaunchIntro = false }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // The launcher may reuse MainActivity without recreating it.
        // OAuth/deep-link intents still bypass the branding sequence.
        showLaunchIntro = claimVaultReveal(
            launcherLaunch = intent.action == Intent.ACTION_MAIN,
            restoredState = false,
        )
        handleAniListIntent(intent)
        handleCommunityIntent(intent)
    }

    private fun handleCommunityIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: return
        if (uri.scheme != "animevault" || uri.host != "auth") return
        // Consume sensitive Intent data before recreation; never log callback URIs.
        intent.data = null
        val community = (application as AnimeVaultApplication).container.community
        lifecycleScope.launch {
            try { community.auth.callback(uri) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { community.sessions.notice.value = com.sergey.animevault.data.community.communityMessage(e) }
        }
    }

    private fun handleAniListIntent(intent: Intent?) {
        val repository = (application as? AnimeVaultApplication)?.container?.aniListSyncRepository ?: return
        if (!repository.handleOAuthRedirect(intent?.data)) return
        lifecycleScope.launch { repository.refreshViewer() }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isPlayerInPictureInPicture = isInPictureInPictureMode
    }
}
