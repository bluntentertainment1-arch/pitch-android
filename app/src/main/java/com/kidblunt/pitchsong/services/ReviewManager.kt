package com.kidblunt.pitchsong.services

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.review.ReviewManagerFactory
import com.kidblunt.pitchsong.data.AppConfig

/// Google Play equivalent of the iOS review flow: the in-app review sheet once,
/// 3 days after install, and the Play listing from the "Rate app" rows.
object ReviewManager {

    /// Asks Google Play to show its in-app review sheet. Play decides whether it
    /// actually appears, so this never forces a dialog.
    fun requestInAppReview(context: Context) {
        try {
            val manager = ReviewManagerFactory.create(context)
            manager.requestReviewFlow().addOnCompleteListener { request ->
                if (request.isSuccessful) {
                    val activity = context as? android.app.Activity ?: return@addOnCompleteListener
                    manager.launchReviewFlow(activity, request.result)
                }
            }
        } catch (_: Exception) {
            // Play services unavailable (e.g. emulator) — ignore.
        }
    }

    /// The "Rate app" button: opens the Play Store listing directly.
    fun rateApp(context: Context) {
        Tracker.log("rate_app_tapped")
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_STORE_URL))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: ActivityNotFoundException) {
            // No browser / Play Store — ignore.
        }
    }
}
