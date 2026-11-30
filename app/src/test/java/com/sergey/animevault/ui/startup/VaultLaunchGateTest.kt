package com.sergey.animevault.ui.startup

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class VaultLaunchGateTest {
    @Test
    fun repeatedLauncherEntriesReceiveTheIntro() {
        val gate = VaultLaunchGate()
        assertThat(gate.claim(launcherLaunch = true, restoredState = false)).isTrue()
        assertThat(gate.claim(launcherLaunch = true, restoredState = false)).isTrue()
    }

    @Test
    fun aDeepLinkDoesNotConsumeAFutureLauncherEntry() {
        val gate = VaultLaunchGate()
        assertThat(gate.claim(launcherLaunch = false, restoredState = false)).isFalse()
        assertThat(gate.claim(launcherLaunch = true, restoredState = false)).isTrue()
    }

    @Test
    fun restorationAndNonLauncherIntentsDoNotShowIntro() {
        val gate = VaultLaunchGate()
        assertThat(gate.claim(launcherLaunch = true, restoredState = true)).isFalse()
        assertThat(gate.claim(launcherLaunch = false, restoredState = false)).isFalse()
    }

    @Test
    fun powerSavingGraphicsDoNotSilenceAnExplicitEntrance() {
        assertThat(
            shouldShowVaultIntro(
                launcherReveal = true,
                ready = true,
                graphicsLoaded = true,
                decorativeAnimationsEnabled = true,
                systemMotionEnabled = true,
            ),
        ).isTrue()
    }

    @Test
    fun accessibilityAndOnboardingStillSuppressTheIntro() {
        fun visible(
            ready: Boolean = true,
            decorated: Boolean = true,
            motion: Boolean = true,
            graphics: Boolean = true,
        ) = shouldShowVaultIntro(
            launcherReveal = true,
            ready = ready,
            graphicsLoaded = graphics,
            decorativeAnimationsEnabled = decorated,
            systemMotionEnabled = motion,
        )
        assertThat(visible(ready = false)).isFalse()
        assertThat(visible(graphics = false)).isFalse()
        assertThat(visible(decorated = false)).isFalse()
        assertThat(visible(motion = false)).isFalse()
    }
}
