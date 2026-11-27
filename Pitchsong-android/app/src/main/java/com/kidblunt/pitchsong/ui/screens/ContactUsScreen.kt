package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MailOutline
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.LegalContent
import com.kidblunt.pitchsong.ui.components.CardDivider
import com.kidblunt.pitchsong.ui.components.InfoRow
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Nunito

@Composable
fun ContactUsScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(
                "Contact Us",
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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ScreenHeader(
                kicker = "Get in touch",
                title = "Contact us",
                subtitle = "Questions about packages, orders or the app? Message the Blunt Entertainment team.",
            )

            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                Row(Modifier.clickable { openUrl(Contact.WHATSAPP_GENERAL_LINK) }) {
                    InfoRow(
                        Icons.AutoMirrored.Filled.Message, Color(0xFF25D366),
                        "WhatsApp", Contact.WHATSAPP_DISPLAY,
                    )
                }
                CardDivider()
                Row(
                    Modifier.clickable {
                        openUrl("mailto:${Contact.EMAIL}?subject=${Uri.encode("Pitchsong support")}")
                    }
                ) {
                    InfoRow(Icons.AutoMirrored.Filled.MailOutline, com.kidblunt.pitchsong.ui.theme.CyanText, "Email", Contact.EMAIL)
                }
                CardDivider()
                Row(Modifier.clickable { openUrl(Contact.INSTAGRAM_URL) }) {
                    InfoRow(
                        Icons.Filled.CameraAlt, com.kidblunt.pitchsong.ui.theme.MagentaText,
                        "Instagram", Contact.INSTAGRAM_HANDLE,
                    )
                }
            }

            LegalContent.support.filter { it.bullets.isEmpty() }.forEach { section ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        section.heading,
                        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        color = AmberText,
                    )
                    section.paragraphs.forEach { paragraph ->
                        Text(
                            paragraph,
                            fontFamily = Nunito, fontSize = 14.sp,
                            color = colors.muted,
                        )
                    }
                }
            }

            Text(
                "Blunt Entertainment · Nigeria",
                fontFamily = Nunito, fontSize = 12.sp,
                color = colors.faint,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}
