package com.sergey.animevault.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergey.animevault.ui.components.VaultPrimaryButton
import com.sergey.animevault.ui.design.VaultMotion
import com.sergey.animevault.ui.design.VaultSize
import com.sergey.animevault.ui.design.VaultSpacing
import com.sergey.animevault.ui.settings.AccountUiState
import kotlin.math.roundToInt

@Composable
internal fun OnboardingScreen(
    state: OnboardingUiState,
    account: AccountUiState,
    motionScale: Float,
    onStart: () -> Unit,
    onGoogle: () -> Unit,
    onGuest: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().testTag("first-launch"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(VaultSpacing.xl),
        ) {
            if (state.gate == LaunchGate.LOADING || state.gate == LaunchGate.ERROR) {
                Text("ANIMEVAULT", color = colors.onBackground, style = MaterialTheme.typography.labelLarge)
                HorizontalDivider(color = colors.outlineVariant)
                if (state.gate == LaunchGate.ERROR) {
                    OnboardingHeading("Не удалось запустить AnimeVault")
                    Notice(state.error.orEmpty(), error = true)
                    PrimaryAction("Попробовать снова", onRetry)
                } else {
                    CircularProgressIndicator(color = colors.primary)
                    Text("Запускаем AnimeVault", color = colors.onBackground,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            } else {
                StepHeader(state.step, onBack)
                Page(state, account, motionScale, onStart, onGoogle, onGuest, onFinish)
            }
        }
    }
}

@Composable
private fun Page(
    state: OnboardingUiState,
    account: AccountUiState,
    motionScale: Float,
    onStart: () -> Unit,
    onGoogle: () -> Unit,
    onGuest: () -> Unit,
    onFinish: () -> Unit,
) {
    val duration = (VaultMotion.standard * motionScale).roundToInt().coerceAtLeast(0)
    val colors = MaterialTheme.colorScheme
    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            (fadeIn(tween(duration)) togetherWith fadeOut(tween(duration / 2))).using(
                SizeTransform(clip = false) { _, _ -> tween(duration) },
            )
        },
        label = "first-launch-page",
    ) { step ->
        Column(
            Modifier.fillMaxWidth().testTag("onboarding-" + step.name.lowercase()),
            verticalArrangement = Arrangement.spacedBy(VaultSpacing.lg),
        ) {
            when (step) {
                OnboardingStep.WELCOME -> {
                    OnboardingHeading("Добро пожаловать в AnimeVault")
                    Column {
                        WelcomeLine("Каталог", "Найдите тайтл и выберите источник.")
                        WelcomeLine("Библиотека", "Собирайте списки и возвращайтесь к незавершённым сериям.")
                        WelcomeLine("Офлайн", "Скачивайте серии для просмотра без сети.")
                    }
                    PrimaryAction("Начать", onStart)
                }
                OnboardingStep.ACCOUNT -> {
                    OnboardingHeading("Вход в AnimeVault")
                    Text("Войдите через Google или продолжите как гость. Войти позже можно в настройках.",
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                    PrimaryAction(
                        label = if (account.busy) "Подключаемся…" else "Продолжить с Google",
                        onClick = onGoogle,
                        enabled = !account.busy,
                        icon = Icons.Outlined.AccountCircle,
                        busy = account.busy,
                    )
                    OutlinedButton(
                        onClick = onGuest,
                        modifier = Modifier.fillMaxWidth().heightIn(min = VaultSize.touchTarget).testTag("continue-guest"),
                        shape = RectangleShape,
                    ) {
                        Text("Продолжить как гость")
                    }
                    account.message?.let { Notice(it, account.isError) }
                }
                OnboardingStep.FINISH -> {
                    OnboardingHeading(state.name?.let { "Привет, $it!" } ?: "Добро пожаловать!")
                    Text("Откройте каталог или добавьте папку с сериями в настройках.",
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                    PrimaryAction(
                        if (state.error == null) "В AnimeVault" else "Попробовать снова",
                        onFinish, enabled = !state.saving, busy = state.saving,
                    )
                    state.error?.let { Notice(it, true) }
                }
            }
        }
    }
}

@Composable
private fun StepHeader(step: OnboardingStep, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = VaultSize.touchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VaultSpacing.sm),
        ) {
            if (step != OnboardingStep.WELCOME) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("onboarding-back")) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = colors.onBackground)
                }
            }
            Text("ANIMEVAULT", color = colors.onBackground, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.weight(1f))
            Text("Шаг ${step.ordinal + 1} из ${OnboardingStep.entries.size}",
                color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        }
        HorizontalDivider(color = colors.outlineVariant)
    }
}

@Composable
private fun OnboardingHeading(text: String) {
    val typography = MaterialTheme.typography
    val style = if (LocalDensity.current.fontScale > 1.3f) typography.headlineLarge else typography.displayMedium
    Text(text, color = MaterialTheme.colorScheme.onBackground, style = style,
        modifier = Modifier.semantics { heading() })
}

@Composable
private fun WelcomeLine(title: String, detail: String) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.outlineVariant)
    Column(Modifier.fillMaxWidth().padding(vertical = VaultSpacing.md)) {
        Text(title, color = colors.onBackground, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PrimaryAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.AutoMirrored.Outlined.ArrowForward,
    busy: Boolean = false,
) {
    VaultPrimaryButton(
        text = label,
        onClick = onClick,
        enabled = enabled,
        loading = busy,
        icon = icon,
        modifier = Modifier.fillMaxWidth().testTag("primary-action"),
    )
}

@Composable
private fun Notice(text: String, error: Boolean) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = if (error) colors.error else colors.outlineVariant)
    Text(
        text,
        color = if (error) colors.error else colors.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
