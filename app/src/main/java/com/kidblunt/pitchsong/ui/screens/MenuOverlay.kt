package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.data.AppConfig
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.services.ReviewManager
import com.kidblunt.pitchsong.ui.components.BrandMark
import com.kidblunt.pitchsong.ui.components.BrandWordmark
import com.kidblunt.pitchsong.ui.components.CardDivider
import com.kidblunt.pitchsong.ui.components.GroupTitle
import com.kidblunt.pitchsong.ui.components.InfoRow
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.AuroraBackground
import com.kidblunt.pitchsong.ui.theme.Blue
import com.kidblunt.pitchsong.ui.theme.CyanText
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.MagentaText
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Violet2Text

private sealed interface MenuDestination {
    data object Menu : MenuDestination
    data object Settings : MenuDestination
    data object Contact : MenuDestination
    data class Document(val doc: SettingsDocument) : MenuDestination
}

@Composable
fun MenuOverlay(vm: AppViewModel) {
    var destination by remember { mutableStateOf<MenuDestination>(MenuDestination.Menu) }

    when (val dest = destination) {
        MenuDestination.Menu -> MenuRoot(
            vm = vm,
            onNavigate = { destination = it },
        )

        MenuDestination.Settings -> SettingsScreen(
            vm = vm,
            onClose = { destination = MenuDestination.Menu },
            onOpenDocument = { destination = MenuDestination.Document(it) },
            onOpenContact = { destination = MenuDestination.Contact },
        )

        MenuDestination.Contact -> ContactUsScreen(
            onClose = { destination = MenuDestination.Menu },
        )

        is MenuDestination.Document -> LegalOverlay(
            title = dest.doc.title,
            updated = if (dest.doc.updated) com.kidblunt.pitchsong.data.LegalContent.updated else null,
            sections = dest.doc.sections,
            showsBrand = dest.doc == SettingsDocument.ABOUT,
            onClose = { destination = MenuDestination.Menu },
        )
    }
}

@Composable
private fun MenuRoot(
    vm: AppViewModel,
    onNavigate: (MenuDestination) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current

    AuroraBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(
                    "Menu",
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = colors.text,
                    modifier = Modifier.align(Alignment.Center),
                )
                Text(
                    "Close",
                    fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                    color = colors.magentaText,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable { vm.showMenu = false }
                        .padding(8.dp),
                )
            }

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BrandMark(size = 56.dp)
                    BrandWordmark(
                        TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.4.sp),
                    )
                    Text(
                        "by Blunt Entertainment",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = colors.muted,
                    )
                }

                GroupTitle("Promotions")
                Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                    Row(Modifier.clickable { vm.openCategory(PromoCategory.SPOTIFY) }) {
                        InfoRow(
                            PromoCategory.SPOTIFY.icon, Color(0xFF1DB954),
                            "Spotify promotions", "Playlist pitching",
                        )
                    }
                    CardDivider()
                    Row(Modifier.clickable { vm.openCategory(PromoCategory.TIKTOK) }) {
                        InfoRow(
                            PromoCategory.TIKTOK.icon, MagentaText,
                            "TikTok promotions", "Creators using your sound",
                        )
                    }
                    CardDivider()
                    Row(Modifier.clickable { vm.openCategory(PromoCategory.BLOG) }) {
                        InfoRow(
                            PromoCategory.BLOG.icon, Blue,
                            "Blog promotions", "Music blogs and websites",
                        )
                    }
                }

                GroupTitle("Pitchsong")
                Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                    Row(Modifier.clickable { onNavigate(MenuDestination.Settings) }) {
                        InfoRow(Icons.Filled.Settings, Violet2Text, "Settings", "Appearance and reminders")
                    }
                    CardDivider()
                    Row(Modifier.clickable { onNavigate(MenuDestination.Contact) }) {
                        InfoRow(
                            Icons.AutoMirrored.Filled.Message, Color(0xFF25D366),
                            "Contact us", "WhatsApp, email, Instagram",
                        )
                    }
                    CardDivider()
                    Row(Modifier.clickable { onNavigate(MenuDestination.Document(SettingsDocument.ABOUT)) }) {
                        InfoRow(Icons.Filled.People, CyanText, "About us")
                    }
                    CardDivider()
                    Row(Modifier.clickable { onNavigate(MenuDestination.Document(SettingsDocument.PRIVACY)) }) {
                        InfoRow(Icons.Filled.PrivacyTip, AmberText, "Privacy policy")
                    }
                    CardDivider()
                    Row(Modifier.clickable { onNavigate(MenuDestination.Document(SettingsDocument.TERMS)) }) {
                        InfoRow(Icons.AutoMirrored.Filled.Article, Violet2Text, "Terms of use")
                    }
                }

                GroupTitle("Support Pitchsong")
                Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                    Row(Modifier.clickable { ReviewManager.rateApp(context) }) {
                        InfoRow(
                            Icons.Filled.Star, AmberText, "Rate app",
                            subtitle = "Enjoying Pitchsong? Leave a rating", showsChevron = false,
                        )
                    }
                    CardDivider()
                    Row(Modifier.clickable { shareApp(context) }) {
                        InfoRow(
                            Icons.Filled.Share, CyanText, "Share app",
                            subtitle = "Tell other artists about Pitchsong", showsChevron = false,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun shareApp(context: android.content.Context) {
    try {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pitchsong by Blunt Entertainment")
            putExtra(Intent.EXTRA_TEXT, "${AppConfig.SHARE_MESSAGE}\n\n${AppConfig.PLAY_STORE_URL}")
        }
        context.startActivity(Intent.createChooser(send, null))
    } catch (_: ActivityNotFoundException) {
    }
}
