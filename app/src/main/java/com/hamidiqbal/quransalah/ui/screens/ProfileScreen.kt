package com.hamidiqbal.quransalah.ui.screens

import com.hamidiqbal.quransalah.ui.components.AdminRoleManager
import com.hamidiqbal.quransalah.ui.components.AccountCard
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.TranslationLanguage
import com.hamidiqbal.quransalah.data.model.UserRole
import com.hamidiqbal.quransalah.ui.components.AddEditMosqueDialog
import com.hamidiqbal.quransalah.ui.components.AdminRejectDialog
import com.hamidiqbal.quransalah.ui.components.FontSizeSettingsDialog
import com.hamidiqbal.quransalah.ui.components.MosqueCard
import com.hamidiqbal.quransalah.ui.components.PrayerReminderBottomSheet
import com.hamidiqbal.quransalah.ui.components.ReciterSelectionBottomSheet
import com.hamidiqbal.quransalah.ui.components.SalahCalendarSection
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.MosqueViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.QuranViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    mosqueViewModel: MosqueViewModel,
    quranViewModel: QuranViewModel,
    salahViewModel: SalahViewModel? = null,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onOpenShop: () -> Unit = {}
) {
    val currentUserRole by profileViewModel.currentUserRole.collectAsState()
    val userName by profileViewModel.userName.collectAsState()
    val userEmail by profileViewModel.userEmail.collectAsState()

    val isFirebaseAuthenticated by profileViewModel.isFirebaseAuthenticated.collectAsState()
    val isSigningIn by profileViewModel.isSigningIn.collectAsState()
    val authErrorMessage by profileViewModel.authErrorMessage.collectAsState()
    val userPhotoUrl by profileViewModel.userPhotoUrl.collectAsState()

    val selectedLanguage by quranViewModel.selectedLanguage.collectAsState()
    val selectedArabicFont by quranViewModel.selectedArabicFont.collectAsState()
    val showTranslation by quranViewModel.showTranslation.collectAsState()
    val readingMode by quranViewModel.readingMode.collectAsState()
    val selectedReciter by quranViewModel.selectedReciter.collectAsState()
    val arabicFontSize by quranViewModel.arabicFontSize.collectAsState()
    val translationFontSize by quranViewModel.translationFontSize.collectAsState()
    val showTransliteration by quranViewModel.showTransliteration.collectAsState()

    val prayerTimes = salahViewModel?.prayerTimes?.collectAsState()?.value
    val reminderSettings = salahViewModel?.reminderSettings?.collectAsState()?.value
    val playingSoundPreview = salahViewModel?.isPlayingSoundPreview?.collectAsState()?.value

    val myMosques by mosqueViewModel.myMosques.collectAsState()
    val allMosquesForAdmin by mosqueViewModel.allMosquesForAdmin.collectAsState()
    val pendingCount by mosqueViewModel.pendingMosquesCount.collectAsState()
    val totalCount by mosqueViewModel.totalMosquesCount.collectAsState()
    val statusMessage by mosqueViewModel.statusMessage.collectAsState()

    var showFontDialog by remember { mutableStateOf(false) }
    var showAddMosqueDialog by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showReminderSheet by remember { mutableStateOf(false) }
    var mosqueToEdit by remember { mutableStateOf<Mosque?>(null) }
    var mosqueToReject by remember { mutableStateOf<Mosque?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val pendingSubmissions by mosqueViewModel.pendingSubmissions.collectAsState()
    val isLoadingSubmissions by mosqueViewModel.isLoadingSubmissions.collectAsState()

    // Admins see the mosques waiting for review as soon as they open Profile
    LaunchedEffect(currentUserRole) {
        if (currentUserRole == UserRole.ADMIN) mosqueViewModel.loadPendingSubmissions()
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            mosqueViewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("profile_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title row with a way back to Home (Profile is opened from Home's top-right)
            if (onBack != null) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text("Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 1. Account: sign in (Google / phone) or signed-in account with its role
            item {
                AccountCard(profileViewModel = profileViewModel)
            }


            // 2. Salah Calendar & Daily Prayer Tracker
            item {
                SalahCalendarSection(
                    profileViewModel = profileViewModel
                )
            }

            // 3. Admin Console (when role is ADMIN)
            if (currentUserRole == UserRole.ADMIN) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AdminToolsCard(
                            pendingMosques = pendingSubmissions.size,
                            onOpenShop = onOpenShop
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        com.hamidiqbal.quransalah.ui.components.CustomersCard(profileViewModel = profileViewModel)

                        Spacer(modifier = Modifier.height(16.dp))

                        AdminRoleManager(profileViewModel = profileViewModel)

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Mosques to review",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IslamicEmerald
                                )
                                Text(
                                    text = "Mosques and prayer times added by users. Approve to show them to everyone nearby.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { mosqueViewModel.loadPendingSubmissions() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = IslamicEmerald)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        when {
                            isLoadingSubmissions -> Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(color = IslamicEmerald) }
                            pendingSubmissions.isEmpty() -> Text(
                                text = "Nothing to review right now. ✅",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                            else -> pendingSubmissions.forEach { mosque ->
                                MosqueSubmissionCard(
                                    mosque = mosque,
                                    onApprove = {
                                        mosqueViewModel.reviewSubmission(mosque, approve = true) { ok ->
                                            if (ok) salahViewModel?.refreshCommunityMosques(force = true)
                                        }
                                    },
                                    onReject = { mosqueToReject = mosque }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }

            // 4. Quran Reading Preferences & Text Sizing
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Quran Reading Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = IslamicEmerald
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Translation Display Mode Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Show Quran Translations", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = if (showTranslation) "Display translations below each verse" else "Arabic text only (Pure Quran recitation for full page)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = showTranslation,
                                onCheckedChange = { quranViewModel.setShowTranslation(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = CleanMinPrimary
                                )
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Reading View Mode (Verse-by-Verse vs Mushaf Full Page)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Reading View Layout", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = if (readingMode == com.hamidiqbal.quransalah.ui.viewmodel.QuranReadingMode.MUSHAF_PAGE) "Mushaf Page View (Traditional Continuous Arabic)" else "Verse-by-Verse Cards Layout",
                                    fontSize = 12.sp,
                                    color = CleanMinPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = { quranViewModel.toggleReadingMode() },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimaryContainer),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Switch Layout", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Translation Language
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Default Translation", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = when (selectedLanguage) {
                                        TranslationLanguage.ENGLISH -> "English (Saheeh)"
                                        TranslationLanguage.HINDI -> "हिंदी (Hindi)"
                                        TranslationLanguage.URDU -> "اردو (Urdu)"
                                        TranslationLanguage.ALL_THREE -> "All 3 Languages"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = {
                                    val next = when (selectedLanguage) {
                                        TranslationLanguage.ENGLISH -> TranslationLanguage.HINDI
                                        TranslationLanguage.HINDI -> TranslationLanguage.URDU
                                        TranslationLanguage.URDU -> TranslationLanguage.ALL_THREE
                                        TranslationLanguage.ALL_THREE -> TranslationLanguage.ENGLISH
                                    }
                                    quranViewModel.setLanguage(next)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary.copy(alpha = 0.15f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Change", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Arabic Calligraphy Script (4 Fonts)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Arabic Font Style (4 Scripts)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "${selectedArabicFont.displayName} • ${selectedArabicFont.subTitle}",
                                    fontSize = 12.sp,
                                    color = CleanMinPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    val nextFont = when (selectedArabicFont) {
                                        com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK -> com.hamidiqbal.quransalah.data.model.QuranArabicFont.UTHMANI
                                        com.hamidiqbal.quransalah.data.model.QuranArabicFont.UTHMANI -> com.hamidiqbal.quransalah.data.model.QuranArabicFont.AMIRI
                                        com.hamidiqbal.quransalah.data.model.QuranArabicFont.AMIRI -> com.hamidiqbal.quransalah.data.model.QuranArabicFont.SCHEHERAZADE
                                        com.hamidiqbal.quransalah.data.model.QuranArabicFont.SCHEHERAZADE -> com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK
                                    }
                                    quranViewModel.setArabicFont(nextFont)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimaryContainer),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Switch", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Font Sizing Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Text & Font Sizing", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "Arabic: ${arabicFontSize.toInt()}sp • Translation: ${translationFontSize.toInt()}sp",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { showFontDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald.copy(alpha = 0.15f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Adjust Size", color = IslamicEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Preferred Reciter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Audio Reciter (Qari)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "${selectedReciter.name} (${selectedReciter.style})",
                                    fontSize = 12.sp,
                                    color = CleanMinPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = { showReciterSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimaryContainer),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Select Qari", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Daily Salah & Adhan Reminders (when salahViewModel is available)
            if (salahViewModel != null && reminderSettings != null && prayerTimes != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Daily Prayer Reminders",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanMinPrimary
                                    )
                                    Text(
                                        text = "${reminderSettings.defaultSound.title} • ${reminderSettings.offset.label}",
                                        fontSize = 12.sp,
                                        color = CleanMinTextSecondary
                                    )
                                }

                                Button(
                                    onClick = { showReminderSheet = true },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimaryContainer),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Configure", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // About this app (Sources & Credits live inside it)
            item {
                var showAbout by remember { mutableStateOf(false) }
                TextButton(
                    onClick = { showAbout = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = CleanMinTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("About this app", fontSize = 13.sp, color = CleanMinTextMuted)
                }
                if (showAbout) {
                    AboutAppDialog(onDismiss = { showAbout = false })
                }
            }
        }
    }

    if (showReciterSheet) {
        ReciterSelectionBottomSheet(
            selectedReciter = selectedReciter,
            availableReciters = quranViewModel.availableReciters,
            onSelectReciter = { quranViewModel.setReciter(it) },
            onDismiss = { showReciterSheet = false }
        )
    }

    if (showReminderSheet && salahViewModel != null && prayerTimes != null && reminderSettings != null) {
        PrayerReminderBottomSheet(
            prayerTimes = prayerTimes,
            reminderSettings = reminderSettings,
            playingSoundPreview = playingSoundPreview,
            onTogglePrayer = { salahViewModel.togglePrayerReminder(it) },
            onSetPrayerSound = { prayer, sound -> salahViewModel.setPrayerSound(prayer, sound) },
            onSetOffset = { salahViewModel.setReminderOffset(it) },
            onSetVibrate = { salahViewModel.setVibrate(it) },
            onPreviewSound = { salahViewModel.previewSound(it) },
            onStopPreview = { salahViewModel.stopSoundPreview() },
            onDismiss = { showReminderSheet = false }
        )
    }

    if (showFontDialog) {
        FontSizeSettingsDialog(
            arabicSize = arabicFontSize,
            translationSize = translationFontSize,
            showTransliteration = showTransliteration,
            showTranslation = showTranslation,
            selectedArabicFont = selectedArabicFont,
            onArabicChange = { quranViewModel.setArabicFontSize(it) },
            onTranslationChange = { quranViewModel.setTranslationFontSize(it) },
            onArabicFontChange = { quranViewModel.setArabicFont(it) },
            onToggleTransliteration = { quranViewModel.toggleTransliteration() },
            onToggleTranslation = { quranViewModel.toggleTranslation() },
            onDismiss = { showFontDialog = false }
        )
    }

    if (showAddMosqueDialog) {
        AddEditMosqueDialog(
            managerEmail = "manager@jamamasjid.org",
            onDismiss = { showAddMosqueDialog = false },
            onSave = { newMosque ->
                mosqueViewModel.submitNewMosque(newMosque) {
                    showAddMosqueDialog = false
                }
            }
        )
    }

    mosqueToEdit?.let { existing ->
        AddEditMosqueDialog(
            existingMosque = existing,
            managerEmail = "manager@jamamasjid.org",
            onDismiss = { mosqueToEdit = null },
            onSave = { updated ->
                mosqueViewModel.updateMosqueTimings(updated) {
                    mosqueToEdit = null
                }
            }
        )
    }

    mosqueToReject?.let { mosque ->
        AdminRejectDialog(
            mosqueName = mosque.name,
            onDismiss = { mosqueToReject = null },
            onConfirmReject = { reason ->
                if (mosque.remoteId.isNotBlank()) {
                    mosqueViewModel.reviewSubmission(mosque, approve = false, reason = reason)
                } else {
                    mosqueViewModel.rejectMosque(mosque.id, reason)
                }
                mosqueToReject = null
            }
        )
    }
}

@Composable
private fun RolePill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .border(
                1.dp,
                if (isSelected) CleanMinPrimary else CleanMinBorder,
                RoundedCornerShape(50)
            ),
        color = if (isSelected) CleanMinPrimary else CleanMinSurfaceVariant,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else CleanMinTextSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    isHighlight: Boolean = false
) {
    Card(
        modifier = modifier
            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlight) CleanMinPrimaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CleanMinPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = title, fontSize = 11.sp, color = CleanMinTextMuted)
            }
        }
    }
}

@Composable
private fun AdminMosqueItem(
    mosque: Mosque,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = mosque.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = mosque.address, fontSize = 11.sp, color = CleanMinTextMuted)
                }

                // Status Badge
                Surface(
                    color = when (mosque.status.name) {
                        "APPROVED" -> Color(0xFFDCFCE7)
                        "REJECTED" -> Color(0xFFFEE2E2)
                        else -> Color(0xFFFEF3C7)
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = mosque.status.name,
                        color = when (mosque.status.name) {
                            "APPROVED" -> Color(0xFF15803D)
                            "REJECTED" -> Color(0xFFB91C1C)
                            else -> Color(0xFFB45309)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timings preview
            Text(
                text = "Fajr: ${mosque.fajrTime} • Dhuhr: ${mosque.dhuhrTime} • Asr: ${mosque.asrTime} • Maghrib: ${mosque.maghribTime} • Isha: ${mosque.ishaTime}",
                fontSize = 11.sp,
                color = CleanMinTextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Admin Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (mosque.status.name != "APPROVED") {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (mosque.status.name != "REJECTED") {
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedButton(
                    onClick = onToggleVisibility,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (mosque.isVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (mosque.isVisible) "Hide" else "Show", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}


/** Admin review card for a user-submitted mosque: location, times, who sent it, approve/reject. */
@Composable
private fun MosqueSubmissionCard(
    mosque: Mosque,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val mapsLink = "https://maps.google.com/?q=${mosque.latitude},${mosque.longitude}"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(mosque.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            if (mosque.address.isNotBlank()) {
                Text(mosque.address, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = IslamicEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = String.format(java.util.Locale.US, "%.5f, %.5f", mosque.latitude, mosque.longitude),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(mapsLink))
                        )
                    }
                }) { Text("View on map", fontSize = 12.sp) }
            }
            val times = listOf(
                "Fajr" to mosque.fajrTime, "Dhuhr" to mosque.dhuhrTime, "Asr" to mosque.asrTime,
                "Maghrib" to mosque.maghribTime, "Isha" to mosque.ishaTime, "Jumu'ah" to mosque.jumuahTime1
            ).filter { it.second.isNotBlank() }
            Text(
                text = if (times.isEmpty()) "No jamaat times entered (location only)"
                else times.joinToString("  •  ") { "${it.first} ${it.second}" },
                fontSize = 12.sp,
                color = if (times.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else IslamicEmerald,
                fontWeight = FontWeight.SemiBold
            )
            val facilities = listOfNotNull(
                "Women's area".takeIf { mosque.hasWomenPrayerArea },
                "Parking".takeIf { mosque.hasParking },
                "Wheelchair access".takeIf { mosque.hasWheelchairAccess }
            )
            if (facilities.isNotEmpty()) {
                Text(facilities.joinToString(" • "), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val by = listOf(mosque.managerName, mosque.managerEmail).filter { it.isNotBlank() }.joinToString(" · ")
            if (by.isNotBlank()) {
                Text("Added by $by", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Reject", color = Color(0xFFDC2626)) }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald)
                ) { Text("Approve") }
            }
        }
    }
}


/** Shown only to Admins (role read from the database after sign-in). */
@Composable
private fun AdminToolsCard(pendingMosques: Int, onOpenShop: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color(0xFF1D4ED8))
                Spacer(Modifier.width(8.dp))
                Text("Admin tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
            }
            Spacer(Modifier.height(10.dp))
            if (com.hamidiqbal.quransalah.AppFeatures.SHOP_ENABLED) {
                AdminToolRow(Icons.Filled.Storefront, "Shop products & stores", "Add items with price, photos, video & store link; edit, hide or delete", onOpenShop)
                AdminToolRow(Icons.Filled.ReceiptLong, "Orders", "Open Shop → 🧾 to see new orders, call customers and update status", onOpenShop)
            }
            AdminToolRow(
                Icons.Filled.Mosque,
                "Mosques to review",
                if (pendingMosques > 0) "$pendingMosques waiting — see the list below" else "Nothing waiting right now",
                null
            )
            AdminToolRow(Icons.Filled.Groups, "Customers", "Everyone who signed up, with phone and city — below", null)
            AdminToolRow(Icons.Filled.ManageAccounts, "Manage roles", "Make another user an Admin — below", null)
        }
    }
}

@Composable
private fun AdminToolRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: (() -> Unit)?) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(Color.White, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onClick != null) Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFF1D4ED8))
        }
    }
}
