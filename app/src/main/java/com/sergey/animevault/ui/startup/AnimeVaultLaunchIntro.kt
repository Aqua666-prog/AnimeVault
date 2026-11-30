package com.sergey.animevault.ui.startup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sergey.animevault.R
import com.sergey.animevault.ui.theme.VaultLemon
import com.sergey.animevault.ui.theme.VaultNightDeep
import com.sergey.animevault.ui.theme.VaultViolet
import com.sergey.animevault.ui.theme.VaultWhite

/** Original cinematic brand reveal: finite, vector-only, and never blocks app navigation. */
private const val IntroDurationMillis = 2100

@Composable
fun AnimeVaultLaunchIntro(motionScale: Float, onFinished: () -> Unit) {
    val latestFinish by rememberUpdatedState(onFinished)
    var completed by remember { mutableStateOf(false) }
    val finishOnce: () -> Unit = {
        if (!completed) {
            completed = true
            latestFinish()
        }
    }
    if (motionScale <= 0f) {
        LaunchedEffect(Unit) { finishOnce() }
        return
    }

    val progress = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) finishOnce()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(
            1f,
            tween((IntroDurationMillis * motionScale.coerceIn(.35f, 1f)).toInt(), easing = LinearEasing),
        )
        finishOnce()
    }
    BackHandler { finishOnce() }

    val skip = stringResource(R.string.launch_skip_intro)
    val t = progress.value
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(VaultNightDeep)
            .graphicsLayer { alpha = 1f - introPhase(t, .85f, 1f) }
            .clickable(role = Role.Button, onClickLabel = skip) { finishOnce() }
            .semantics { contentDescription = skip },
    ) {
        val compact = maxHeight < 300.dp
        val emblemSize = minOf(maxWidth * .56f, maxHeight * .52f, 220.dp)
        val wordSize = if (compact) 22.sp else 30.sp
        val titleReveal = introPhase(t, .50f, .73f)

        Column(
            modifier = Modifier.align(Alignment.Center).safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(
                Modifier.size(emblemSize)
                    .graphicsLayer {
                        val arrival = introPhase(t, .12f, .50f)
                        val zoom = 1.10f - .10f * arrival
                        scaleX = zoom
                        scaleY = zoom
                    },
            ) {
                drawVaultEmblem(t)
            }

            Spacer(Modifier.height(if (compact) 2.dp else 12.dp))
            Text(
                text = "AnimeVault",
                color = VaultWhite,
                fontWeight = FontWeight.Bold,
                fontSize = wordSize,
                letterSpacing = 2.sp,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    alpha = titleReveal
                    translationY = (1f - titleReveal) * 10.dp.toPx()
                },
            )
            Spacer(Modifier.height(12.dp))
            Canvas(Modifier.width(if (compact) 92.dp else 132.dp).height(2.dp)) {
                val line = introPhase(t, .65f, .85f)
                val half = size.width * .5f * line
                if (half > 0f) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, VaultLemon.copy(alpha = .95f), Color.Transparent),
                            startX = center.x - half,
                            endX = center.x + half,
                        ),
                        start = Offset(center.x - half, center.y),
                        end = Offset(center.x + half, center.y),
                        strokeWidth = size.height,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawVaultEmblem(time: Float) {
    val midpoint = center
    val unit = size.minDimension
    val upperLeft = Offset(midpoint.x - unit * .27f, midpoint.y - unit * .32f)
    val upperRight = Offset(midpoint.x + unit * .27f, midpoint.y - unit * .32f)
    val point = Offset(midpoint.x, midpoint.y + unit * .32f)

    val left = introPhase(time, .07f, .42f)
    val right = introPhase(time, .26f, .60f)
    val light = introPhase(time, .05f, .40f) * (1f - introPhase(time, .73f, .94f))
    val glowRadius = unit * .70f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(VaultViolet.copy(alpha = .20f * light), Color.Transparent),
            center = midpoint,
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = midpoint,
    )

    // Two luminous ribbons converge into the original AnimeVault V symbol.
    val width = unit * .065f
    if (left > 0f) {
        val end = toward(upperLeft, point, left)
        drawLine(VaultViolet.copy(alpha = .24f), upperLeft, end, width * 3.8f, StrokeCap.Round)
        drawLine(
            Brush.linearGradient(listOf(VaultViolet, Color(0xFFB99BFF)), upperLeft, point),
            upperLeft, end, width, StrokeCap.Round,
        )
    }
    if (right > 0f) {
        val end = toward(upperRight, point, right)
        drawLine(VaultLemon.copy(alpha = .20f), upperRight, end, width * 3.3f, StrokeCap.Round)
        drawLine(
            Brush.linearGradient(listOf(VaultLemon, Color(0xFFE9FFA6)), upperRight, point),
            upperRight, end, width * .78f, StrokeCap.Round,
        )
    }

    // Restrained light sweep: no full-screen white flash or repeated particle system.
    val sweep = introPhase(time, .51f, .72f)
    val sweepFade = 1f - introPhase(time, .71f, .88f)
    if (sweep in 0f..1f && sweepFade > 0f && sweep > 0f) {
        val x = midpoint.x + (sweep - .5f) * unit * .9f
        drawLine(
            VaultWhite.copy(alpha = .38f * sweepFade),
            Offset(x - unit * .16f, midpoint.y - unit * .35f),
            Offset(x + unit * .16f, midpoint.y + unit * .34f),
            unit * .013f,
            StrokeCap.Round,
        )
    }
}

internal fun introPhase(progress: Float, start: Float, end: Float): Float {
    val x = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun toward(start: Offset, target: Offset, fraction: Float): Offset =
    Offset(
        start.x + (target.x - start.x) * fraction,
        start.y + (target.y - start.y) * fraction,
    )
