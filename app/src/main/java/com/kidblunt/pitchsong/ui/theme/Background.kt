package com.kidblunt.pitchsong.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate

/// Glowing abstract aurora: soft drifting light orbs plus two slowly turning neon rings.
/// Same look as the iOS AppBackground.
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val colors = LocalThemeColors.current

    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    val spin by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(28_000, easing = LinearEasing)),
        label = "spin",
    )

    val d = if (animate) drift else 0f
    val s = if (animate) spin else 0f

    Box(modifier = modifier.fillMaxSize().background(colors.bg)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val m = maxOf(w, h)

            fun orb(color: Color, diameter: Float, alpha: Float, x: Float, y: Float) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                        center = Offset(x, y),
                        radius = diameter / 2f,
                    ),
                    radius = diameter / 2f,
                    center = Offset(x, y),
                )
            }

            orb(Magenta, m * 0.85f, 0.50f, w * lerp(0.25f, 0.05f, d), h * lerp(0.20f, 0.08f, d))
            orb(Violet, m * 0.95f, 0.50f, w * lerp(0.75f, 0.95f, d), h * lerp(0.78f, 0.92f, d))
            orb(Cyan, m * 0.55f, 0.22f, w * lerp(0.60f, 0.85f, d), h * lerp(0.45f, 0.30f, d))
            orb(Amber, m * 0.40f, 0.16f, w * lerp(0.35f, 0.15f, d), h * lerp(0.55f, 0.70f, d))

            // Two slowly turning neon rings.
            rotate(degrees = s, pivot = Offset(w * 0.95f, h * 0.12f)) {
                drawCircle(
                    color = Violet2.copy(alpha = 0.30f),
                    radius = m * 1.05f / 2f,
                    center = Offset(w * 0.95f, h * 0.12f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                )
            }
            rotate(degrees = -s, pivot = Offset(w * 0.02f, h * 0.92f)) {
                drawCircle(
                    color = Magenta.copy(alpha = 0.22f),
                    radius = m * 0.75f / 2f,
                    center = Offset(w * 0.02f, h * 0.92f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
                )
            }

            // Gentle dark vignette keeps text readable (dark mode only).
            if (colors.bg == BgDark) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, BgDark.copy(alpha = 0.35f)),
                    ),
                )
            }
        }
        content()
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
