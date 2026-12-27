package com.hamidiqbal.quransalah.data.model

enum class AdhanSoundOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val isAdhan: Boolean,
    val audioDurationSeconds: Int = 10
) {
    MAKKAH_ADHAN(
        id = "makkah_adhan",
        title = "Adhan Makkah Al-Mukarramah",
        subtitle = "Grand resonant call from Masjid al-Haram",
        isAdhan = true,
        audioDurationSeconds = 12
    ),
    MADINAH_ADHAN(
        id = "madinah_adhan",
        title = "Adhan Madinah Al-Munawwarah",
        subtitle = "Serene and peaceful call from the Prophet's Mosque",
        isAdhan = true,
        audioDurationSeconds = 12
    ),
    AL_AQSA_ADHAN(
        id = "alaqsa_adhan",
        title = "Adhan Al-Aqsa (Jerusalem)",
        subtitle = "Historic and reverent melody from Al-Quds",
        isAdhan = true,
        audioDurationSeconds = 10
    ),
    TAKBEERAT(
        id = "takbeerat",
        title = "Takbeerat 'Allahu Akbar'",
        subtitle = "Sacred vocal takbeer proclamation",
        isAdhan = true,
        audioDurationSeconds = 6
    ),
    SOFT_CHIME(
        id = "soft_chime",
        title = "Soft Islamic Chime",
        subtitle = "Gentle harmonic chime for offices and quiet places",
        isAdhan = false,
        audioDurationSeconds = 4
    ),
    STANDARD_NOTIFICATION(
        id = "standard_beep",
        title = "System Notification Tone",
        subtitle = "Crisp subtle alert sound",
        isAdhan = false,
        audioDurationSeconds = 2
    ),
    SILENT_VIBRATE(
        id = "silent_vibrate",
        title = "Silent (Vibrate Only)",
        subtitle = "Haptic pulse feedback without audio alert",
        isAdhan = false,
        audioDurationSeconds = 1
    );

    companion object {
        fun fromId(id: String): AdhanSoundOption {
            return values().find { it.id == id } ?: MAKKAH_ADHAN
        }
    }
}

enum class ReminderOffset(
    val minutesBefore: Int,
    val label: String
) {
    EXACT(0, "At exact prayer time"),
    MIN_5(5, "5 mins before"),
    MIN_10(10, "10 mins before"),
    MIN_15(15, "15 mins before"),
    MIN_30(30, "30 mins before")
}

data class PrayerReminderSettings(
    val isFajrEnabled: Boolean = true,
    val isDhuhrEnabled: Boolean = true,
    val isAsrEnabled: Boolean = true,
    val isMaghribEnabled: Boolean = true,
    val isIshaEnabled: Boolean = true,
    val isSunriseEnabled: Boolean = false,
    val defaultSound: AdhanSoundOption = AdhanSoundOption.MAKKAH_ADHAN,
    val fajrSound: AdhanSoundOption = AdhanSoundOption.MAKKAH_ADHAN,
    val dhuhrSound: AdhanSoundOption = AdhanSoundOption.MADINAH_ADHAN,
    val asrSound: AdhanSoundOption = AdhanSoundOption.MAKKAH_ADHAN,
    val maghribSound: AdhanSoundOption = AdhanSoundOption.MADINAH_ADHAN,
    val ishaSound: AdhanSoundOption = AdhanSoundOption.MAKKAH_ADHAN,
    val offset: ReminderOffset = ReminderOffset.EXACT,
    val preAdhanReminder: Boolean = false,
    val vibrateEnabled: Boolean = true
) {
    fun isPrayerEnabled(prayerName: String): Boolean {
        return when (prayerName.lowercase().trim()) {
            "fajr" -> isFajrEnabled
            "dhuhr" -> isDhuhrEnabled
            "asr" -> isAsrEnabled
            "maghrib" -> isMaghribEnabled
            "isha" -> isIshaEnabled
            "sunrise" -> isSunriseEnabled
            else -> true
        }
    }

    fun getSoundForPrayer(prayerName: String): AdhanSoundOption {
        return when (prayerName.lowercase().trim()) {
            "fajr" -> fajrSound
            "dhuhr" -> dhuhrSound
            "asr" -> asrSound
            "maghrib" -> maghribSound
            "isha" -> ishaSound
            else -> defaultSound
        }
    }
}
