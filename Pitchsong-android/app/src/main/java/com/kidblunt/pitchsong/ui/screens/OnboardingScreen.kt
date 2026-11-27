package com.kidblunt.pitchsong.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.ui.components.GhostButton
import com.kidblunt.pitchsong.ui.components.PrimaryButton
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.Amber
import com.kidblunt.pitchsong.ui.theme.AuroraBackground
import com.kidblunt.pitchsong.ui.theme.CtaGradient
import com.kidblunt.pitchsong.ui.theme.Line2
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Violet
import kotlinx.coroutines.launch

private data class OnboardingCardData(
    val icon: ImageVector,
    val tint: Color,
    val title: String,
    val text: String,
)

private val onboardingCards = listOf(
    OnboardingCardData(
        icon = Icons.Filled.GraphicEq,
        tint = Magenta,
        title = "Welcome to Pitchsong",
        text = "Music promotion from Blunt Entertainment. Put your songs in front of new listeners.",
    ),
    OnboardingCardData(
        icon = Icons.Filled.Apps,
        tint = Violet,
        title = "Choose your promotion",
        text = "Spotify playlist pitching, TikTok and Instagram creators, music blogs, or a full combo.",
    ),
    OnboardingCardData(
        icon = Icons.AutoMirrored.Filled.Message,
        tint = Color(0xFF25D366),
        title = "Order on WhatsApp",
        text = "Pick a package and send your order. Our team replies with the price. Payment is arranged on WhatsApp, never inside the app.",
    ),
    OnboardingCardData(
        icon = Icons.Filled.NotificationsActive,
        tint = Amber,
        title = "Never miss a drop",
        text = "Get a reminder every Friday at 10 AM when new playlists are open for pitching. You can change this any time in Settings.",
    ),
)

/// Four swipeable cards shown only the first time the app is opened.
@Composable
@androidx.compose.foundation.ExperimentalFoundationApi
fun OnboardingScreen(vm: AppViewModel) {
    val colors = LocalThemeColors.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { onboardingCards.size })
    var isWorking by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        vm.onPermissionResult(granted)
        isWorking = false
        vm.finishOnboarding(enableReminders = granted, permissionGranted = granted)
    }

    fun requestRemindersThenFinish() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isWorking = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.refreshNotificationStatus()
            vm.finishOnboarding(enableReminders = true, permissionGranted = true)
        }
    }

    AuroraBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                val isLast = pagerState.currentPage == onboardingCards.lastIndex
                TextButton(
                    onClick = { scope.launch { pagerState.animateScrollToPage(onboardingCards.lastIndex) } },
                    enabled = !isLast,
                ) {
                    Text(
                        "Skip",
                        fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                        color = colors.muted.copy(alpha = if (isLast) 0f else 1f),
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                OnboardingPage(onboardingCards[page])
            }

            // Dots
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                onboardingCards.indices.forEach { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (selected) 26.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (selected) CtaGradient else Brush.linearGradient(listOf(Line2, Line2))),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val isLast = pagerState.currentPage == onboardingCards.lastIndex
                if (isLast) {
                    PrimaryButton(
                        text = "Turn on notifications",
                        onClick = { requestRemindersThenFinish() },
                        icon = Icons.Filled.NotificationsActive,
                        enabled = !isWorking,
                    )
                    GhostButton(text = "Not now", onClick = { vm.finishOnboarding(false, false) })
                } else {
                    PrimaryButton(
                        text = "Next",
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun OnboardingPage(card: OnboardingCardData) {
    val colors = LocalThemeColors.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .card(padding = 14.dp, highlighted = true),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Glowing icon stack
        Box(contentAlignment = Alignment.Center, modifier = Modifier.height(240.dp)) {
            Box(
                Modifier
                    .size(240.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(card.tint.copy(alpha = 0.55f), Color.Transparent),
                        ),
                    ),
            )
            Box(
                Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, card.tint.copy(alpha = 0.45f), CircleShape),
            )
            Box(
                Modifier
                    .size(118.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(colors.surface2),
                contentAlignment = Alignment.Center,
            ) {
                Icon(card.icon, contentDescription = null, tint = card.tint, modifier = Modifier.size(52.dp))
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            card.title,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 28.sp),
            color = colors.text,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))

        Text(
            card.text,
            fontFamily = Nunito, fontSize = 16.sp,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 22.dp),
        )
    }
}
