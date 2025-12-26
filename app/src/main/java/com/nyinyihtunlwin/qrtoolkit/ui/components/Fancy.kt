package com.nyinyihtunlwin.qrtoolkit.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

@Composable
fun FancyBackground(content: @Composable BoxScope.() -> Unit) {
    val t = rememberInfiniteTransition(label = "bg")
    val p by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "p"
    )

    val c1 = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val c2 = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    val c3 = MaterialTheme.colorScheme.background

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(c1, c2, c3),
                    start = Offset(0f, 400f + 900f * p),
                    end = androidx.compose.ui.geometry.Offset(900f, 900f - 900f * p),
                )
            ),
        content = content
    )
}

@Composable
fun Modifier.glassCard(): Modifier = this
    .clip(RoundedCornerShape(22.dp))
    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.30f))
    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(22.dp))