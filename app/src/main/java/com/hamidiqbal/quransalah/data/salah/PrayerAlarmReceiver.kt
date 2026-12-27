package com.hamidiqbal.quransalah.data.salah

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.hamidiqbal.quransalah.data.model.AdhanSoundOption

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        Log.d("PrayerAlarmReceiver", "Received action: $action")

        val isMidnight = intent.getBooleanExtra(PrayerNotificationScheduler.EXTRA_IS_MIDNIGHT, false)
        if (action == PrayerNotificationScheduler.ACTION_MIDNIGHT_REFRESH || isMidnight) {
            // Recalibrate and schedule all alarms for the new day
            PrayerNotificationScheduler.scheduleAllPrayerAlarms(context)
            return
        }

        val prayerName = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_NAME) ?: "Salah"
        val prayerTimeStr = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_TIME_STR) ?: ""
        val locationName = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_LOCATION_NAME) ?: ""
        val soundId = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_SOUND_ID) ?: AdhanSoundOption.MAKKAH_ADHAN.id
        val offsetMinutes = intent.getIntExtra(PrayerNotificationScheduler.EXTRA_OFFSET_MINUTES, 0)
        val isTest = intent.getBooleanExtra(PrayerNotificationScheduler.EXTRA_IS_TEST, false)
        val vibrateEnabled = intent.getBooleanExtra(PrayerNotificationScheduler.EXTRA_VIBRATE, true)

        val soundOption = AdhanSoundOption.fromId(soundId)

        // Show the real local notification banner and play adhan/sound
        PrayerNotificationHelper.showPrayerNotification(
            context = context,
            prayerName = prayerName,
            prayerTimeStr = prayerTimeStr,
            locationName = locationName,
            soundOption = soundOption,
            offsetMinutes = offsetMinutes,
            isTest = isTest,
            vibrateEnabled = vibrateEnabled
        )

        // Re-schedule tomorrow's occurrence of this prayer so alerts remain active perpetually
        PrayerNotificationScheduler.scheduleAllPrayerAlarms(context)
    }
}
