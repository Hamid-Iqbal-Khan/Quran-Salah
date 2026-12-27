package com.hamidiqbal.quransalah.data.salah

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hamidiqbal.quransalah.MainActivity
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.data.model.AdhanSoundOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object PrayerNotificationHelper {

    const val CHANNEL_ID = "prayer_reminder_channel"
    const val CHANNEL_NAME = "Prayer Times & Adhan Alerts"
    const val CHANNEL_DESCRIPTION = "Alerts and Adhan reminders for daily Salah timings"

    const val ACTION_DISMISS = "com.hamidiqbal.quransalah.data.salah.ACTION_DISMISS_NOTIFICATION"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 150, 250, 150, 400)
                setShowBadge(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun showPrayerNotification(
        context: Context,
        prayerName: String,
        prayerTimeStr: String,
        locationName: String,
        soundOption: AdhanSoundOption,
        offsetMinutes: Int = 0,
        isTest: Boolean = false,
        vibrateEnabled: Boolean = true
    ) {
        createNotificationChannel(context)

        val notificationId = when (prayerName.lowercase().trim()) {
            "fajr" -> 1001
            "sunrise" -> 1002
            "dhuhr" -> 1003
            "asr" -> 1004
            "maghrib" -> 1005
            "isha" -> 1006
            else -> 1007
        }

        // PendingIntent to launch app into Salah screen
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_DESTINATION", "SALAH")
            putExtra("PRAYER_NAME", prayerName)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // PendingIntent to dismiss/stop
        val dismissIntent = Intent(context, PrayerDismissReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 5000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isTest) {
            "🕌 Test Alert: $prayerName Prayer ($prayerTimeStr)"
        } else if (offsetMinutes > 0) {
            "🕌 $prayerName Prayer in $offsetMinutes mins ($prayerTimeStr)"
        } else {
            "🕌 Time for $prayerName Prayer ($prayerTimeStr)"
        }

        val locationSuffix = if (locationName.isNotBlank()) " in $locationName" else ""
        val content = if (offsetMinutes > 0) {
            "$prayerName starts soon at $prayerTimeStr$locationSuffix. Prepare for Salah & Wudu."
        } else {
            "Hayya 'ala-s-Salah! It is now time for $prayerName$locationSuffix. Come to prayer, come to success."
        }

        val bigText = NotificationCompat.BigTextStyle()
            .setBigContentTitle(title)
            .bigText("$content\n\n“Indeed, prayer has been decreed upon the believers a decree of specified times.” [Surah An-Nisa 4:103]\nSound: ${soundOption.title}")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(bigText)
            .setColor(0xFF059669.toInt()) // Islamic emerald green
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(R.drawable.ic_notification_prayer, "Open Salah", openPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismissPendingIntent)

        if (vibrateEnabled) {
            builder.setVibrate(longArrayOf(0, 250, 150, 250, 150, 400))
        } else {
            builder.setVibrate(longArrayOf(0))
        }

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                notificationManager.areNotificationsEnabled()
            ) {
                notificationManager.notify(notificationId, builder.build())
            }
        } catch (e: SecurityException) {
            // Android 13+ permission check safety
        }

        // Trigger Audio Playback via PrayerReminderManager synthesizer
        try {
            val reminderManager = PrayerReminderManager(context)
            val scope = CoroutineScope(Dispatchers.Default)
            scope.launch {
                reminderManager.playSoundPreview(soundOption, scope)
            }
        } catch (e: Exception) {
            // Ignore audio synthesis errors in background
        }
    }
}
