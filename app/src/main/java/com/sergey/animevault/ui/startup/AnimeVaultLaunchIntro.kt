package com.sergey.animevault.ui.startup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sergey.animevault.R
import com.sergey.animevault.ui.components.AnimeVaultBrandImage

/** A short, finite reveal over the existing launch gate. No particle engine or network. */
@Composable
fun AnimeVaultLaunchIntro(motionScale: Float, onFinished: () -> Unit) {
    val finished = rememberUpdatedState(onFinished)
    if (motionScale < 1f) {
        LaunchedEffect(Unit) { finished.value() }
        return
    }
    val alpha = remember { Animatable(1f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) finished.value()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(0f, tween(360))
        finished.value()
    }
    BackHandler { finished.value() }
    val skip = stringResource(R.string.launch_skip_intro)
    Box(
        Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }
            .background(MaterialTheme.colorScheme.background)
            .clickable(role = Role.Button, onClick = { finished.value() })
            .semantics { contentDescription = skip }.safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AnimeVaultBrandImage(portrait = true, decodeSize = 256,
                modifier = Modifier.size(80.dp), contentDescription = null)
            Text("AnimeVault", style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}
