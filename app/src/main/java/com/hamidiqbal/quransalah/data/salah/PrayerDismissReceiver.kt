package com.hamidiqbal.quransalah.data.salah

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

class PrayerDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val notificationId = intent?.getIntExtra(PrayerNotificationHelper.EXTRA_NOTIFICATION_ID, -1) ?: -1
        if (notificationId != -1) {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.cancel(notificationId)
        }
        try {
            PrayerReminderManager(context).stopPreview()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
