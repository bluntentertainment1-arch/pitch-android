package com.kidblunt.pitchsong.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

/// Local Friday 10:00 reminder. No server, no push and no account needed.
object ReminderManager {

    const val FRIDAY_IDENTIFIER = "pitchsong.friday.reminder"
    const val CHANNEL_ID = "pitchsong_reminders"
    const val REMINDER_TITLE = "Pitchsong"
    const val REMINDER_BODY = "New Hot Playlists are Available, Submit your song for pitching"

    /// Extra used on the notification tap intent so MainActivity opens the Submit tab.
    const val EXTRA_OPEN_SUBMIT = "com.kidblunt.pitchsong.OPEN_SUBMIT"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Playlist reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "A weekly reminder when new playlists are open for pitching."
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun areNotificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /// Every Friday at 10:00 in the user's local time zone.
    fun scheduleFridayReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingShowIntent(context))
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextFridayAtTen(),
            AlarmManager.INTERVAL_DAY * 7,
            pendingShowIntent(context),
        )
    }

    fun cancelFridayReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingShowIntent(context))
    }

    private fun nextFridayAtTen(): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Calendar.FRIDAY == 6. Roll forward until we land on Friday 10:00 in the future.
        while (next.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || !next.after(now)) {
            next.add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis
    }

    private fun pendingShowIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
