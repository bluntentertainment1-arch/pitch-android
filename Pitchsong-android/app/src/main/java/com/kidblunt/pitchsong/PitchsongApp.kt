package com.kidblunt.pitchsong

import android.app.Application
import com.kidblunt.pitchsong.data.Prefs
import com.kidblunt.pitchsong.services.ReminderManager
import com.kidblunt.pitchsong.services.Tracker

class PitchsongApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Remembers the first launch for the 3-day rating prompt.
        Prefs(this).recordInstallDateIfNeeded()
        // Notification channel must exist before any reminder is posted.
        ReminderManager.createChannel(this)
        // Firebase Analytics is started disabled via the manifest flag and
        // enabled here only if the user allows it.
        Tracker.start(this)
    }
}
