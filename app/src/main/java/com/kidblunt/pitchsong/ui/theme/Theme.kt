package com.kidblunt.pitchsong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

class ThemeColors(
    val bg: Color,
    val bg2: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val muted: Color,
    val faint: Color,
    val magentaText: Color,
    val amberText: Color,
    val cyanText: Color,
    val successText: Color,
    val violet2Text: Color,
    val danger: Color,
)

val LocalThemeColors = staticCompositionLocalOf {
    ThemeColors(
        bg = BgDark, bg2 = Bg2Dark, surface = SurfaceDark, surface2 = Surface2Dark,
        text = TextDark, muted = MutedDark, faint = FaintDark,
        magentaText = MagentaTextDark, amberText = AmberTextDark, cyanText = CyanTextDark,
        successText = SuccessTextDark, violet2Text = Violet2TextDark, danger = DangerDark,
    )
}

val MagentaText: Color
    @Composable get() = LocalThemeColors.current.magentaText
val AmberText: Color
    @Composable get() = LocalThemeColors.current.amberText
val CyanText: Color
    @Composable get() = LocalThemeColors.current.cyanText
val SuccessText: Color
    @Composable get() = LocalThemeColors.current.successText
val Violet2Text: Color
    @Composable get() = LocalThemeColors.current.violet2Text
val Danger: Color
    @Composable get() = LocalThemeColors.current.danger

val CtaGradient: Brush
    @Composable get() = Brush.horizontalGradient(listOf(Magenta, Orange, Amber))

val CoolGradient: Brush
    @Composable get() = Brush.horizontalGradient(listOf(Magenta, Violet, Cyan))

private val DarkScheme = darkColorScheme(
    primary = Magenta,
    onPrimary = CtaText,
    secondary = Violet,
    background = BgDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
    surfaceVariant = Surface2Dark,
    onSurfaceVariant = MutedDark,
    outline = Line,
)

private val LightScheme = lightColorScheme(
    primary = Magenta,
    onPrimary = CtaText,
    secondary = Violet,
    background = BgLight,
    onBackground = TextLight,
    surface = SurfaceLight,
    onSurface = TextLight,
    surfaceVariant = Surface2Light,
    onSurfaceVariant = MutedLight,
    outline = Line,
)

@Composable
fun PitchsongTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val currentDensity = LocalDensity.current
    // Gentle scale factor for narrow or high-DPI screens so cards match iPhone proportions.
    val widthScale = (configuration.screenWidthDp / 410f).coerceIn(0.84f, 1.05f)
    val adaptiveDensity = Density(
        density = currentDensity.density * widthScale,
        fontScale = currentDensity.fontScale.coerceAtMost(1.1f),
    )

    val colors = if (darkTheme) {
        ThemeColors(
            bg = BgDark, bg2 = Bg2Dark, surface = SurfaceDark, surface2 = Surface2Dark,
            text = TextDark, muted = MutedDark, faint = FaintDark,
            magentaText = MagentaTextDark, amberText = AmberTextDark, cyanText = CyanTextDark,
            successText = SuccessTextDark, violet2Text = Violet2TextDark, danger = DangerDark,
        )
    } else {
        ThemeColors(
            bg = BgLight, bg2 = Bg2Light, surface = SurfaceLight, surface2 = Surface2Light,
            text = TextLight, muted = MutedLight, faint = FaintLight,
            magentaText = MagentaTextLight, amberText = AmberTextLight, cyanText = CyanTextLight,
            successText = SuccessTextLight, violet2Text = Violet2TextLight, danger = DangerLight,
        )
    }

    CompositionLocalProvider(
        LocalDensity provides adaptiveDensity,
        LocalThemeColors provides colors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            content = content,
        )
    }
}
