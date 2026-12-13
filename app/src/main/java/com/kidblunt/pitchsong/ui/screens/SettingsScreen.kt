package com.kidblunt.pitchsong.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.data.AppConfig
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.ThemeMode
import com.kidblunt.pitchsong.data.LegalContent
import com.kidblunt.pitchsong.services.ReminderManager
import com.kidblunt.pitchsong.services.ReviewManager
import com.kidblunt.pitchsong.services.Tracker
import com.kidblunt.pitchsong.ui.components.CardDivider
import com.kidblunt.pitchsong.ui.components.GroupTitle
import com.kidblunt.pitchsong.ui.components.InfoRow
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.CyanText
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Violet2Text

@Composable
fun SettingsScreen(
    vm: AppViewModel,
    onClose: () -> Unit,
    onOpenDocument: (SettingsDocument) -> Unit,
    onOpenContact: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current
    var showDeniedAlert by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.refreshNotificationStatus() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        vm.onPermissionResult(granted)
        if (granted) {
            vm.setReminders(on = true, permissionGranted = true)
        } else {
            showDeniedAlert = true
        }
    }

    fun setReminders(on: Boolean) {
        if (on) {
            if (vm.notificationsAuthorized) {
                vm.setReminders(on = true, permissionGranted = true)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                vm.refreshNotificationStatus()
                if (vm.notificationsAuthorized) {
                    vm.setReminders(on = true, permissionGranted = true)
                } else {
                    showDeniedAlert = true
                }
            }
        } else {
            vm.setReminders(on = false)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Inline navigation bar
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
        ) {
            Text(
                "Settings",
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
            ScreenHeader(kicker = "Preferences", title = "Settings")

            // Appearance
            GroupTitle("Appearance")
            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                InfoRow(
                    icon = Icons.Filled.DarkMode,
                    color = Violet2Text,
                    title = "Theme",
                    subtitle = when (vm.themeMode) {
                        ThemeMode.SYSTEM -> "Matches your phone's light or dark setting"
                        ThemeMode.LIGHT -> "Light theme is on"
                        ThemeMode.DARK -> "Dark theme is on"
                    },
                    showsChevron = false,
                )
                ThemeModePicker(
                    selected = vm.themeMode,
                    onSelect = { vm.updateThemeMode(it) },
                )
            }

            // General
            GroupTitle("General")
            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                SettingToggleRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    color = CyanText,
                    title = "Confirm before exiting",
                    subtitle = "Ask first when you press Back on the Home screen",
                    checked = vm.confirmExit,
                    onChecked = { vm.updateConfirmExit(it) },
                )
            }

            // Notifications
            GroupTitle("Notifications")
            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                SettingToggleRow(
                    icon = Icons.Filled.NotificationsActive,
                    color = AmberText,
                    title = "Friday playlist reminder",
                    subtitle = "Every Friday at 10:00 AM",
                    checked = vm.remindersActive,
                    onChecked = { setReminders(it) },
                )
            }
            Text(
                "“${ReminderManager.REMINDER_BODY}”",
                fontFamily = Nunito, fontSize = 12.sp,
                color = colors.faint,
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            // Privacy
            GroupTitle("Privacy")
            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                val analyticsEnabled = vm.prefs.analyticsEnabled
                SettingToggleRow(
                    icon = Icons.Filled.BarChart,
                    color = CyanText,
                    title = "Share usage statistics",
                    subtitle = "Anonymous app usage helps us improve Pitchsong",
                    checked = analyticsEnabled,
                    onChecked = { Tracker.setEnabled(context, it) },
                )
            }

            // About
            GroupTitle("About")
            Column(Modifier.fillMaxWidth().card(padding = 4.dp)) {
                Row(Modifier.clickable { onOpenDocument(SettingsDocument.ABOUT) }) {
                    InfoRow(Icons.Filled.People, CyanText, "About us")
                }
                CardDivider()
                Row(Modifier.clickable { onOpenDocument(SettingsDocument.PRIVACY) }) {
                    InfoRow(Icons.Filled.PrivacyTip, AmberText, "Privacy policy")
                }
                CardDivider()
                Row(Modifier.clickable { onOpenDocument(SettingsDocument.TERMS) }) {
                    InfoRow(Icons.AutoMirrored.Filled.Article, Violet2Text, "Terms of use")
                }
                CardDivider()
                Row(Modifier.clickable { onOpenContact() }) {
                    InfoRow(Icons.Outlined.MailOutline, Color(0xFF25D366), "Contact us")
                }
            }

            // Support Pitchsong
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
                CardDivider()
                Row(Modifier.clickable { sendFeedback(context) }) {
                    InfoRow(
                        Icons.Filled.Feedback, Color(0xFF25D366), "Send feedback",
                        subtitle = "Tell us what to improve", showsChevron = false,
                    )
                }
            }

            val version = try {
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                "${info.versionName} (${info.longVersionCode})"
            } catch (_: Exception) {
                "1.0 (1)"
            }
            Text(
                "Pitchsong $version\n© 2026 Blunt Entertainment",
                fontFamily = Nunito, fontSize = 11.5.sp,
                color = colors.faint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDeniedAlert) {
        AlertDialog(
            onDismissRequest = { showDeniedAlert = false },
            title = { Text("Notifications are off", fontFamily = Nunito, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Turn on notifications for Pitchsong in the Android Settings app to get the Friday reminder.",
                    fontFamily = Nunito,
                )
            },
            confirmButton = {
                Text(
                    "Open Settings",
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    color = colors.magentaText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            showDeniedAlert = false
                            try {
                                context.startActivity(
                                    Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName),
                                )
                            } catch (_: ActivityNotFoundException) {
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            },
            dismissButton = {
                Text(
                    "Cancel",
                    fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                    color = colors.muted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDeniedAlert = false }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            },
        )
    }
}

private fun sendFeedback(context: android.content.Context) {
    try {
        val mail = Intent(Intent.ACTION_SENDTO).apply {
            data = android.net.Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(Contact.EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, "Pitchsong feedback")
        }
        context.startActivity(mail)
    } catch (_: ActivityNotFoundException) {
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

/// Three-way choice: System / Light / Dark.
@Composable
private fun ThemeModePicker(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    val colors = LocalThemeColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (mode in ThemeMode.entries) {
            val isSelected = mode == selected
            val shape = RoundedCornerShape(12.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) Magenta.copy(alpha = 0.16f) else colors.surface2)
                    .border(
                        1.dp,
                        if (isSelected) Magenta else Color.Transparent,
                        shape,
                    )
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    mode.label,
                    fontFamily = Nunito,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (isSelected) colors.magentaText else colors.muted,
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    customIcon: ImageVector? = null,
) {
    val colors = LocalThemeColors.current
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InfoRow(
            icon = customIcon ?: icon,
            color = color,
            title = title,
            subtitle = subtitle,
            showsChevron = false,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Magenta,
                uncheckedTrackColor = colors.surface2,
            ),
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

/// Documents reachable from Settings.
enum class SettingsDocument(val title: String, val updated: Boolean, val sections: List<com.kidblunt.pitchsong.data.LegalSection>) {
    ABOUT("About Us", false, LegalContent.about),
    PRIVACY("Privacy Policy", true, LegalContent.privacy),
    TERMS("Terms of Use", true, LegalContent.terms),
}
