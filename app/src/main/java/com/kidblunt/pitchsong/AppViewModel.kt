package com.kidblunt.pitchsong

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.kidblunt.pitchsong.data.Prefs
import com.kidblunt.pitchsong.data.PromoCategory
import com.kidblunt.pitchsong.data.PromoPackage
import com.kidblunt.pitchsong.data.RequestStore
import com.kidblunt.pitchsong.services.ReminderManager
import com.kidblunt.pitchsong.services.Tracker

enum class AppTab { HOME, PACKAGES, SUBMIT, REQUESTS }

/// Central app state: tabs, menu, appearance, reminders and the order store.
class AppViewModel(app: Application) : AndroidViewModel(app) {

    val prefs = Prefs(app)
    val requestStore = RequestStore(app)

    var isDarkMode by mutableStateOf(prefs.isDarkMode)
        private set

    var tab by mutableStateOf(AppTab.HOME)
    var packagesCategory by mutableStateOf(PromoCategory.SPOTIFY)
    var showMenu by mutableStateOf(false)

    /// Set by Packages ("Order this package"), consumed by the Submit form.
    var preselectedPackageId by mutableStateOf<String?>(null)

    var remindersEnabled by mutableStateOf(prefs.remindersEnabled)
        private set

    /// Whether Android currently lets the app post notifications.
    var notificationsAuthorized by mutableStateOf(ReminderManager.areNotificationsEnabled(app))
        private set

    fun refreshNotificationStatus() {
        notificationsAuthorized = ReminderManager.areNotificationsEnabled(getApplication())
    }

    fun updateDarkMode(on: Boolean) {
        isDarkMode = on
        prefs.isDarkMode = on
    }

    /// Called when the permission dialog finishes (granted or not).
    fun onPermissionResult(granted: Boolean) {
        refreshNotificationStatus()
        if (!granted && remindersEnabled) {
            remindersEnabled = false
            prefs.remindersEnabled = false
            ReminderManager.cancelFridayReminder(getApplication())
        }
    }

    /// The switch shows "on" only when the user wants reminders AND Android allows them.
    val remindersActive: Boolean get() = remindersEnabled && notificationsAuthorized

    fun setReminders(on: Boolean, permissionGranted: Boolean = notificationsAuthorized) {
        if (on) {
            if (permissionGranted) {
                remindersEnabled = true
                prefs.remindersEnabled = true
                Tracker.log("reminders_enabled", mapOf("source" to "settings"))
                ReminderManager.scheduleFridayReminder(getApplication())
            }
        } else {
            remindersEnabled = false
            prefs.remindersEnabled = false
            ReminderManager.cancelFridayReminder(getApplication())
        }
        refreshNotificationStatus()
    }

    fun startOrder(pkg: PromoPackage) {
        Tracker.log(
            "package_selected",
            mapOf("package_id" to pkg.id, "category" to pkg.category.rawValue),
        )
        preselectedPackageId = pkg.id
        showMenu = false
        tab = AppTab.SUBMIT
    }

    fun openCategory(category: PromoCategory) {
        packagesCategory = category
        showMenu = false
        tab = AppTab.PACKAGES
    }

    fun finishOnboarding(enableReminders: Boolean, permissionGranted: Boolean) {
        if (enableReminders && permissionGranted) {
            setReminders(on = true, permissionGranted = true)
        }
        prefs.hasOnboarded = true
    }
}
```[span_1](start_span)[span_1](end_span)

### Caller Update Needed in `SettingsScreen.kt`
In `SettingsScreen.kt`, update the dark mode switch callback from `onChecked = { vm.setDarkMode(it) }` to `onChecked = { vm.updateDarkMode(it) }` so it calls the renamed method[span_2](start_span)[span_2](end_span)[span_3](start_span)[span_3](end_span).

Push both changes to GitHub and start your Codemagic build.
