package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.Legal
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.ui.components.BrandHeader
import com.kidblunt.pitchsong.ui.components.GhostButton
import com.kidblunt.pitchsong.ui.components.GradientText
import com.kidblunt.pitchsong.ui.components.Kicker
import com.kidblunt.pitchsong.ui.components.PrimaryButton
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.Line
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.MagentaText
import com.kidblunt.pitchsong.ui.theme.Nunito

private data class Step(val icon: ImageVector, val title: String, val text: String)

private val steps = listOf(
    Step(Icons.Filled.MusicNote, "Submit your song", "Add your song link, genre and the package you like."),
    Step(Icons.Filled.Apps, "Pick a package", "Spotify, TikTok, Instagram, blogs or a full combo."),
    Step(Icons.AutoMirrored.Filled.Message, "Confirm on WhatsApp", "Our team sends the price and payment details. Nothing is charged in the app."),
    Step(Icons.Filled.MusicNote, "We run your campaign", "We pitch your song to playlist curators, creators and blogs. They decide what to feature."),
)

private data class Reason(val icon: ImageVector, val title: String, val text: String)

private val reasons = listOf(
    Reason(Icons.Filled.TrackChanges, "Audience-first", "We aim for genuine engagement and organic growth."),
    Reason(Icons.Filled.Bolt, "Fast campaign setup", "Setup typically takes 24–72 hours after confirmation."),
    Reason(Icons.Filled.AttachMoney, "Affordable pricing", "Budget-friendly packages for upcoming artists."),
    Reason(Icons.Filled.Public, "Global + African market", "Strong understanding of both markets."),
)

private const val proofImageUrl =
    "https://i.postimg.cc/RvXx3Qwm/3F072D0D-694E-40F2-AB9F-36001CE18EFF.jpg"

@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onPackagesClick: () -> Unit,
    onCategoryClick: (PromoCategory) -> Unit,
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        BrandHeader(onMenuClick = onMenuClick)

        // MARK: Hero
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 28.dp)
                .card(padding = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Kicker("Music promotion · Nigeria, expanding to Africa & Europe")
            Column {
                Text(
                    "Your sound,",
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 38.sp),
                    color = LocalThemeColors.current.text,
                )
                GradientText(
                    "in rotation.",
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 38.sp),
                )
            }
            Text(
                "Promotion packages that help your music reach new listeners through playlist curators, creators and music blogs. You keep your rights. They keep the choice.",
                fontFamily = Nunito, fontSize = 15.sp,
                color = LocalThemeColors.current.muted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    PrimaryButton(text = "Submit a song", onClick = onSubmitClick)
                }
                Box(Modifier.weight(1f)) {
                    GhostButton(text = "See packages", onClick = onPackagesClick)
                }
            }
        }

        // MARK: Categories
        Column(Modifier.fillMaxWidth().padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ScreenHeader(kicker = "What we do", title = "Music growth & promotion")
            PromoCategory.entries.forEach { category ->
                CategoryTile(category = category, onClick = { onCategoryClick(category) })
            }
        }

        // MARK: How it works
        Column(Modifier.fillMaxWidth().padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ScreenHeader(kicker = "How it works", title = "From link to launch")
            steps.forEachIndexed { index, step ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .card(padding = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LocalThemeColors.current.surface2),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "${index + 1}",
                            fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
                            color = AmberText,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            step.title,
                            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            color = LocalThemeColors.current.text,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            step.text,
                            fontFamily = Nunito, fontSize = 13.sp,
                            color = LocalThemeColors.current.muted,
                        )
                    }
                }
            }
        }

        // MARK: Why artists work with us
        Column(Modifier.fillMaxWidth().padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ScreenHeader(kicker = "Why artists work with us", title = "Built for upcoming artists")
            reasons.forEach { reason ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .card(padding = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(reason.icon, contentDescription = null, tint = MagentaText, modifier = Modifier.size(20.dp))
                    Text(
                        reason.title,
                        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        color = LocalThemeColors.current.text,
                    )
                    Text(
                        reason.text,
                        fontFamily = Nunito, fontSize = 13.sp,
                        color = LocalThemeColors.current.muted,
                    )
                }
            }
        }

        // MARK: Example results
        Column(Modifier.fillMaxWidth().padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ScreenHeader(kicker = "Example results", title = "A past campaign")
            Column(
                Modifier
                    .fillMaxWidth()
                    .card(padding = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SubcomposeAsyncImage(
                    model = proofImageUrl,
                    contentDescription = "Example screenshot from Spotify for Artists",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    loading = {
                        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "Screenshot unavailable offline",
                                fontFamily = Nunito, fontSize = 12.sp,
                                color = LocalThemeColors.current.faint,
                            )
                        }
                    },
                )
                Text(
                    "Example screenshot from Spotify for Artists for a past campaign. Results vary and are not guaranteed.",
                    fontFamily = Nunito, fontSize = 12.sp,
                    color = LocalThemeColors.current.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // MARK: Contact CTA
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 28.dp)
                .card(padding = 22.dp, highlighted = true),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Ready to push your music?",
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp),
                color = LocalThemeColors.current.text,
                textAlign = TextAlign.Center,
            )
            Text(
                "Let's turn your next release into visibility.",
                fontFamily = Nunito, fontSize = 14.sp,
                color = LocalThemeColors.current.muted,
            )
            PrimaryButton(
                text = "Contact us on WhatsApp",
                icon = Icons.AutoMirrored.Filled.Message,
                onClick = { openUrl(Contact.WHATSAPP_GENERAL_LINK) },
            )
        }

        // MARK: Disclaimer
        Text(
            Legal.short,
            fontFamily = Nunito, fontSize = 11.5.sp,
            color = LocalThemeColors.current.faint,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, bottom = 32.dp),
        )
    }
}

@Composable
private fun CategoryTile(category: PromoCategory, onClick: () -> Unit) {
    val colors = LocalThemeColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .card(padding = 14.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(category.gradientColors),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(category.icon, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                category.tileTitle,
                fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = colors.text,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                category.blurb,
                fontFamily = Nunito, fontSize = 12.5.sp,
                color = colors.muted,
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Choose package",
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.5.sp,
                    color = AmberText,
                )
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AmberText,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
