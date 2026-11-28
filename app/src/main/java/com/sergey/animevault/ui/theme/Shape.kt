package com.sergey.animevault.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.design.VaultRadius

val AnimeVaultShapes = Shapes(
    extraSmall = RoundedCornerShape(VaultRadius.micro),
    small = RoundedCornerShape(VaultRadius.small),
    medium = RoundedCornerShape(VaultRadius.medium),
    large = RoundedCornerShape(VaultRadius.large),
    extraLarge = RoundedCornerShape(VaultRadius.extraLarge),
)

val EditorialShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)
