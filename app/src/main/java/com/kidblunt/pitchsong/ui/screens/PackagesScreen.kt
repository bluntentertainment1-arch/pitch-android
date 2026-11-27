package com.kidblunt.pitchsong.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidblunt.pitchsong.AppViewModel
import com.kidblunt.pitchsong.data.Contact
import com.kidblunt.pitchsong.data.Legal
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.data.PromoPackage
import com.kidblunt.pitchsong.data.PromotionCatalog
import com.kidblunt.pitchsong.ui.components.GhostButton
import com.kidblunt.pitchsong.ui.components.PrimaryButton
import com.kidblunt.pitchsong.ui.components.ScreenHeader
import com.kidblunt.pitchsong.ui.components.card
import com.kidblunt.pitchsong.ui.theme.CtaGradient
import com.kidblunt.pitchsong.ui.theme.CtaText
import com.kidblunt.pitchsong.ui.theme.Line
import com.kidblunt.pitchsong.ui.theme.Line2
import com.kidblunt.pitchsong.ui.theme.LocalThemeColors
import com.kidblunt.pitchsong.ui.theme.Nunito
import com.kidblunt.pitchsong.ui.theme.SuccessText

@Composable
fun PackagesScreen(
    vm: AppViewModel,
    onMenuClick: () -> Unit,
) {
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        ScreenHeader(
            kicker = "Promotion packages",
            title = "Pick your push.",
            subtitle = "Choose a package, then confirm the price with our team on WhatsApp. Payment is arranged there, never inside the app.",
            onMenuClick = onMenuClick,
        )

        // Category chips
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PromoCategory.entries.forEach { category ->
                val selected = vm.packagesCategory == category
                val chipFill = if (selected) CtaGradient
                    else Brush.linearGradient(
                        listOf(colors.surface.copy(alpha = 0.6f), colors.surface.copy(alpha = 0.6f)),
                    )
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(chipFill)
                        .then(
                            if (!selected) Modifier.background(colors.surface.copy(alpha = 0.6f)) else Modifier,
                        )
                        .clickable { vm.packagesCategory = category }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(category.icon, contentDescription = null, modifier = Modifier.width(16.dp).height(16.dp), tint = if (selected) CtaText else colors.muted)
                        Text(
                            category.chipTitle,
                            fontFamily = Nunito,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = if (selected) CtaText else colors.muted,
                        )
                    }
                }
            }
        }

        val category = vm.packagesCategory
        Text(
            category.pageTitle,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 18.sp),
            color = colors.text,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            category.blurb,
            fontFamily = Nunito, fontSize = 13.5.sp,
            color = colors.muted,
        )

        Spacer(Modifier.height(18.dp))

        PromotionCatalog.packagesFor(category).forEach { pkg ->
            PackageCard(
                pkg = pkg,
                onOrder = { vm.startOrder(pkg) },
                onAsk = { openUrl(Contact.whatsappUri(Contact.packageInquiry(pkg)).toString()) },
            )
            Spacer(Modifier.height(18.dp))
        }

        Text(
            Legal.short,
            fontFamily = Nunito, fontSize = 11.5.sp,
            color = colors.faint,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 32.dp),
        )
    }
}

@Composable
private fun PackageCard(
    pkg: PromoPackage,
    onOrder: () -> Unit,
    onAsk: () -> Unit,
) {
    val colors = LocalThemeColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .card(padding = 18.dp, highlighted = pkg.badge != null),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                pkg.name,
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
                letterSpacing = 0.8.sp,
                color = colors.muted,
                modifier = Modifier.weight(1f),
            )
            pkg.badge?.let { badge ->
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(CtaGradient)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        badge,
                        fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = CtaText,
                    )
                }
            }
        }

        Text(
            pkg.headline,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp),
            color = colors.text,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pkg.details.forEach { detail ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = SuccessText,
                        modifier = Modifier.width(14.dp).height(14.dp),
                    )
                    Text(
                        detail,
                        fontFamily = Nunito, fontSize = 13.5.sp,
                        color = colors.muted,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Text(
            "Results vary. Placement is up to each curator or creator.",
            fontFamily = Nunito, fontSize = 11.5.sp,
            color = colors.faint,
        )

        Spacer(Modifier.height(4.dp))

        PrimaryButton(text = "Order this package", onClick = onOrder)
        GhostButton(text = "Ask on WhatsApp", icon = Icons.AutoMirrored.Filled.Message, onClick = onAsk)
    }
}
