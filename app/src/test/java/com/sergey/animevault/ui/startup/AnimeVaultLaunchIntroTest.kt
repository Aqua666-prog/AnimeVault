package com.sergey.animevault.ui.startup

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AnimeVaultLaunchIntroTest {
    @Test
    fun phasesClampBeforeAndAfterTheirWindow() {
        assertThat(introPhase(0f, .2f, .7f)).isEqualTo(0f)
        assertThat(introPhase(.2f, .2f, .7f)).isEqualTo(0f)
        assertThat(introPhase(.7f, .2f, .7f)).isEqualTo(1f)
        assertThat(introPhase(1f, .2f, .7f)).isEqualTo(1f)
    }

    @Test
    fun revealIsContinuousAndMonotonic() {
        val frames = (0..100).map { introPhase(it / 100f, .1f, .9f) }
        assertThat(frames.first()).isEqualTo(0f)
        assertThat(frames.last()).isEqualTo(1f)
        frames.zipWithNext().forEach { (before, after) ->
            assertThat(after).isAtLeast(before)
        }
        assertThat(introPhase(.5f, .1f, .9f)).isWithin(.0001f).of(.5f)
    }
}
