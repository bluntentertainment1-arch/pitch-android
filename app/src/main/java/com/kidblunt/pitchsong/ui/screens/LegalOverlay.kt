package com.kidblunt.pitchsong.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.data.LegalSection
import com.kidblunt.pitchsong.ui.components.BrandMark
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.AuroraBackground
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.MagentaText
import com.kidblunt.pitchsong.ui.theme.Nunito

/// Full-screen legal / info document (Privacy Policy, Terms, About Us).
@Composable
fun LegalOverlay(
    title: String,
    updated: String?,
    sections: List<LegalSection>,
    showsBrand: Boolean = false,
    onClose: () -> Unit,
) {
    val colors = LocalThemeColors.current

    AuroraBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
        ) {
            // Inline navigation bar: title centered, close on the right.
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(
                    title,
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = colors.text,
                    modifier = Modifier.align(Alignment.Center),
                )
                IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.magentaText)
                }
            }

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (showsBrand) {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BrandMark(size = 72.dp)
                        Text(
                            "Pitchsong by Blunt Entertainment",
                            fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                            color = colors.muted,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title,
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 30.sp),
                        color = colors.text,
                    )
                    updated?.let {
                        Text(
                            "Last updated: $it",
                            fontFamily = Nunito, fontSize = 13.sp,
                            color = colors.muted,
                        )
                    }
                }

                sections.forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            section.heading,
                            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                            color = AmberText,
                        )
                        section.paragraphs.forEach { paragraph ->
                            Text(
                                paragraph,
                                fontFamily = Nunito, fontSize = 14.5.sp,
                                color = colors.text.copy(alpha = 0.9f),
                            )
                        }
                        section.bullets.forEach { bullet ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "•",
                                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.5.sp,
                                    color = MagentaText,
                                )
                                Text(
                                    bullet,
                                    fontFamily = Nunito, fontSize = 14.5.sp,
                                    color = colors.text.copy(alpha = 0.9f),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
