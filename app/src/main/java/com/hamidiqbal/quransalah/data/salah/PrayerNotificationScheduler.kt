package com.hamidiqbal.quransalah.data.salah

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.hamidiqbal.quransalah.data.model.AdhanSoundOption
import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import com.hamidiqbal.quransalah.data.model.PrayerReminderSettings
import com.hamidiqbal.quransalah.data.model.UserLocation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ScheduledAlarmInfo(
    val prayerName: String,
    val formattedTime: String,
    val targetTimeMillis: Long,
    val sound: AdhanSoundOption,
    val isTomorrow: Boolean
)

object PrayerNotificationScheduler {

    private const val TAG = "PrayerScheduler"

    const val ACTION_PRAYER_ALARM = "com.hamidiqbal.quransalah.data.salah.ACTION_PRAYER_ALARM"
    const val ACTION_MIDNIGHT_REFRESH = "com.hamidiqbal.quransalah.data.salah.ACTION_MIDNIGHT_REFRESH"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME_STR = "extra_prayer_time_str"
    const val EXTRA_LOCATION_NAME = "extra_location_name"
    const val EXTRA_SOUND_ID = "extra_sound_id"
    const val EXTRA_OFFSET_MINUTES = "extra_offset_minutes"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_IS_MIDNIGHT = "extra_is_midnight"

    private fun getRequestCode(prayerName: String): Int {
        return when (prayerName.lowercase().trim()) {
            "fajr" -> 2001
            "sunrise" -> 2002
            "dhuhr" -> 2003
            "asr" -> 2004
            "maghrib" -> 2005
            "isha" -> 2006
            "midnight" -> 2007
            else -> 2008
        }
    }

    /**
     * Schedules all enabled daily prayer notifications for the user's saved location.
     */
    fun scheduleAllPrayerAlarms(context: Context) {
        val locationRepo = LocationRepository(context)
        val userLocation = locationRepo.userLocation.value

        val reminderManager = PrayerReminderManager(context)
        val settings = reminderManager.reminderSettings.value

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val now = Calendar.getInstance()
        val offsetMinutes = settings.offset.minutesBefore

        val prayersToCheck = listOf(
            Triple("Fajr", settings.isFajrEnabled, settings.fajrSound),
            Triple("Sunrise", settings.isSunriseEnabled, settings.defaultSound),
            Triple("Dhuhr", settings.isDhuhrEnabled, settings.dhuhrSound),
            Triple("Asr", settings.isAsrEnabled, settings.asrSound),
            Triple("Maghrib", settings.isMaghribEnabled, settings.maghribSound),
            Triple("Isha", settings.isIshaEnabled, settings.ishaSound)
        )

        for ((prayerName, isEnabled, soundOption) in prayersToCheck) {
            val reqCode = getRequestCode(prayerName)
            if (!isEnabled) {
                cancelAlarm(context, alarmManager, reqCode)
                continue
            }

            // Calculate alarm time for today
            val todayCal = (now.clone() as Calendar)
            val prayerCalToday = PrayerTimeCalculator.getPrayerCalendarForDate(
                prayerName = prayerName,
                targetDate = todayCal,
                latitude = userLocation.latitude,
                longitude = userLocation.longitude,
                timeZoneOffsetHours = userLocation.timeZoneOffsetHours
            )

            val targetMillisToday = prayerCalToday.timeInMillis - (offsetMinutes * 60 * 1000L)
            val currentMillis = System.currentTimeMillis()

            val (scheduledMillis, targetCal, isTomorrow) = if (targetMillisToday > currentMillis + 5_000L) {
                Triple(targetMillisToday, prayerCalToday, false)
            } else {
                // Time already passed today; schedule for tomorrow
                val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val prayerCalTomorrow = PrayerTimeCalculator.getPrayerCalendarForDate(
                    prayerName = prayerName,
                    targetDate = tomorrowCal,
                    latitude = userLocation.latitude,
                    longitude = userLocation.longitude,
                    timeZoneOffsetHours = userLocation.timeZoneOffsetHours
                )
                val targetMillisTomorrow = prayerCalTomorrow.timeInMillis - (offsetMinutes * 60 * 1000L)
                Triple(targetMillisTomorrow, prayerCalTomorrow, true)
            }

            val prayerTimeFormatted = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(targetCal.time)

            scheduleSingleAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = reqCode,
                targetMillis = scheduledMillis,
                prayerName = prayerName,
                prayerTimeStr = prayerTimeFormatted,
                locationName = userLocation.cityName,
                soundOption = soundOption,
                offsetMinutes = offsetMinutes,
                vibrateEnabled = settings.vibrateEnabled
            )
        }

        // Schedule daily midnight refresh at 00:01 AM
        scheduleMidnightRefresh(context, alarmManager)
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        targetMillis: Long,
        prayerName: String,
        prayerTimeStr: String,
        locationName: String,
        soundOption: AdhanSoundOption,
        offsetMinutes: Int,
        vibrateEnabled: Boolean
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME_STR, prayerTimeStr)
            putExtra(EXTRA_LOCATION_NAME, locationName)
            putExtra(EXTRA_SOUND_ID, soundOption.id)
            putExtra(EXTRA_OFFSET_MINUTES, offsetMinutes)
            putExtra(EXTRA_VIBRATE, vibrateEnabled)
            putExtra(EXTRA_IS_TEST, false)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        targetMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        targetMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    targetMillis,
                    pendingIntent
                )
            }
            Log.d(TAG, "Scheduled alarm for $prayerName at $targetMillis")
        } catch (e: SecurityException) {
            // Fallback for permission restrictions
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetMillis,
                    pendingIntent
                )
            } catch (ex: Exception) {
                Log.e(TAG, "Failed to schedule alarm for $prayerName", ex)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm for $prayerName", e)
        }
    }

    private fun scheduleMidnightRefresh(context: Context, alarmManager: AlarmManager) {
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 2)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_MIDNIGHT_REFRESH
            putExtra(EXTRA_IS_MIDNIGHT, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            getRequestCode("midnight"),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                midnight.timeInMillis,
                pendingIntent
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule midnight refresh", e)
        }
    }

    fun cancelAllPrayerAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf("fajr", "sunrise", "dhuhr", "asr", "maghrib", "isha", "midnight").forEach {
            cancelAlarm(context, alarmManager, getRequestCode(it))
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    /**
     * Instantly shows a local test notification to verify notification permissions and layout.
     */
    fun triggerInstantTestNotification(
        context: Context,
        prayerName: String = "Fajr",
        soundOption: AdhanSoundOption = AdhanSoundOption.MAKKAH_ADHAN
    ) {
        val locationRepo = LocationRepository(context)
        val userLocation = locationRepo.userLocation.value
        val now = Calendar.getInstance()
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now.time)

        PrayerNotificationHelper.showPrayerNotification(
            context = context,
            prayerName = prayerName,
            prayerTimeStr = timeStr,
            locationName = userLocation.cityName,
            soundOption = soundOption,
            offsetMinutes = 0,
            isTest = true,
            vibrateEnabled = true
        )
    }

    /**
     * Inspects active scheduled alarms and returns list of upcoming alerts.
     */
    fun getNextScheduledAlarms(context: Context): List<ScheduledAlarmInfo> {
        val locationRepo = LocationRepository(context)
        val userLocation = locationRepo.userLocation.value
        val reminderManager = PrayerReminderManager(context)
        val settings = reminderManager.reminderSettings.value

        val now = Calendar.getInstance()
        val offsetMinutes = settings.offset.minutesBefore
        val result = mutableListOf<ScheduledAlarmInfo>()

        val prayersToCheck = listOf(
            Triple("Fajr", settings.isFajrEnabled, settings.fajrSound),
            Triple("Sunrise", settings.isSunriseEnabled, settings.defaultSound),
            Triple("Dhuhr", settings.isDhuhrEnabled, settings.dhuhrSound),
            Triple("Asr", settings.isAsrEnabled, settings.asrSound),
            Triple("Maghrib", settings.isMaghribEnabled, settings.maghribSound),
            Triple("Isha", settings.isIshaEnabled, settings.ishaSound)
        )

        for ((prayerName, isEnabled, soundOption) in prayersToCheck) {
            if (!isEnabled) continue

            val todayCal = (now.clone() as Calendar)
            val prayerCalToday = PrayerTimeCalculator.getPrayerCalendarForDate(
                prayerName = prayerName,
                targetDate = todayCal,
                latitude = userLocation.latitude,
                longitude = userLocation.longitude,
                timeZoneOffsetHours = userLocation.timeZoneOffsetHours
            )
            val targetMillisToday = prayerCalToday.timeInMillis - (offsetMinutes * 60 * 1000L)

            val (scheduledMillis, targetCal, isTomorrow) = if (targetMillisToday > System.currentTimeMillis() + 5_000L) {
                Triple(targetMillisToday, prayerCalToday, false)
            } else {
                val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val prayerCalTomorrow = PrayerTimeCalculator.getPrayerCalendarForDate(
                    prayerName = prayerName,
                    targetDate = tomorrowCal,
                    latitude = userLocation.latitude,
                    longitude = userLocation.longitude,
                    timeZoneOffsetHours = userLocation.timeZoneOffsetHours
                )
                val targetMillisTomorrow = prayerCalTomorrow.timeInMillis - (offsetMinutes * 60 * 1000L)
                Triple(targetMillisTomorrow, prayerCalTomorrow, true)
            }

            val prayerTimeFormatted = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(targetCal.time)
            result.add(
                ScheduledAlarmInfo(
                    prayerName = prayerName,
                    formattedTime = prayerTimeFormatted,
                    targetTimeMillis = scheduledMillis,
                    sound = soundOption,
                    isTomorrow = isTomorrow
                )
            )
        }

        return result.sortedBy { it.targetTimeMillis }
    }
}
