package com.naotendo.polkedex.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer

/** Pokébola desenhada em vetor (Canvas): serve de logo, marca d'água e loading. */
@Composable
fun PokeballMark(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val stroke = diameter * 0.075f
        val c = Offset(size.width / 2f, size.height / 2f)
        val ringRadius = radius - stroke / 2f
        val buttonOuter = radius * 0.34f

        drawCircle(color, ringRadius, c, style = Stroke(stroke))
        drawLine(color, Offset(c.x - ringRadius, c.y), Offset(c.x - buttonOuter, c.y), strokeWidth = stroke)
        drawLine(color, Offset(c.x + buttonOuter, c.y), Offset(c.x + ringRadius, c.y), strokeWidth = stroke)
        drawCircle(color, buttonOuter - stroke / 2f, c, style = Stroke(stroke))
        drawCircle(color, buttonOuter * 0.38f, c)
    }
}

@Composable
fun SpinningPokeball(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    durationMillis: Int = 20_000,
) {
    val transition = rememberInfiniteTransition(label = "spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    PokeballMark(modifier.graphicsLayer { rotationZ = angle }, color)
}
