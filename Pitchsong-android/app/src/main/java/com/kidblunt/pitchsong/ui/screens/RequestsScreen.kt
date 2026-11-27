package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppTab
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.PromotionCatalog
import com.kidblunt.pitchsong.data.RequestStatus
import com.kidblunt.pitchsong.data.SongRequest
import com.kidblunt.pitchsong.ui.components.GhostButton
import com.kidblunt.pitchsong.ui.components.Pill
import com.kidblunt.pitchsong.ui.components.PrimaryButton
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.CyanText
import com.kidblunt.pitchsong.ui.theme.Danger
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Violet2Text
import java.text.DateFormat
import java.util.Date

@Composable
fun RequestsScreen(
    vm: AppViewModel,
    onMenuClick: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current
    var pendingDelete by remember { mutableStateOf<SongRequest?>(null) }

    fun openWhatsApp(message: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Contact.whatsappUri(message)))
        } catch (_: ActivityNotFoundException) {
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        ScreenHeader(
            kicker = "Your promotions",
            title = "My requests",
            subtitle = "Orders you started in this app. They are saved on this device only.",
            onMenuClick = onMenuClick,
        )

        Spacer(Modifier.height(16.dp))

        if (vm.requestStore.requests.isEmpty()) {
            // Empty state
            Column(
                Modifier.fillMaxWidth().card(padding = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.Inbox, contentDescription = null, tint = colors.faint, modifier = Modifier.width(44.dp).height(44.dp))
                Text(
                    "No requests yet",
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = colors.text,
                )
                Text(
                    "Submit a song and pick a package to start your first campaign.",
                    fontFamily = Nunito, fontSize = 13.5.sp,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
                Box(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    PrimaryButton(text = "Submit a song", onClick = { vm.tab = AppTab.SUBMIT })
                }
            }
        } else {
            vm.requestStore.requests.forEach { request ->
                RequestRow(
                    request = request,
                    onResend = {
                        val pkg = PromotionCatalog.packageById(request.packageID) ?: return@RequestRow
                        openWhatsApp(
                            Contact.order(
                                artist = request.artistName,
                                song = request.songTitle,
                                link = request.songLink,
                                genre = request.genre,
                                pkg = pkg,
                            )
                        )
                    },
                    onStatus = { vm.requestStore.setStatus(it, request.id) },
                    onDelete = { pendingDelete = request },
                )
                Spacer(Modifier.height(16.dp))
            }
            Text(
                "Status is set by you. Our team confirms progress with you on WhatsApp.",
                fontFamily = Nunito, fontSize = 11.5.sp,
                color = colors.faint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(32.dp))
    }

    // Delete confirmation
    pendingDelete?.let { request ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this request?", fontFamily = Nunito, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This only removes it from this device. It doesn't cancel anything with our team.",
                    fontFamily = Nunito,
                )
            },
            confirmButton = {
                TextButtonDestructive("Delete") {
                    vm.requestStore.delete(request.id)
                    pendingDelete = null
                }
            },
            dismissButton = {
                TextButtonNeutral("Cancel") { pendingDelete = null }
            },
        )
    }
}

@Composable
private fun TextButtonDestructive(text: String, onClick: () -> Unit) {
    Text(
        text,
        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp,
        color = Danger,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun TextButtonNeutral(text: String, onClick: () -> Unit) {
    Text(
        text,
        fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
        color = LocalThemeColors.current.muted,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun RequestRow(
    request: SongRequest,
    onResend: () -> Unit,
    onStatus: (RequestStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalThemeColors.current
    var statusMenuOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().card(padding = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    request.songTitle,
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = colors.text,
                )
                Text(
                    request.artistName,
                    fontFamily = Nunito, fontSize = 13.sp,
                    color = colors.muted,
                )
            }

            // Status pill with dropdown
            Box {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(request.status.color.copy(alpha = 0.14f))
                        .clickable { statusMenuOpen = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        request.status.label,
                        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        color = request.status.color,
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = request.status.color,
                        modifier = Modifier.width(12.dp).height(12.dp),
                    )
                }
                DropdownMenu(expanded = statusMenuOpen, onDismissRequest = { statusMenuOpen = false }) {
                    RequestStatus.entries.forEach { status ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    (if (status == request.status) "✓ " else "") + status.label,
                                    fontFamily = Nunito,
                                    color = status.color,
                                )
                            },
                            onClick = {
                                onStatus(status)
                                statusMenuOpen = false
                            },
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill(text = request.categoryTitle, color = CyanText)
            Pill(text = request.genre, color = Violet2Text)
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                request.packageName,
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp,
                letterSpacing = 0.5.sp,
                color = AmberText,
            )
            Text(
                DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(request.createdAt)),
                fontFamily = Nunito, fontSize = 12.sp,
                color = colors.faint,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                GhostButton(text = "Open in WhatsApp", icon = Icons.AutoMirrored.Filled.Message, onClick = onResend)
            }
            Box(
                Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Danger.copy(alpha = 0.08f))
                    .border(1.dp, Danger.copy(alpha = 0.4f), RoundedCornerShape(13.dp))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete request", tint = Danger, modifier = Modifier.width(20.dp).height(20.dp))
            }
        }
    }
}
