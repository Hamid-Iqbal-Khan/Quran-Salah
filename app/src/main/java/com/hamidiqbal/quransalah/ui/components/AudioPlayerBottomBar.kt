package com.hamidiqbal.quransalah.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.audio.AudioPlaybackState
import com.hamidiqbal.quransalah.data.audio.AyahAudioPlayer
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun AudioPlayerBottomBar(
    audioPlayer: AyahAudioPlayer,
    surahName: String,
    reciterName: String = "Mishary Rashid Alafasy",
    onOpenReciterSelection: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val playbackState by audioPlayer.playbackState.collectAsState()

    val isVisible = playbackState is AudioPlaybackState.Playing ||
            playbackState is AudioPlaybackState.Paused ||
            playbackState is AudioPlaybackState.Loading

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
        ) {
            val surahNum = when (val s = playbackState) {
                is AudioPlaybackState.Playing -> s.surahNumber
                is AudioPlaybackState.Paused -> s.surahNumber
                is AudioPlaybackState.Loading -> s.surahNumber
                else -> 1
            }
            val ayahNum = when (val s = playbackState) {
                is AudioPlaybackState.Playing -> s.ayahNumber
                is AudioPlaybackState.Paused -> s.ayahNumber
                is AudioPlaybackState.Loading -> s.ayahNumber
                else -> 1
            }
            val isPlaying = playbackState is AudioPlaybackState.Playing
            val isLoading = playbackState is AudioPlaybackState.Loading

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onOpenReciterSelection != null) Modifier.clip(RoundedCornerShape(12.dp)).clickable { onOpenReciterSelection() }
                            else Modifier
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CleanMinPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "$surahName • Ayah $ayahNum",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = reciterName,
                                fontSize = 11.sp,
                                color = CleanMinPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            if (onOpenReciterSelection != null) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Filled.ExpandMore,
                                    contentDescription = "Switch Reciter",
                                    tint = CleanMinPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Controls: Loop toggle, Play/Pause, Close
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Loop Ayah
                    IconButton(
                        onClick = { audioPlayer.toggleLoop() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Repeat,
                            contentDescription = "Loop",
                            tint = if (audioPlayer.isLooping()) CleanMinPrimary else CleanMinTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Play/Pause
                    IconButton(
                        onClick = {
                            if (isPlaying) audioPlayer.pause() else audioPlayer.resume()
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = CleanMinPrimary
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.PauseCircleFilled else Icons.Filled.PlayCircleFilled,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Stop / Close
                    IconButton(
                        onClick = { audioPlayer.stop() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Player",
                            tint = CleanMinTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
