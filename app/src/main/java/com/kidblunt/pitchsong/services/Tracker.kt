package com.kidblunt.pitchsong.services

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.kidblunt.pitchsong.data.Prefs

/// Thin wrapper around Firebase Analytics.
/// - Never records artist names, song titles, links or anything typed into the order form.
/// - Does not use the advertising ID and does not track people across other apps.
/// - The user can switch it off in Settings.
object Tracker {

    private var analytics: FirebaseAnalytics? = null

    /// Call once at launch (after Firebase has been initialized by the google-services plugin).
    fun start(context: Context) {
        val prefs = Prefs(context)
        analytics = FirebaseAnalytics.getInstance(context).apply {
            setAnalyticsCollectionEnabled(prefs.analyticsEnabled)
        }
    }

    fun setEnabled(context: Context, on: Boolean) {
        Prefs(context).analyticsEnabled = on
        analytics?.setAnalyticsCollectionEnabled(on)
    }

    fun log(name: String, parameters: Map<String, String>? = null) {
        val instance = analytics ?: return
        val bundle = Bundle()
        parameters?.forEach { (key, value) -> bundle.putString(key, value) }
        instance.logEvent(name, bundle)
    }
}
