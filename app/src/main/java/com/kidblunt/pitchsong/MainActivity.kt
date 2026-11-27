package com.kidblunt.pitchsong

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.services.ReminderManager
import com.kidblunt.pitchsong.services.ReviewManager
import com.kidblunt.pitchsong.ui.screens.HomeScreen
import com.kidblunt.pitchsong.ui.screens.MenuOverlay
import com.kidblunt.pitchsong.ui.screens.OnboardingScreen
import com.kidblunt.pitchsong.ui.screens.PackagesScreen
import com.kidblunt.pitchsong.ui.screens.RequestsScreen
import com.kidblunt.pitchsong.ui.screens.SplashScreen
import com.kidblunt.pitchsong.ui.screens.SubmitSongScreen
import com.kidblunt.pitchsong.ui.theme.AuroraBackground
import com.kidblunt.pitchsong.ui.theme.Line2
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.PitchsongTheme
import com.kidblunt.pitchsong.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        viewModel.refreshNotificationStatus()
        handleOpenSubmit(intent)

        setContent {
            PitchsongTheme(darkTheme = viewModel.isDarkMode) {
                RootScreen(viewModel)
            }
        }

        // Ask for the in-app review once, 3 days or more after install.
        lifecycleScope.launch {
            delay(4_000)
            if (viewModel.prefs.hasOnboarded && viewModel.prefs.isRatePromptDue()) {
                viewModel.prefs.markRatePromptDone()
                ReviewManager.requestInAppReview(this@MainActivity)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOpenSubmit(intent)
    }

    /// Tapping the Friday reminder opens the app on the Submit tab.
    private fun handleOpenSubmit(intent: Intent?) {
        if (intent?.getBooleanExtra(ReminderManager.EXTRA_OPEN_SUBMIT, false) == true) {
            viewModel.tab = AppTab.SUBMIT
            intent.removeExtra(ReminderManager.EXTRA_OPEN_SUBMIT)
        }
    }
}

@Composable
fun RootScreen(vm: AppViewModel) {
    val colors = LocalThemeColors.current
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }

    // Splash sits on top and fades away after ~2.4s, like the iOS launch flow.
    LaunchedEffect(Unit) {
        delay(2_400)
        showSplash = false
        if (vm.prefs.isRatePromptDue() && vm.prefs.hasOnboarded) {
            vm.prefs.markRatePromptDone()
            (context as? android.app.Activity)?.let { ReviewManager.requestInAppReview(it) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AuroraBackground {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    when (vm.tab) {
                        AppTab.HOME -> HomeScreen(
                            onMenuClick = { vm.showMenu = true },
                            onSubmitClick = { vm.tab = AppTab.SUBMIT },
                            onPackagesClick = { vm.tab = AppTab.PACKAGES },
                            onCategoryClick = { vm.openCategory(it) },
                        )

                        AppTab.PACKAGES -> PackagesScreen(
                            vm = vm,
                            onMenuClick = { vm.showMenu = true },
                        )

                        AppTab.SUBMIT -> SubmitSongScreen(
                            vm = vm,
                            onMenuClick = { vm.showMenu = true },
                        )

                        AppTab.REQUESTS -> RequestsScreen(
                            vm = vm,
                            onMenuClick = { vm.showMenu = true },
                        )
                    }
                }
                BottomBar(
                    current = vm.tab,
                    onSelect = { vm.tab = it },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 14.dp)
                        .navigationBarsPadding(),
                )
            }
        }

        // First launch only: onboarding sits above the tabs.
        androidx.compose.animation.AnimatedVisibility(
            visible = !vm.prefs.hasOnboarded && !showSplash,
            enter = fadeIn(tween(350)),
            exit = fadeOut(tween(350)),
        ) {
            OnboardingScreen(vm = vm)
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(tween(500)),
        ) {
            SplashScreen()
        }

        AnimatedVisibility(
            visible = vm.showMenu,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(250)),
        ) {
            MenuOverlay(vm = vm)
        }
    }

    // Android back button closes the menu before leaving the app.
    BackHandler(enabled = vm.showMenu) {
        vm.showMenu = false
    }
}

private data class TabItem(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector,
)

/// Floating pill bottom bar with the four main tabs, matching the iOS tab bar style.
@Composable
private fun BottomBar(
    current: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalThemeColors.current
    val items = listOf(
        TabItem(AppTab.HOME, "Home", Icons.Filled.Home),
        TabItem(AppTab.PACKAGES, "Packages", Icons.Filled.Apps),
        TabItem(AppTab.SUBMIT, "Submit", Icons.Filled.AddCircle),
        TabItem(AppTab.REQUESTS, "My Requests", Icons.AutoMirrored.Filled.ListAlt),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceDark.copy(alpha = 0.92f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Line2),
        shadowElevation = 12.dp,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
        ) {
            for (item in items) {
                val selected = item.tab == current
                val contentColor = if (selected) Magenta else colors.muted
                Surface(
                    onClick = { onSelect(item.tab) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) Magenta.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier.width(86.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 6.dp),
                    ) {
                        Icon(item.icon, contentDescription = item.label, tint = contentColor, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(
                            item.label,
                            fontFamily = Nunito,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}
