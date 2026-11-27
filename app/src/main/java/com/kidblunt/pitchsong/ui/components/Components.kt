package com.kidblunt.pitchsong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.ui.theme.AppType
import com.kidblunt.pitchsong.ui.theme.CtaGradient
import com.kidblunt.pitchsong.ui.theme.CtaText
import com.kidblunt.pitchsong.ui.theme.Line
import com.kidblunt.pitchsong.ui.theme.Line2
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Orange
import com.kidblunt.pitchsong.ui.theme.Violet

// MARK: - Card

/// Rounded card with the translucent surface gradient, hairline border and soft glow,
/// matching the iOS `.card()` style (highlighted adds a neon border + tint).
@Composable
fun Modifier.card(
    padding: Dp = 16.dp,
    highlighted: Boolean = false,
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
): Modifier {
    val colors = LocalThemeColors.current
    val baseSurface = colors.surface
    val cardBrush = Brush.linearGradient(
        colors = listOf(
            if (highlighted) Magenta.copy(alpha = 0.10f) else baseSurface,
            baseSurface.copy(alpha = 0.75f),
        ),
    )
    val highlightBrush = Brush.linearGradient(
        listOf(
            Magenta.copy(alpha = 0.9f),
            Violet.copy(alpha = 0.6f),
            Color(0xFF3FD0FF).copy(alpha = 0.7f),
        ),
    )
    val borderModifier = if (highlighted) {
        Modifier.border(
            width = 1.4.dp,
            brush = highlightBrush,
            shape = shape,
        )
    } else {
        Modifier.border(width = 1.dp, color = Line, shape = shape)
    }
    return this
        .clip(shape)
        .background(cardBrush)
        .then(borderModifier)
        .padding(padding)
}

// MARK: - Buttons

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val targetAlpha = if (enabled) 1f else 0.5f
    val buttonBrush = CtaGradient
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .graphicsLayer { alpha = targetAlpha }
            .background(buttonBrush)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = CtaText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CtaText)
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = LocalThemeColors.current.text,
) {
    val colors = LocalThemeColors.current
    val containerColor = colors.surface2.copy(alpha = 0.6f)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(13.dp),
        color = containerColor,
        contentColor = contentColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, Line2),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

// MARK: - Brand mark

/// Draws the brand glyph: two rounded bars + a play triangle (same shape as the app icon).
private fun DrawScope.drawBrandGlyph(brush: Brush) {
    val s = this.size.minDimension / 32f
    val x0 = (this.size.width - 32f * s) / 2f
    val y0 = (this.size.height - 32f * s) / 2f

    fun roundedBar(left: Float, top: Float, width: Float, height: Float) {
        drawRoundRect(
            brush = brush,
            topLeft = Offset(x0 + left * s, y0 + top * s),
            size = Size(width * s, height * s),
            cornerRadius = CornerRadius(1.75f * s, 1.75f * s),
            style = Fill,
        )
    }

    roundedBar(6f, 13f, 3.5f, 9f)
    roundedBar(12f, 8f, 3.5f, 16f)

    val path = Path().apply {
        moveTo(x0 + 19f * s, y0 + 10f * s)
        lineTo(x0 + 27f * s, y0 + 16f * s)
        lineTo(x0 + 19f * s, y0 + 22f * s)
        close()
    }
    drawPath(path, brush = brush)
}

/// The rounded-square logo with the gradient glyph and orange glow.
@Composable
fun BrandMark(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    val colors = LocalThemeColors.current
    val surfaceColor = colors.surface2
    val glyphBrush = CtaGradient
    val corner = size * 0.25f
    Box(
        modifier
            .size(size)
            .drawBehind {
                val radius = this.size.maxDimension * 0.9f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Orange.copy(alpha = 0.55f), Color.Transparent),
                        radius = radius,
                    ),
                    radius = radius,
                )
            }
            .clip(RoundedCornerShape(corner))
            .background(surfaceColor)
            .border(1.dp, Line2, RoundedCornerShape(corner))
            .drawBehind { drawBrandGlyph(glyphBrush) },
    )
}

/// "PITCHSONG" wordmark: PITCH in text color, SONG in orange.
@Composable
fun BrandWordmark(style: TextStyle = MaterialTheme.typography.titleLarge) {
    val wordmarkColor = LocalThemeColors.current.text
    Row {
        Text("PITCH", style = style, color = wordmarkColor, fontFamily = Nunito)
        Text("SONG", style = style, color = Orange, fontFamily = Nunito)
    }
}

/// Row used across the app: logo + wordmark + "by Blunt Entertainment" + trailing menu button.
@Composable
fun BrandHeader(
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalThemeColors.current
    val mutedColor = colors.muted
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BrandMark(size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            BrandWordmark(TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 17.sp, letterSpacing = 1.2.sp))
            Text(
                "by Blunt Entertainment",
                fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 11.sp,
                color = mutedColor,
            )
        }
        Spacer(Modifier.weight(1f))
        MenuButton(onClick = onMenuClick)
    }
}

/// The round hamburger button that opens the Menu.
@Composable
fun MenuButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalThemeColors.current
    val surfaceColor = colors.surface2.copy(alpha = 0.85f)
    val textColor = colors.text
    Box(
        modifier = modifier
            .size(44.dp)
            .drawBehind {
                val radius = this.size.maxDimension * 1.1f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Magenta.copy(alpha = 0.4f), Color.Transparent),
                        radius = radius,
                    ),
                    radius = radius,
                )
            }
            .clip(CircleShape)
            .background(surfaceColor)
            .border(1.dp, Line2, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(2) {
                Box(
                    Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(textColor),
                )
            }
        }
    }
}

// MARK: - Text helpers

@Composable
fun Kicker(text: String) {
    val kickerColor = LocalThemeColors.current.magentaText
    Text(
        text.uppercase(),
        style = AppType.kicker,
        color = kickerColor,
        fontFamily = Nunito,
    )
}

/// Title whose fill is the cool gradient ("in rotation." on the home hero).
@Composable
fun GradientText(
    text: String,
    style: TextStyle,
    gradient: Brush = com.kidblunt.pitchsong.ui.theme.CoolGradient,
) {
    Text(
        text = text,
        style = style.copy(
            brush = gradient,
            fontFamily = Nunito,
        ),
    )
}

/// Screen header with kicker, big rounded title, optional subtitle and trailing menu button.
@Composable
fun ScreenHeader(
    kicker: String,
    title: String,
    subtitle: String? = null,
    onMenuClick: (() -> Unit)? = null,
) {
    val colors = LocalThemeColors.current
    val titleColor = colors.text
    val subtitleColor = colors.muted
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Kicker(kicker)
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                style = AppType.screenTitle,
                color = titleColor,
                fontFamily = Nunito,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    subtitle,
                    fontFamily = Nunito, fontSize = 14.sp,
                    color = subtitleColor,
                )
            }
        }
        if (onMenuClick != null) {
            MenuButton(onClick = onMenuClick)
        }
    }
}

/// Small section label above a group of cards ("PROMOTIONS", "PITCHSONG"...).
@Composable
fun GroupTitle(text: String, modifier: Modifier = Modifier) {
    val faintColor = LocalThemeColors.current.faint
    Text(
        text.uppercase(),
        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.5.sp,
        letterSpacing = 1.6.sp,
        color = faintColor,
        modifier = modifier.padding(start = 6.dp),
    )
}

/// Capsule label used for statuses, categories and genres.
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text,
            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.5.sp,
            color = color,
        )
    }
}

/// A row used inside cards: round-cornered tinted icon, title, optional subtitle, optional chevron.
@Composable
fun InfoRow(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String? = null,
    showsChevron: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LocalThemeColors.current
    val titleColor = colors.text
    val subtitleColor = colors.muted
    val chevronColor = colors.faint
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = titleColor)
            if (subtitle != null) {
                Text(subtitle, fontFamily = Nunito, fontSize = 12.sp, color = subtitleColor)
            }
        }
        if (showsChevron) {
            Icon(
                Icons.AutoMirrored.Rounded.NavigateNext,
                contentDescription = null,
                tint = chevronColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/// Thin divider used inside card groups.
@Composable
fun CardDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = 62.dp)
            .height(1.dp)
            .background(Line),
    )
}
