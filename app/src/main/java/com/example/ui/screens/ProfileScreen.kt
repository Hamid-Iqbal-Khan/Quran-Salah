package com.example.ui.screens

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
import com.example.data.model.Mosque
import com.example.data.model.TranslationLanguage
import com.example.data.model.UserRole
import com.example.ui.components.AddEditMosqueDialog
import com.example.ui.components.AdminRejectDialog
import com.example.ui.components.FontSizeSettingsDialog
import com.example.ui.components.MosqueCard
import com.example.ui.components.PrayerReminderBottomSheet
import com.example.ui.components.ReciterSelectionBottomSheet
import com.example.ui.components.SalahCalendarSection
import com.example.ui.theme.*
import com.example.ui.viewmodel.MosqueViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.example.ui.viewmodel.SalahViewModel

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    mosqueViewModel: MosqueViewModel,
    quranViewModel: QuranViewModel,
    salahViewModel: SalahViewModel? = null,
    modifier: Modifier = Modifier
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
            // 1. User Header & Role Switcher
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(IslamicEmerald, IslamicAmber)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (currentUserRole) {
                                        UserRole.NORMAL_USER -> Icons.Filled.Person
                                        UserRole.MOSQUE_MANAGER -> Icons.Filled.Mosque
                                        UserRole.ADMIN -> Icons.Filled.AdminPanelSettings
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = userName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isFirebaseAuthenticated) {
                                        Surface(
                                            color = Color(0xFFDCFCE7),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CloudDone,
                                                    contentDescription = "Synced",
                                                    tint = Color(0xFF15803D),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "Synced",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF15803D)
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Firebase Auth Controls
                        if (isFirebaseAuthenticated) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Connected to Firebase & Firestore",
                                        fontSize = 12.sp,
                                        color = Color(0xFF166534),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                TextButton(
                                    onClick = { profileViewModel.signOut() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Sign Out", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Sign in to backup bookmarks & Quran reading progress across devices via Firestore cloud database.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { profileViewModel.signInWithGoogle() },
                                        enabled = !isSigningIn,
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        if (isSigningIn) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Google Sign-in", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { profileViewModel.signInAsGuest() },
                                        enabled = !isSigningIn,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(0.7f),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Text("Guest", fontSize = 12.sp)
                                    }
                                }
                                if (authErrorMessage != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = authErrorMessage ?: "",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Role Selector Pills
                        Text(
                            text = "ACTIVE ROLE & PERMISSIONS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = IslamicEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RolePill(
                                title = "User",
                                isSelected = currentUserRole == UserRole.NORMAL_USER,
                                onClick = { profileViewModel.setUserRole(UserRole.NORMAL_USER) },
                                modifier = Modifier.weight(1f)
                            )
                            RolePill(
                                title = "Mosque Mgr",
                                isSelected = currentUserRole == UserRole.MOSQUE_MANAGER,
                                onClick = {
                                    profileViewModel.setUserRole(UserRole.MOSQUE_MANAGER)
                                    mosqueViewModel.setManagerEmail("manager@jamamasjid.org")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            RolePill(
                                title = "Admin",
                                isSelected = currentUserRole == UserRole.ADMIN,
                                onClick = { profileViewModel.setUserRole(UserRole.ADMIN) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Salah Calendar & Daily Prayer Tracker
            item {
                SalahCalendarSection(
                    profileViewModel = profileViewModel
                )
            }

            // 2. Mosque Manager Portal (when role is MOSQUE_MANAGER)
            if (currentUserRole == UserRole.MOSQUE_MANAGER) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Mosque Management Portal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IslamicEmerald
                                )
                                Text(
                                    text = "Manage your mosque's profile & daily Salah timings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { showAddMosqueDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Mosque", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (myMosques.isEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No mosques registered under your manager account.",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { showAddMosqueDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald)
                                    ) {
                                        Text("Register Your Mosque")
                                    }
                                }
                            }
                        } else {
                            myMosques.forEach { mosque ->
                                MosqueCard(
                                    mosque = mosque,
                                    isManagerView = true,
                                    onClick = { mosqueToEdit = mosque },
                                    onEditClick = { mosqueToEdit = mosque },
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Admin Console (when role is ADMIN)
            if (currentUserRole == UserRole.ADMIN) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Admin Verification & Governance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = IslamicEmerald
                        )
                        Text(
                            text = "Approve, reject, or moderate community mosque listings",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stats counters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard(
                                title = "Total Mosques",
                                value = "$totalCount",
                                icon = Icons.Filled.Mosque,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "Pending Approvals",
                                value = "$pendingCount",
                                icon = Icons.Filled.PendingActions,
                                modifier = Modifier.weight(1f),
                                isHighlight = pendingCount > 0
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "All Mosque Submissions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        allMosquesForAdmin.forEach { mosque ->
                            AdminMosqueItem(
                                mosque = mosque,
                                onApprove = { mosqueViewModel.approveMosque(mosque.id) },
                                onReject = { mosqueToReject = mosque },
                                onToggleVisibility = { mosqueViewModel.toggleVisibility(mosque.id, !mosque.isVisible) },
                                onDelete = { mosqueViewModel.deleteMosque(mosque.id) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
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
                                    text = if (readingMode == com.example.ui.viewmodel.QuranReadingMode.MUSHAF_PAGE) "Mushaf Page View (Traditional Continuous Arabic)" else "Verse-by-Verse Cards Layout",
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
                                        com.example.data.model.QuranArabicFont.INDO_PAK -> com.example.data.model.QuranArabicFont.UTHMANI
                                        com.example.data.model.QuranArabicFont.UTHMANI -> com.example.data.model.QuranArabicFont.AMIRI
                                        com.example.data.model.QuranArabicFont.AMIRI -> com.example.data.model.QuranArabicFont.SCHEHERAZADE
                                        com.example.data.model.QuranArabicFont.SCHEHERAZADE -> com.example.data.model.QuranArabicFont.INDO_PAK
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

            // Credits for the Quran script used in the reader
            item {
                Text(
                    text = "Indo-Pak Quran text & font: \"Naskh Nastaleeq IndoPak\" by Ayman Siddiqui & R. Siddiqua " +
                        "for QuranWBW.com and Quran.com — used with gratitude as Sadaqa-e-Jaria. " +
                        "Translations: Saheeh International (English), Suhel Farooq Khan & Saifur Rahman Nadwi (Hindi), Fateh Muhammad Jalandhry (Urdu).",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = CleanMinTextMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                )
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
                mosqueViewModel.rejectMosque(mosque.id, reason)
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
