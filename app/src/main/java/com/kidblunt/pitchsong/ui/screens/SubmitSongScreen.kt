package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.Genres
import com.kidblunt.pitchsong.data.LegalContent
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.data.PromoPackage
import com.kidblunt.pitchsong.data.PromotionCatalog
import com.kidblunt.pitchsong.data.SongRequest
import com.kidblunt.pitchsong.services.Tracker
import com.kidblunt.pitchsong.ui.components.GhostButton
import com.kidblunt.pitchsong.ui.components.Pill
import com.kidblunt.pitchsong.ui.components.PrimaryButton
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.Amber
import com.kidblunt.pitchsong.ui.theme.CtaGradient
import com.kidblunt.pitchsong.ui.theme.CtaText
import com.kidblunt.pitchsong.ui.theme.Danger
import com.kidblunt.pitchsong.ui.theme.Line
import com.kidblunt.pitchsong.ui.theme.Line2
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.Success
import com.kidblunt.pitchsong.ui.theme.SuccessText

private enum class Step { SONG, PACKAGE, REVIEW, DONE }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmitSongScreen(
    vm: AppViewModel,
    onMenuClick: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalThemeColors.current

    var step by remember { mutableStateOf(Step.SONG) }

    var artist by remember { mutableStateOf("") }
    var songTitle by remember { mutableStateOf("") }
    var songLink by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Afrobeats") }

    var category by remember { mutableStateOf(PromoCategory.SPOTIFY) }
    var selectedPackage by remember { mutableStateOf<PromoPackage?>(null) }

    var showErrors by remember { mutableStateOf(false) }
    var lastSentPackageName by remember { mutableStateOf("") }
    var legalDoc by remember { mutableStateOf<LegalDoc?>(null) }

    // "Order this package" from the Packages screen preselects a package.
    LaunchedEffect(vm.preselectedPackageId) {
        val id = vm.preselectedPackageId ?: return@LaunchedEffect
        val pkg = PromotionCatalog.packageById(id) ?: return@LaunchedEffect
        selectedPackage = pkg
        category = pkg.category
        vm.preselectedPackageId = null
        if (step == Step.DONE) {
            songTitle = ""
            songLink = ""
            selectedPackage = pkg
            showErrors = false
        }
        step = if (isSongValid(artist, songTitle, songLink)) Step.PACKAGE else Step.SONG
    }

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

        if (step != Step.DONE) {
            ScreenHeader(
                kicker = "New campaign",
                title = "Submit a song",
                subtitle = "Three quick steps. We'll open WhatsApp with your order ready to send.",
                onMenuClick = onMenuClick,
            )
            Spacer(Modifier.height(18.dp))
            Stepper(step)
            Spacer(Modifier.height(18.dp))
        }

        when (step) {
            Step.SONG -> {
                // Tell us about your song
                Column(
                    Modifier.fillMaxWidth().card(padding = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        "Tell us about your song",
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 20.sp),
                        color = colors.text,
                    )
                    FormField(
                        title = "Artist name",
                        value = artist,
                        placeholder = "e.g. Kai Nova",
                        onChange = { artist = it },
                        error = if (showErrors && artist.isBlank()) "Enter your artist name." else null,
                    )
                    FormField(
                        title = "Song title",
                        value = songTitle,
                        placeholder = "e.g. Glasshouse",
                        onChange = { songTitle = it },
                        error = if (showErrors && songTitle.isBlank()) "Enter the song title." else null,
                    )
                    FormField(
                        title = "Song link",
                        value = songLink,
                        placeholder = "https://open.spotify.com/track/…",
                        onChange = { songLink = it },
                        isUrl = true,
                        hint = "Paste your Spotify link (or another streaming link).",
                        error = if (showErrors && !isLinkValid(songLink)) "Enter a valid link starting with https://" else null,
                    )

                    Text(
                        "GENRE",
                        fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = colors.muted,
                    )
                    GenreChips(selected = genre, onSelect = { genre = it })
                }

                Spacer(Modifier.height(16.dp))

                PrimaryButton(
                    text = "Continue",
                    onClick = {
                        if (isSongValid(artist, songTitle, songLink)) {
                            showErrors = false
                            step = Step.PACKAGE
                        } else {
                            showErrors = true
                        }
                    },
                )
            }

            Step.PACKAGE -> {
                // Category chips
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PromoCategory.entries.forEach { c ->
                        val on = category == c
                        val chipFill = if (on) CtaGradient
                        else Brush.linearGradient(listOf(colors.surface.copy(alpha = 0.6f), colors.surface.copy(alpha = 0.6f)))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(chipFill)
                                .clickable { category = c }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text(
                                c.chipTitle,
                                fontFamily = Nunito,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (on) CtaText else colors.muted,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PromotionCatalog.packagesFor(category).forEach { pkg ->
                        val on = selectedPackage?.id == pkg.id
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .card(padding = 14.dp, highlighted = on)
                                .clickable { selectedPackage = pkg },
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                if (on) Icons.Filled.CheckCircle else Icons.Filled.Circle,
                                contentDescription = null,
                                tint = if (on) Magenta else colors.faint,
                                modifier = Modifier.width(22.dp).height(22.dp),
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        pkg.name,
                                        fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp,
                                        letterSpacing = 0.6.sp,
                                        color = colors.muted,
                                    )
                                    pkg.badge?.let { Pill(text = it, color = com.kidblunt.pitchsong.ui.theme.AmberText) }
                                }
                                Text(
                                    pkg.headline,
                                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 20.sp),
                                    color = colors.text,
                                )
                                Text(
                                    pkg.details.joinToString(" · "),
                                    fontFamily = Nunito, fontSize = 12.5.sp,
                                    color = colors.muted,
                                )
                            }
                        }
                    }
                }

                if (showErrors && selectedPackage == null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Pick a package to continue.",
                        fontFamily = Nunito, fontSize = 12.sp,
                        color = Danger,
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) { GhostButton(text = "Back", onClick = { step = Step.SONG }) }
                    Box(Modifier.weight(1f)) {
                        PrimaryButton(
                            text = "Review",
                            onClick = {
                                if (selectedPackage != null) {
                                    showErrors = false
                                    step = Step.REVIEW
                                } else {
                                    showErrors = true
                                }
                            },
                        )
                    }
                }
            }

            Step.REVIEW -> {
                val pkg = selectedPackage
                if (pkg != null) {
                    Column(Modifier.fillMaxWidth().card(padding = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "Review your order",
                            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 20.sp),
                            color = colors.text,
                        )
                        SummaryRow("Artist", artist.trim())
                        SummaryRow("Song", songTitle.trim())
                        SummaryRow("Link", songLink.trim())
                        SummaryRow("Genre", genre)

                        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                pkg.name,
                                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp,
                                letterSpacing = 0.6.sp,
                                color = colors.muted,
                            )
                            Text(
                                pkg.headline,
                                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp),
                                color = colors.text,
                            )
                            pkg.details.forEach { d ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessText,
                                        modifier = Modifier.width(14.dp).height(14.dp),
                                    )
                                    Text(
                                        d,
                                        fontFamily = Nunito, fontSize = 13.sp,
                                        color = colors.muted,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // "Nothing is charged" notice
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Amber.copy(alpha = 0.08f))
                            .border(1.dp, Amber.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = com.kidblunt.pitchsong.ui.theme.AmberText,
                            modifier = Modifier.width(16.dp).height(16.dp),
                        )
                        Text(
                            "Nothing is charged in this app. Our team replies on WhatsApp with the price and payment details.",
                            fontFamily = Nunito, fontSize = 12.5.sp,
                            color = com.kidblunt.pitchsong.ui.theme.AmberText,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Legal links
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "By sending you agree to our ",
                            fontFamily = Nunito, fontSize = 11.5.sp,
                            color = colors.faint,
                        )
                        Text(
                            "Terms",
                            fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp,
                            color = colors.magentaText,
                            modifier = Modifier.clickable { legalDoc = LegalDoc.TERMS },
                        )
                        Text(
                            " and ",
                            fontFamily = Nunito, fontSize = 11.5.sp,
                            color = colors.faint,
                        )
                        Text(
                            "Privacy Policy",
                            fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp,
                            color = colors.magentaText,
                            modifier = Modifier.clickable { legalDoc = LegalDoc.PRIVACY },
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) { GhostButton(text = "Back", onClick = { step = Step.PACKAGE }) }
                        Box(Modifier.weight(1f)) {
                            PrimaryButton(
                                text = "Send on WhatsApp",
                                icon = Icons.AutoMirrored.Filled.Send,
                                onClick = {
                                    val message = Contact.order(
                                        artist = artist.trim(),
                                        song = songTitle.trim(),
                                        link = songLink.trim(),
                                        genre = genre,
                                        pkg = pkg,
                                    )
                                    vm.requestStore.add(
                                        SongRequest(
                                            artistName = artist.trim(),
                                            songTitle = songTitle.trim(),
                                            songLink = songLink.trim(),
                                            genre = genre,
                                            packageID = pkg.id,
                                            packageName = pkg.name,
                                            categoryTitle = pkg.category.chipTitle,
                                        )
                                    )
                                    Tracker.log(
                                        "order_sent",
                                        mapOf("package_id" to pkg.id, "category" to pkg.category.rawValue),
                                    )
                                    lastSentPackageName = pkg.name
                                    openWhatsApp(message)
                                    step = Step.DONE
                                },
                            )
                        }
                    }
                } else {
                    PrimaryButton(text = "Choose a package", onClick = { step = Step.PACKAGE })
                }
            }

            Step.DONE -> {
                Column(
                    Modifier.fillMaxWidth().padding(top = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(Success.copy(alpha = 0.15f))
                                .border(2.dp, Success, CircleShape),
                        )
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessText,
                            modifier = Modifier.width(44.dp).height(44.dp),
                        )
                    }
                    Text(
                        "Order ready on WhatsApp",
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp),
                        color = colors.text,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Send the message in WhatsApp to reach our team about your $lastSentPackageName. If WhatsApp didn't open, you can send it again from My Requests.",
                        fontFamily = Nunito, fontSize = 14.sp,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryButton(text = "View my requests", onClick = { vm.tab = com.kidblunt.pitchsong.AppTab.REQUESTS })
                        GhostButton(
                            text = "Submit another song",
                            onClick = {
                                songTitle = ""
                                songLink = ""
                                selectedPackage = null
                                showErrors = false
                                step = Step.SONG
                            },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    // Terms / Privacy shown as an overlay from the review step.
    legalDoc?.let { doc ->
        LegalOverlay(
            title = doc.title,
            updated = if (doc.updated) LegalContent.updated else null,
            sections = doc.sections,
            onClose = { legalDoc = null },
        )
    }
}

private enum class LegalDoc(val title: String, val updated: Boolean, val sections: List<com.kidblunt.pitchsong.data.LegalSection>) {
    TERMS("Terms of Use", true, LegalContent.terms),
    PRIVACY("Privacy Policy", true, LegalContent.privacy),
}

private fun isLinkValid(link: String): Boolean {
    val trimmed = link.trim()
    if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
    val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
    val host = uri.host ?: return false
    return host.contains(".")
}

private fun isSongValid(artist: String, title: String, link: String): Boolean =
    artist.isNotBlank() && title.isNotBlank() && isLinkValid(link)

@Composable
private fun Stepper(step: Step) {
    val colors = LocalThemeColors.current
    val steps = listOf(Step.SONG to "SONG", Step.PACKAGE to "PACKAGE", Step.REVIEW to "SEND")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        steps.forEach { (s, label) ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (s.ordinal <= step.ordinal) CtaGradient
                            else Brush.linearGradient(listOf(colors.surface2, colors.surface2))
                        ),
                )
                Text(
                    label,
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = when {
                        s == step -> colors.text
                        s.ordinal < step.ordinal -> Magenta
                        else -> colors.faint
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun FormField(
    title: String,
    value: String,
    placeholder: String,
    onChange: (String) -> Unit,
    isUrl: Boolean = false,
    hint: String? = null,
    error: String? = null,
) {
    val colors = LocalThemeColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            title.uppercase(),
            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = colors.muted,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = {
                Text(placeholder, fontFamily = Nunito, fontSize = 15.5.sp, color = colors.faint)
            },
            isError = error != null,
            singleLine = true,
            keyboardOptions = if (isUrl) {
                androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri,
                    autoCorrectEnabled = false,
                )
            } else {
                androidx.compose.foundation.text.KeyboardOptions(autoCorrectEnabled = true)
            },
            textStyle = TextStyle(fontFamily = Nunito, fontSize = 15.5.sp, color = colors.text),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.bg.copy(alpha = 0.7f),
                unfocusedContainerColor = colors.bg.copy(alpha = 0.7f),
                focusedBorderColor = Line2,
                unfocusedBorderColor = Line2,
                errorBorderColor = Danger,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        when {
            error != null -> Text(error, fontFamily = Nunito, fontSize = 12.sp, color = Danger)
            hint != null -> Text(hint, fontFamily = Nunito, fontSize = 11.5.sp, color = colors.faint)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GenreChips(selected: String, onSelect: (String) -> Unit) {
    val colors = LocalThemeColors.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Genres.all.forEach { item ->
            val on = item == selected
            val chipFill = if (on) CtaGradient
            else Brush.linearGradient(listOf(colors.surface.copy(alpha = 0.6f), colors.surface.copy(alpha = 0.6f)))
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(chipFill)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Text(
                    item,
                    fontFamily = Nunito,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (on) CtaText else colors.muted,
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(title: String, value: String) {
    val colors = LocalThemeColors.current
    Row {
        Text(
            title,
            fontFamily = Nunito, fontSize = 13.sp,
            color = colors.faint,
            modifier = Modifier.width(60.dp),
        )
        Text(
            value,
            fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            color = colors.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}
