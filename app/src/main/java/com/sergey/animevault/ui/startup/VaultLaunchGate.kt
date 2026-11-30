package com.sergey.animevault.ui.startup

/**
 * The launcher is an explicit entrance, even while the Android process is still alive.
 * Never turn a previous deep link or completed reveal into a process-wide veto.
 */
internal class VaultLaunchGate {
    fun claim(launcherLaunch: Boolean, restoredState: Boolean): Boolean =
        launcherLaunch && !restoredState
}

/** Separate, testable policy so power-saving graphics presets do not silence the intro. */
internal fun shouldShowVaultIntro(
    launcherReveal: Boolean,
    ready: Boolean,
    graphicsLoaded: Boolean,
    decorativeAnimationsEnabled: Boolean,
    systemMotionEnabled: Boolean,
): Boolean = launcherReveal && ready && graphicsLoaded &&
    decorativeAnimationsEnabled && systemMotionEnabled

private val launchGate = VaultLaunchGate()

internal fun claimVaultReveal(launcherLaunch: Boolean, restoredState: Boolean): Boolean =
    launchGate.claim(launcherLaunch, restoredState)
