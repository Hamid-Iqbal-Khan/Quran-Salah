package com.hamidiqbal.quransalah.data.salah

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class PrayerBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            Log.d("PrayerBootReceiver", "Device rebooted or package replaced, rescheduling prayer alarms.")
            try {
                PrayerNotificationScheduler.scheduleAllPrayerAlarms(context)
            } catch (e: Exception) {
                Log.e("PrayerBootReceiver", "Error rescheduling prayer alarms on reboot", e)
            }
        }
    }
}
