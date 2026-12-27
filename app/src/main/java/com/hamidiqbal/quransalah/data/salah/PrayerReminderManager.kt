package com.hamidiqbal.quransalah.data.salah

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.hamidiqbal.quransalah.data.model.AdhanSoundOption
import com.hamidiqbal.quransalah.data.model.PrayerReminderSettings
import com.hamidiqbal.quransalah.data.model.ReminderOffset
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sin

class PrayerReminderManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("prayer_reminder_prefs", Context.MODE_PRIVATE)

    private val _reminderSettings = MutableStateFlow(loadSettings())
    val reminderSettings: StateFlow<PrayerReminderSettings> = _reminderSettings.asStateFlow()

    private val _isPlayingPreview = MutableStateFlow<AdhanSoundOption?>(null)
    val isPlayingPreview: StateFlow<AdhanSoundOption?> = _isPlayingPreview.asStateFlow()

    private var previewJob: Job? = null
    private var activeTrack: AudioTrack? = null

    private fun loadSettings(): PrayerReminderSettings {
        return PrayerReminderSettings(
            isFajrEnabled = prefs.getBoolean("fajr_enabled", true),
            isDhuhrEnabled = prefs.getBoolean("dhuhr_enabled", true),
            isAsrEnabled = prefs.getBoolean("asr_enabled", true),
            isMaghribEnabled = prefs.getBoolean("maghrib_enabled", true),
            isIshaEnabled = prefs.getBoolean("isha_enabled", true),
            isSunriseEnabled = prefs.getBoolean("sunrise_enabled", false),
            defaultSound = AdhanSoundOption.fromId(prefs.getString("default_sound", AdhanSoundOption.MAKKAH_ADHAN.id) ?: AdhanSoundOption.MAKKAH_ADHAN.id),
            fajrSound = AdhanSoundOption.fromId(prefs.getString("fajr_sound", AdhanSoundOption.MAKKAH_ADHAN.id) ?: AdhanSoundOption.MAKKAH_ADHAN.id),
            dhuhrSound = AdhanSoundOption.fromId(prefs.getString("dhuhr_sound", AdhanSoundOption.MADINAH_ADHAN.id) ?: AdhanSoundOption.MADINAH_ADHAN.id),
            asrSound = AdhanSoundOption.fromId(prefs.getString("asr_sound", AdhanSoundOption.MAKKAH_ADHAN.id) ?: AdhanSoundOption.MAKKAH_ADHAN.id),
            maghribSound = AdhanSoundOption.fromId(prefs.getString("maghrib_sound", AdhanSoundOption.MADINAH_ADHAN.id) ?: AdhanSoundOption.MADINAH_ADHAN.id),
            ishaSound = AdhanSoundOption.fromId(prefs.getString("isha_sound", AdhanSoundOption.MAKKAH_ADHAN.id) ?: AdhanSoundOption.MAKKAH_ADHAN.id),
            offset = ReminderOffset.values().find { it.minutesBefore == prefs.getInt("offset_minutes", 0) } ?: ReminderOffset.EXACT,
            preAdhanReminder = prefs.getBoolean("pre_adhan_reminder", false),
            vibrateEnabled = prefs.getBoolean("vibrate_enabled", true)
        )
    }

    private fun saveSettings(settings: PrayerReminderSettings) {
        prefs.edit()
            .putBoolean("fajr_enabled", settings.isFajrEnabled)
            .putBoolean("dhuhr_enabled", settings.isDhuhrEnabled)
            .putBoolean("asr_enabled", settings.isAsrEnabled)
            .putBoolean("maghrib_enabled", settings.isMaghribEnabled)
            .putBoolean("isha_enabled", settings.isIshaEnabled)
            .putBoolean("sunrise_enabled", settings.isSunriseEnabled)
            .putString("default_sound", settings.defaultSound.id)
            .putString("fajr_sound", settings.fajrSound.id)
            .putString("dhuhr_sound", settings.dhuhrSound.id)
            .putString("asr_sound", settings.asrSound.id)
            .putString("maghrib_sound", settings.maghribSound.id)
            .putString("isha_sound", settings.ishaSound.id)
            .putInt("offset_minutes", settings.offset.minutesBefore)
            .putBoolean("pre_adhan_reminder", settings.preAdhanReminder)
            .putBoolean("vibrate_enabled", settings.vibrateEnabled)
            .apply()
        _reminderSettings.value = settings
        try {
            PrayerNotificationScheduler.scheduleAllPrayerAlarms(context)
        } catch (e: Exception) {
            // Ignore background schedule exceptions
        }
    }

    fun togglePrayer(prayerName: String) {
        val current = _reminderSettings.value
        val updated = when (prayerName.lowercase().trim()) {
            "fajr" -> current.copy(isFajrEnabled = !current.isFajrEnabled)
            "dhuhr" -> current.copy(isDhuhrEnabled = !current.isDhuhrEnabled)
            "asr" -> current.copy(isAsrEnabled = !current.isAsrEnabled)
            "maghrib" -> current.copy(isMaghribEnabled = !current.isMaghribEnabled)
            "isha" -> current.copy(isIshaEnabled = !current.isIshaEnabled)
            "sunrise" -> current.copy(isSunriseEnabled = !current.isSunriseEnabled)
            else -> current
        }
        saveSettings(updated)
    }

    fun setPrayerSound(prayerName: String, sound: AdhanSoundOption) {
        val current = _reminderSettings.value
        val updated = when (prayerName.lowercase().trim()) {
            "fajr" -> current.copy(fajrSound = sound)
            "dhuhr" -> current.copy(dhuhrSound = sound)
            "asr" -> current.copy(asrSound = sound)
            "maghrib" -> current.copy(maghribSound = sound)
            "isha" -> current.copy(ishaSound = sound)
            "global", "all" -> current.copy(
                defaultSound = sound,
                fajrSound = sound,
                dhuhrSound = sound,
                asrSound = sound,
                maghribSound = sound,
                ishaSound = sound
            )
            else -> current.copy(defaultSound = sound)
        }
        saveSettings(updated)
    }

    fun setOffset(offset: ReminderOffset) {
        val current = _reminderSettings.value
        saveSettings(current.copy(offset = offset))
    }

    fun setVibrate(enabled: Boolean) {
        val current = _reminderSettings.value
        saveSettings(current.copy(vibrateEnabled = enabled))
    }

    fun setPreAdhanReminder(enabled: Boolean) {
        val current = _reminderSettings.value
        saveSettings(current.copy(preAdhanReminder = enabled))
    }

    /**
     * Previews the chosen sound effect.
     * Uses synthesized harmonic tones to guarantee instant, offline, zero-network audio playback.
     */
    fun playSoundPreview(sound: AdhanSoundOption, coroutineScope: CoroutineScope) {
        if (_isPlayingPreview.value == sound) {
            stopPreview()
            return
        }

        stopPreview()
        _isPlayingPreview.value = sound

        // Haptic feedback if enabled
        if (_reminderSettings.value.vibrateEnabled) {
            triggerVibration()
        }

        if (sound == AdhanSoundOption.SILENT_VIBRATE) {
            coroutineScope.launch {
                delay(1200)
                _isPlayingPreview.value = null
            }
            return
        }

        previewJob = coroutineScope.launch(Dispatchers.Default) {
            try {
                when (sound) {
                    AdhanSoundOption.MAKKAH_ADHAN -> playAdhanMelodyMakkah()
                    AdhanSoundOption.MADINAH_ADHAN -> playAdhanMelodyMadinah()
                    AdhanSoundOption.AL_AQSA_ADHAN -> playAdhanMelodyAlAqsa()
                    AdhanSoundOption.TAKBEERAT -> playTakbeeratMelody()
                    AdhanSoundOption.SOFT_CHIME -> playSoftChimeMelody()
                    AdhanSoundOption.STANDARD_NOTIFICATION -> playStandardBeepMelody()
                    AdhanSoundOption.SILENT_VIBRATE -> {}
                }
            } catch (e: Exception) {
                // Ignore cancel
            } finally {
                withContext(Dispatchers.Main) {
                    _isPlayingPreview.value = null
                }
            }
        }
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        try {
            activeTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            // Ignore
        }
        activeTrack = null
        _isPlayingPreview.value = null
    }

    private fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 180, 100, 240), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 180, 100, 240), -1))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(250)
                    }
                }
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    // Melodic synthesizers for Adhan & Chime tones
    private suspend fun playAdhanMelodyMakkah() {
        // Melodic notes representing "Allahu Akbar, Allahu Akbar" (Maqam Hijaz / Rast)
        val sampleRate = 24000
        val notes = listOf(
            293.66 to 600L, // D4
            329.63 to 500L, // E4
            349.23 to 900L, // F4
            329.63 to 600L, // E4
            293.66 to 1200L, // D4 (Al-laaa-hu Akbar)
            261.63 to 400L, // C4
            293.66 to 600L, // D4
            349.23 to 1400L  // F4 (Allahu Akbar)
        )
        playNotesSequence(notes, sampleRate)
    }

    private suspend fun playAdhanMelodyMadinah() {
        // Peaceful serene descending melody (Maqam Bayati)
        val sampleRate = 24000
        val notes = listOf(
            349.23 to 700L, // F4
            329.63 to 600L, // E4
            293.66 to 900L, // D4
            261.63 to 600L, // C4
            293.66 to 1500L // D4
        )
        playNotesSequence(notes, sampleRate)
    }

    private suspend fun playAdhanMelodyAlAqsa() {
        val sampleRate = 24000
        val notes = listOf(
            261.63 to 600L, // C4
            293.66 to 600L, // D4
            329.63 to 800L, // E4
            349.23 to 1200L // F4
        )
        playNotesSequence(notes, sampleRate)
    }

    private suspend fun playTakbeeratMelody() {
        val sampleRate = 24000
        val notes = listOf(
            293.66 to 400L,
            349.23 to 600L,
            392.00 to 500L,
            349.23 to 900L
        )
        playNotesSequence(notes, sampleRate)
    }

    private suspend fun playSoftChimeMelody() {
        val sampleRate = 24000
        val notes = listOf(
            523.25 to 300L, // C5
            659.25 to 350L, // E5
            783.99 to 500L, // G5
            1046.50 to 900L // C6
        )
        playNotesSequence(notes, sampleRate, isHarmonicChime = true)
    }

    private suspend fun playStandardBeepMelody() {
        val sampleRate = 24000
        val notes = listOf(
            880.00 to 180L,
            0.0 to 80L,
            880.00 to 240L
        )
        playNotesSequence(notes, sampleRate)
    }

    private suspend fun playNotesSequence(
        notes: List<Pair<Double, Long>>,
        sampleRate: Int,
        isHarmonicChime: Boolean = false
    ) = withContext(Dispatchers.Default) {
        val totalSamples = notes.sumOf { ((it.second * sampleRate) / 1000).toInt() }
        val buffer = ShortArray(totalSamples)
        var offset = 0

        for ((freq, durationMs) in notes) {
            if (!coroutineContext.isActive) return@withContext
            val noteSamples = ((durationMs * sampleRate) / 1000).toInt()
            if (freq <= 0.0) {
                // Pause / silence
                offset += noteSamples
                continue
            }

            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                // Attack-Decay envelope to prevent clicking
                val envelope = when {
                    i < 200 -> i / 200.0
                    i > noteSamples - 500 -> (noteSamples - i) / 500.0
                    else -> 1.0
                }

                val primary = sin(2.0 * Math.PI * freq * t)
                val overtone = if (isHarmonicChime) 0.35 * sin(2.0 * Math.PI * (freq * 2) * t) else 0.2 * sin(2.0 * Math.PI * (freq * 1.5) * t)
                val sampleValue = ((primary + overtone) * envelope * 0.75 * Short.MAX_VALUE).toInt()
                buffer[offset + i] = sampleValue.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += noteSamples
        }

        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            activeTrack = audioTrack
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()

            val durationTotalMs = notes.sumOf { it.second }
            delay(durationTotalMs + 100)
        } catch (e: Exception) {
            // Ignore playback interruption
        }
    }
}
