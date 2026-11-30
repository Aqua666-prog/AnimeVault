package com.sergey.animevault.ui.preferences

enum class GraphicsPreset(val storageId: String) {
    PERFORMANCE("performance"),
    BALANCED("balanced"),
    CINEMATIC_ULTRA("cinematic_ultra"),
    ;

    internal companion object {
        fun fromStorage(id: String?) = if (id == PERFORMANCE.storageId) PERFORMANCE else BALANCED
    }
}

internal fun GraphicsPreset.effectivePreset(powerSaveMode: Boolean): GraphicsPreset =
    if (powerSaveMode || this == GraphicsPreset.PERFORMANCE) GraphicsPreset.PERFORMANCE else GraphicsPreset.BALANCED

internal fun GraphicsPreset.motionMode(appearance: AppearanceSettings, systemEnabled: Boolean): VaultMotionMode =
    when {
        !systemEnabled || appearance.effectiveMotion == VaultMotionMode.OFF -> VaultMotionMode.OFF
        this == GraphicsPreset.PERFORMANCE -> VaultMotionMode.MINIMAL
        else -> appearance.effectiveMotion
    }
