package com.kidblunt.pitchsong.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.ui.components.BrandMark
import com.kidblunt.pitchsong.ui.theme.AuroraBackground
import com.kidblunt.pitchsong.ui.theme.CtaGradient
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Orange

private val barHeights = listOf(14f, 26f, 40f, 24f, 48f, 30f, 38f, 20f, 12f)

/// Animated launch splash: glowing logo with pulsing rings and a moving sound wave.
@Composable
fun SplashScreen() {
    val colors = LocalThemeColors.current

    var appear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appear = true }

    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Restart),
        label = "pulse",
    )
    val wave by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "wave",
    )

    AuroraBackground {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Logo with two expanding gradient rings.
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
                repeat(2) { index ->
                    val ringProgress = (pulse + index * 0.5f) % 1f
                    Box(
                        Modifier
                            .size(150.dp)
                            .scale(0.85f + ringProgress * 0.8f)
                            .alpha((1f - ringProgress) * 0.8f)
                            .clip(CircleShape)
                            .border(width = 2.dp, brush = CtaGradient, shape = CircleShape),
                    )
                }
                BrandMark(
                    size = 116.dp,
                    modifier = Modifier
                        .scale(if (appear) 1f else 0.55f)
                        .alpha(if (appear) 1f else 0f),
                )
            }

            Spacer(Modifier.height(20.dp))

            // Sound wave bars.
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(50.dp),
            ) {
                barHeights.forEachIndexed { index, height ->
                    Box(
                        Modifier
                            .width(5.dp)
                            .height(height.dp)
                            .graphicsLayer {
                                val phase = (wave + index * 0.13f) % 1f
                                scaleY = if (appear) (0.5f + 0.5f * phase) else 0.4f
                            }
                            .clip(RoundedCornerShape(3.dp))
                            .background(CtaGradient),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(if (appear) 1f else 0f)
                    .graphicsLayer { translationY = if (appear) 0f else 14f },
            ) {
                Row {
                    Text(
                        "PITCH",
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = 3.sp),
                        color = colors.text,
                    )
                    Text(
                        "SONG",
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = 3.sp),
                        color = Orange,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "by Blunt Entertainment",
                    fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp,
                    color = colors.muted,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Pitch your sound.",
                    fontFamily = Nunito, fontSize = 13.sp,
                    color = colors.magentaText,
                )
            }
        }
    }
}
