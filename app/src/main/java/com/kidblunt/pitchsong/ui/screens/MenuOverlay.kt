package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.input.pointer.pointerInput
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

    // Back from Settings, Contact or a document returns to the menu instead of closing it.
    BackHandler(enabled = destination != MenuDestination.Menu) {
        destination = MenuDestination.Menu
    }

    // The menu sits on top of the app, so it must block taps from reaching the screen below.
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        when (val dest = destination) {
            MenuDestination.Menu -> MenuRoot(
                vm = vm,
                onNavigate = { destination = it },
            )

            MenuDestination.Settings -> SolidPage {
                SettingsScreen(
                    vm = vm,
                    onClose = { destination = MenuDestination.Menu },
                    onOpenDocument = { destination = MenuDestination.Document(it) },
                    onOpenContact = { destination = MenuDestination.Contact },
                )
            }

            MenuDestination.Contact -> SolidPage {
                ContactUsScreen(
                    onClose = { destination = MenuDestination.Menu },
                )
            }

            is MenuDestination.Document -> LegalOverlay(
                title = dest.doc.title,
                updated = if (dest.doc.updated) com.kidblunt.pitchsong.data.LegalContent.updated else null,
                sections = dest.doc.sections,
                showsBrand = dest.doc == SettingsDocument.ABOUT,
                onClose = { destination = MenuDestination.Menu },
            )
        }
    }
}

/// Full-screen page with the app background, so nothing from the screen below shows through.
@Composable
private fun SolidPage(content: @Composable () -> Unit) {
    AuroraBackground {
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            content()
        }
    }
}

@Composable
private fun MenuRoot(
    vm: AppViewModel,
    onNavigate: (MenuDestination) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current

    fun openCategoryAndClose(category: PromoCategory) {
        vm.openCategory(category)
        vm.showMenu = false
    }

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
                    BrandMark(size = 54.dp)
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
                    InfoRow(
                        icon = PromoCategory.SPOTIFY.icon,
                        color = Color(0xFF1DB954),
                        title = "Spotify promotions",
                        subtitle = "Playlist pitching",
                        onClick = { openCategoryAndClose(PromoCategory.SPOTIFY) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = PromoCategory.TIKTOK.icon,
                        color = MagentaText,
                        title = "TikTok promotions",
                        subtitle = "Creators using your sound",
                        onClick = { openCategoryAndClose(PromoCategory.TIKTOK) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = PromoCategory.BLOG.icon,
                        color = Blue,
                        title = "Blog promotions",
                        subtitle = "Music blogs and websites",
                        onClick = { openCategoryAndClose(PromoCategory.BLOG) },
                    )
                }

                GroupTitle("Pitchsong")
                Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                    InfoRow(
                        icon = Icons.Filled.Settings,
                        color = Violet2Text,
                        title = "Settings",
                        subtitle = "Appearance and reminders",
                        onClick = { onNavigate(MenuDestination.Settings) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = Icons.AutoMirrored.Filled.Message,
                        color = Color(0xFF25D366),
                        title = "Contact us",
                        subtitle = "WhatsApp, email, Instagram",
                        onClick = { onNavigate(MenuDestination.Contact) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = Icons.Filled.People,
                        color = CyanText,
                        title = "About us",
                        onClick = { onNavigate(MenuDestination.Document(SettingsDocument.ABOUT)) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = Icons.Filled.PrivacyTip,
                        color = AmberText,
                        title = "Privacy policy",
                        onClick = { onNavigate(MenuDestination.Document(SettingsDocument.PRIVACY)) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = Icons.AutoMirrored.Filled.Article,
                        color = Violet2Text,
                        title = "Terms of use",
                        onClick = { onNavigate(MenuDestination.Document(SettingsDocument.TERMS)) },
                    )
                }

                GroupTitle("Support Pitchsong")
                Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                    InfoRow(
                        icon = Icons.Filled.Star,
                        color = AmberText,
                        title = "Rate app",
                        subtitle = "Enjoying Pitchsong? Leave a rating",
                        showsChevron = false,
                        onClick = { ReviewManager.rateApp(context) },
                    )
                    CardDivider()
                    InfoRow(
                        icon = Icons.Filled.Share,
                        color = CyanText,
                        title = "Share app",
                        subtitle = "Tell other artists about Pitchsong",
                        showsChevron = false,
                        onClick = { shareApp(context) },
                    )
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
