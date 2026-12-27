package com.hamidiqbal.quransalah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.AdhanSoundOption
import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import com.hamidiqbal.quransalah.data.model.PrayerReminderSettings
import com.hamidiqbal.quransalah.data.model.ReminderOffset
import com.hamidiqbal.quransalah.data.model.UserLocation
import com.hamidiqbal.quransalah.data.salah.ScheduledAlarmInfo
import com.hamidiqbal.quransalah.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerReminderBottomSheet(
    prayerTimes: DailyPrayerTimes,
    reminderSettings: PrayerReminderSettings,
    playingSoundPreview: AdhanSoundOption?,
    userLocation: UserLocation = UserLocation.getDefault(),
    scheduledAlarms: List<ScheduledAlarmInfo> = emptyList(),
    onTogglePrayer: (String) -> Unit,
    onSetPrayerSound: (String, AdhanSoundOption) -> Unit,
    onSetOffset: (ReminderOffset) -> Unit,
    onSetVibrate: (Boolean) -> Unit,
    onPreviewSound: (AdhanSoundOption) -> Unit,
    onStopPreview: () -> Unit,
    onTriggerTestNotification: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Prayers, 1: Adhan Sounds
    var testFeedbackVisible by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            onStopPreview()
            onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(CleanMinBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .testTag("prayer_reminder_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = CleanMinPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Salah Prayer Reminders",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Alerts based on ${userLocation.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CleanMinTextMuted
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onStopPreview()
                        onDismiss()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = CleanMinTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Alarm Schedule Status Banner
            Surface(
                color = CleanMinPrimaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Alarm,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val nextAlarm = scheduledAlarms.firstOrNull()
                        val text = if (nextAlarm != null) {
                            "Next: ${nextAlarm.prayerName} at ${nextAlarm.formattedTime}${if (nextAlarm.isTomorrow) " (Tomorrow)" else ""}"
                        } else {
                            "Automatic local prayer alarms enabled"
                        }
                        Text(
                            text = text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CleanMinPrimary
                        )
                    }

                    Surface(
                        color = CleanMinPrimary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${scheduledAlarms.size} active",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CleanMinSurfaceVariant,
                contentColor = CleanMinPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CleanMinBorder, RoundedCornerShape(12.dp)),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CleanMinPrimary,
                        height = 3.dp
                    )
                },
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Daily Prayers",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Adhan Sounds & Tone",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                // Timing Offset Selector
                Text(
                    text = "REMINDER TIMING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinTextSecondary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ReminderOffset.values()) { offset ->
                        val isSelected = reminderSettings.offset == offset
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSetOffset(offset) },
                            label = { Text(offset.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CleanMinPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = CleanMinTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) CleanMinPrimary else CleanMinBorder
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prayer List Items
                val prayers = listOf(
                    Triple("Fajr", prayerTimes.fajr, reminderSettings.isFajrEnabled to reminderSettings.fajrSound),
                    Triple("Dhuhr", prayerTimes.dhuhr, reminderSettings.isDhuhrEnabled to reminderSettings.dhuhrSound),
                    Triple("Asr", prayerTimes.asr, reminderSettings.isAsrEnabled to reminderSettings.asrSound),
                    Triple("Maghrib", prayerTimes.maghrib, reminderSettings.isMaghribEnabled to reminderSettings.maghribSound),
                    Triple("Isha", prayerTimes.isha, reminderSettings.isIshaEnabled to reminderSettings.ishaSound)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                ) {
                    items(prayers) { (prayerName, time, soundPair) ->
                        val (isEnabled, sound) = soundPair

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isEnabled) MaterialTheme.colorScheme.surface else CleanMinSurfaceVariant.copy(alpha = 0.5f)
                            ),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.size(34.dp),
                                        shape = CircleShape,
                                        color = if (isEnabled) CleanMinPrimaryContainer else CleanMinSurfaceVariant
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                                contentDescription = null,
                                                tint = if (isEnabled) CleanMinPrimary else CleanMinTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = prayerName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (isEnabled) MaterialTheme.colorScheme.onSurface else CleanMinTextMuted
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = time,
                                                fontSize = 12.sp,
                                                color = CleanMinPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = sound.title,
                                            fontSize = 11.sp,
                                            color = CleanMinTextMuted
                                        )
                                    }
                                }

                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { onTogglePrayer(prayerName) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = CleanMinPrimary,
                                        uncheckedThumbColor = CleanMinTextMuted,
                                        uncheckedTrackColor = CleanMinBorder
                                    )
                                )
                            }
                        }
                    }

                    // Vibrate Toggle Card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Vibration,
                                        contentDescription = null,
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Vibration Alert",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                }
                                Switch(
                                    checked = reminderSettings.vibrateEnabled,
                                    onCheckedChange = { onSetVibrate(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = CleanMinPrimary,
                                        uncheckedThumbColor = CleanMinTextMuted,
                                        uncheckedTrackColor = CleanMinBorder
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                // Adhan Sounds List & Preview
                Text(
                    text = "SELECT ADHAN / NOTIFICATION SOUND",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinTextSecondary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                ) {
                    items(AdhanSoundOption.values()) { sound ->
                        val isDefault = reminderSettings.defaultSound == sound
                        val isPlaying = playingSoundPreview == sound

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isDefault) 1.5.dp else 1.dp,
                                    color = if (isDefault) CleanMinPrimary else CleanMinBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onSetPrayerSound("all", sound)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDefault) CleanMinPrimaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(34.dp),
                                        shape = CircleShape,
                                        color = if (isPlaying) CleanMinPrimary else CleanMinSurfaceVariant
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (sound.isAdhan) Icons.Filled.Mosque else Icons.Filled.VolumeUp,
                                                contentDescription = null,
                                                tint = if (isPlaying) Color.White else CleanMinPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = sound.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isDefault) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = CleanMinPrimary,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "Active",
                                                        fontSize = 9.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = sound.subtitle,
                                            fontSize = 11.sp,
                                            color = CleanMinTextMuted
                                        )
                                    }
                                }

                                // Play Preview Button
                                FilledTonalIconButton(
                                    onClick = {
                                        if (isPlaying) {
                                            onStopPreview()
                                        } else {
                                            onPreviewSound(sound)
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (isPlaying) CleanMinPrimary else CleanMinSurfaceVariant,
                                        contentColor = if (isPlaying) Color.White else CleanMinPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = "Preview Sound",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Test Real Android Notification Button
            Button(
                onClick = {
                    testFeedbackVisible = true
                    onTriggerTestNotification()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("test_reminder_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trigger Test Notification Alert",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }

            if (testFeedbackVisible) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = CleanMinPrimaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Notification posted to system tray with ${reminderSettings.defaultSound.title}",
                            fontSize = 11.sp,
                            color = CleanMinPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
