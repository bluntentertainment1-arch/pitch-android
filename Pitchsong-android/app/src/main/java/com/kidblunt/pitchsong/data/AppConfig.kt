package com.kidblunt.pitchsong.data

import android.content.Context
import android.content.SharedPreferences

/// Keys for everything the app remembers on the device.
object StorageKey {
    const val DARK_MODE = "pitchsong.darkMode"
    const val HAS_ONBOARDED = "pitchsong.hasOnboarded"
    const val INSTALL_DATE = "pitchsong.installDate"
    const val REMINDERS_ENABLED = "pitchsong.remindersEnabled"
    const val RATE_PROMPT_DONE = "pitchsong.ratePromptDone"
    const val ANALYTICS_ENABLED = "pitchsong.analyticsEnabled"
}

object AppConfig {

    /// Google Play listing for this app. Used by "Rate app" and "Share app".
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.kidblunt.pitchsong"

    /// Days after install before the app asks for an in-app review.
    const val RATE_PROMPT_AFTER_DAYS = 3L

    const val SHARE_MESSAGE =
        "Check out Pitchsong by Blunt Entertainment. Promote your music with Spotify, TikTok, Instagram and blog campaigns."
}

/// Small typed wrapper around SharedPreferences used across the app.
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("pitchsong.prefs", Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = sp.getBoolean(StorageKey.DARK_MODE, true)
        set(value) = sp.edit().putBoolean(StorageKey.DARK_MODE, value).apply()

    var hasOnboarded: Boolean
        get() = sp.getBoolean(StorageKey.HAS_ONBOARDED, false)
        set(value) = sp.edit().putBoolean(StorageKey.HAS_ONBOARDED, value).apply()

    var remindersEnabled: Boolean
        get() = sp.getBoolean(StorageKey.REMINDERS_ENABLED, false)
        set(value) = sp.edit().putBoolean(StorageKey.REMINDERS_ENABLED, value).apply()

    var analyticsEnabled: Boolean
        get() = sp.getBoolean(StorageKey.ANALYTICS_ENABLED, true)
        set(value) = sp.edit().putBoolean(StorageKey.ANALYTICS_ENABLED, value).apply()

    /// Remembers the first time the app was opened (used for the 3-day rating prompt).
    fun recordInstallDateIfNeeded() {
        if (!sp.contains(StorageKey.INSTALL_DATE)) {
            sp.edit().putLong(StorageKey.INSTALL_DATE, System.currentTimeMillis()).apply()
        }
    }

    /// True once, at least 3 days after install, until the prompt has been shown.
    fun isRatePromptDue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (sp.getBoolean(StorageKey.RATE_PROMPT_DONE, false)) return false
        val install = sp.getLong(StorageKey.INSTALL_DATE, 0L)
        if (install <= 0L) return false
        val elapsed = nowMillis - install
        return elapsed >= AppConfig.RATE_PROMPT_AFTER_DAYS * 86_400_000L
    }

    fun markRatePromptDone() {
        sp.edit().putBoolean(StorageKey.RATE_PROMPT_DONE, true).apply()
    }
}
