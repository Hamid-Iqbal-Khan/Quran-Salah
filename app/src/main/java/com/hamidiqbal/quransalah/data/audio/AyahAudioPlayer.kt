package com.hamidiqbal.quransalah.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class AudioPlaybackState {
    object Idle : AudioPlaybackState()
    data class Loading(val surahNumber: Int, val ayahNumber: Int) : AudioPlaybackState()
    data class Playing(
        val surahNumber: Int,
        val ayahNumber: Int,
        val progressMs: Int = 0,
        val durationMs: Int = 0
    ) : AudioPlaybackState()
    data class Paused(val surahNumber: Int, val ayahNumber: Int) : AudioPlaybackState()
    data class Error(val message: String) : AudioPlaybackState()
}

class AyahAudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val _playbackState = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var currentSurah: Int = 0
    private var currentAyah: Int = 0
    private var isLoopingAyah: Boolean = false
    private var isAutoPlayNext: Boolean = true
    private var playbackSpeed: Float = 1.0f

    var onAyahCompletedListener: ((surah: Int, nextAyah: Int) -> Unit)? = null

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        audioUrl: String,
        onNextAyah: (() -> Unit)? = null
    ) {
        try {
            // If already playing this exact Ayah, pause it
            val current = _playbackState.value
            if (current is AudioPlaybackState.Playing && current.surahNumber == surahNumber && current.ayahNumber == ayahNumber) {
                pause()
                return
            }

            // If paused on this exact Ayah, resume
            if (current is AudioPlaybackState.Paused && current.surahNumber == surahNumber && current.ayahNumber == ayahNumber) {
                resume()
                return
            }

            stop()

            currentSurah = surahNumber
            currentAyah = ayahNumber
            _playbackState.value = AudioPlaybackState.Loading(surahNumber, ayahNumber)

            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                        } catch (e: Exception) {
                            Log.w("AyahAudioPlayer", "Could not set speed", e)
                        }
                    }
                    mp.start()
                    _playbackState.value = AudioPlaybackState.Playing(
                        surahNumber = surahNumber,
                        ayahNumber = ayahNumber,
                        progressMs = 0,
                        durationMs = mp.duration
                    )
                }
                setOnCompletionListener {
                    if (isLoopingAyah) {
                        it.seekTo(0)
                        it.start()
                    } else {
                        _playbackState.value = AudioPlaybackState.Idle
                        if (isAutoPlayNext) {
                            onNextAyah?.invoke()
                            onAyahCompletedListener?.invoke(surahNumber, ayahNumber + 1)
                        }
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("AyahAudioPlayer", "Playback error: what=$what, extra=$extra")
                    _playbackState.value = AudioPlaybackState.Error("Could not play audio. Please check internet connection.")
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e("AyahAudioPlayer", "Exception in playAyah", e)
            _playbackState.value = AudioPlaybackState.Error(e.localizedMessage ?: "Audio error")
        }
    }

    fun pause() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
                _playbackState.value = AudioPlaybackState.Paused(currentSurah, currentAyah)
            }
        }
    }

    fun resume() {
        mediaPlayer?.let { player ->
            player.start()
            _playbackState.value = AudioPlaybackState.Playing(
                surahNumber = currentSurah,
                ayahNumber = currentAyah,
                progressMs = player.currentPosition,
                durationMs = player.duration
            )
        }
    }

    fun stop() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            } catch (e: Exception) {
                // ignore
            }
        }
        mediaPlayer = null
        _playbackState.value = AudioPlaybackState.Idle
    }

    fun toggleLoop() {
        isLoopingAyah = !isLoopingAyah
    }

    fun isLooping(): Boolean = isLoopingAyah

    fun toggleAutoPlayNext() {
        isAutoPlayNext = !isAutoPlayNext
    }

    fun isAutoPlay(): Boolean = isAutoPlayNext

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mediaPlayer?.let {
                try {
                    it.playbackParams = it.playbackParams.setSpeed(speed)
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }
}
