package com.kidblunt.pitchsong.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.R

// Nunito — a rounded typeface close to the iOS rounded design font.
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black),
)

/// Fixed design sizes used across the app.
object AppType {
    val kicker = TextStyle(
        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp,
        letterSpacing = 2.2.sp,
    )
    val screenTitle = TextStyle(
        fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 30.sp,
    )
    val cardHeadline = TextStyle(
        fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp,
    )
}
