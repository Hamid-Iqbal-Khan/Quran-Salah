package com.hamidiqbal.quransalah.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.data.local.LastReadEntity
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.SurahInfo
import com.hamidiqbal.quransalah.ui.components.*
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.HadithViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.QuranViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel

@Composable
fun HomeScreen(
    quranViewModel: QuranViewModel,
    salahViewModel: SalahViewModel,
    hadithViewModel: HadithViewModel? = null,
    onNavigateToQuran: () -> Unit,
    onNavigateToSalah: () -> Unit,
    onNavigateToQibla: () -> Unit = {},
    onNavigateToHadith: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    /** First letter of the signed-in user's name, or null when signed out. */
    profileInitial: String? = null,
    onNavigateToBookmarks: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prayerTimes by salahViewModel.displayPrayerTimes.collectAsState()
    val lastRead by quranViewModel.lastRead.collectAsState()
    val lastSeen by quranViewModel.lastSeen.collectAsState()
    val nearbyMosques by salahViewModel.nearbyMosques.collectAsState()
    val defaultMosque by salahViewModel.defaultMosque.collectAsState()
    val defaultMosqueId by salahViewModel.defaultMosqueId.collectAsState()
    val userLocation by salahViewModel.userLocation.collectAsState()
    val isDetectingLocation by salahViewModel.isDetectingLocation.collectAsState()
    val isFetchingLocalMosques by salahViewModel.isFetchingLocalMosques.collectAsState()
    val locationMessage by salahViewModel.locationMessage.collectAsState()

    var showNearbyMosquesSheet by remember { mutableStateOf(false) }
    var showAddMosqueDialog by remember { mutableStateOf(false) }
    var addMosquePrefill by remember { mutableStateOf<com.hamidiqbal.quransalah.data.model.Mosque?>(null) }
    var showMosqueSearch by remember { mutableStateOf(false) }
    var showSelectDefaultMosqueDialog by remember { mutableStateOf(false) }
    var showLocationSelectionDialog by remember { mutableStateOf(false) }
    var selectedMosqueForDialog by remember { mutableStateOf<Mosque?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle, elegant Islamic geometric pattern background overlay
        IslamicGeometricBackground(
            modifier = Modifier.fillMaxSize(),
            patternColor = CleanMinPrimary,
            alpha = 0.038f,
            cellSizeDp = 76f
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .testTag("home_screen"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // 1. Header Greeting & Bookmark Shortcut
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "السَّلَامُ عَلَيْكُمْ",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Islamic Quran & Salah Companion",
                            fontSize = 13.sp,
                            color = CleanMinTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mosque search: app list first, then online around the user
                        IconButton(
                            onClick = { showMosqueSearch = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CleanMinSurfaceVariant)
                                .border(1.dp, CleanMinBorder, CircleShape)
                                .testTag("home_mosque_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search mosque",
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Holy Kaaba Icon Button: opens Qibla Direction Compass
                        IconButton(
                            onClick = onNavigateToQibla,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CleanMinSurfaceVariant)
                                .border(1.dp, CleanMinBorder, CircleShape)
                                .testTag("home_kaaba_qibla_button")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_kaaba_icon),
                                contentDescription = "Qibla Direction (Holy Kaaba)",
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Profile (moved here from the bottom bar)
                        IconButton(
                            onClick = onNavigateToProfile,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (profileInitial != null) CleanMinPrimary else CleanMinSurfaceVariant)
                                .border(1.dp, CleanMinBorder, CircleShape)
                                .testTag("home_profile_button")
                        ) {
                            if (profileInitial != null) {
                                Text(profileInitial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = CleanMinPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isFetchingLocalMosques) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = CleanMinPrimaryContainer.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 2.dp,
                                color = CleanMinPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Auto-detecting local mosques near ${userLocation.cityName}...",
                                fontSize = 11.5.sp,
                                color = CleanMinPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                    }
                }

                // Merged Hero Card for Prayer Times & Mosque Information
                DefaultMosqueCard(
                    defaultMosque = defaultMosque,
                    userLocation = userLocation,
                    nearbyMosquesCount = nearbyMosques.size,
                    prayerTimes = prayerTimes,
                    showPrayerTimes = true,
                    onPrayerBannerClick = onNavigateToSalah,
                    onDirectionsClick = { mosque ->
                        salahViewModel.openMapsDirections(context, mosque)
                    },
                    onViewNearbyClick = {
                        showSelectDefaultMosqueDialog = true
                    },
                    onLocationClick = {
                        showLocationSelectionDialog = true
                    },
                    onQiblaClick = onNavigateToQibla
                )
            }
        }

        // 2. Continue Reading Card (Immediate Quran access)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Continue Reading",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                // "Last Seen" marker wins; otherwise fall back to the auto-saved reading position
                val resumeSurah = lastSeen?.surahNumber ?: lastRead?.surahNumber ?: 1
                val resumeAyah = lastSeen?.ayahNumber ?: lastRead?.ayahNumber ?: 1
                val resumeInfo = quranViewModel.surahs.find { it.number == resumeSurah }
                ContinueReadingCard(
                    label = if (lastSeen != null) "LAST SEEN" else "LAST READ POSITION",
                    title = resumeInfo?.nameEnglish ?: "Al-Fatihah",
                    titleArabic = resumeInfo?.nameArabic ?: "الفاتحة",
                    subtitle = "Surah $resumeSurah • Ayah $resumeAyah",
                    onContinue = { onOpenSurah(resumeSurah, resumeAyah) }
                )
            }
        }

        // Geometric Divider between Reading and Tasbih
        item {
            IslamicGeometricDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                color = CleanMinPrimary,
                alpha = 0.25f
            )
        }

        // 3. Interactive Dhikr & Tasbih Counter Card (Tap beads with live radial canvas)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InteractiveTasbihCounterCard()
            }
        }

        // Geometric Divider before Ayah of the Day
        item {
            IslamicGeometricDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                color = CleanMinPrimary,
                alpha = 0.25f
            )
        }

        // 4. Unified Daily Guidance Card (Verse of the Day + Hadith Guidance Merged)
        item {
            val dailyHadith = hadithViewModel?.dailyHadith ?: remember { com.hamidiqbal.quransalah.data.repository.HadithRepository().getDailyHadith() }
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                DailyGuidanceCard(
                    dailyHadith = dailyHadith,
                    onReadSurah = { surah, ayah -> onOpenSurah(surah, ayah) },
                    onNavigateToHadith = onNavigateToHadith
                )
            }
        }
    }
    }

    // Nearby Mosques Full List Sheet (All mosques near user's current/home location)
    if (showNearbyMosquesSheet) {
        NearbyMosquesSheet(
            nearbyMosques = nearbyMosques,
            userLocation = userLocation,
            defaultMosqueId = defaultMosqueId,
            onSetDefaultMosque = { mosque ->
                salahViewModel.setDefaultMosque(mosque)
            },
            onDirectionsClick = { mosque ->
                salahViewModel.openMapsDirections(context, mosque)
            },
            onLocationClick = {
                showLocationSelectionDialog = true
            },
            onDismiss = {
                showNearbyMosquesSheet = false
            },
            onAddMosque = {
                addMosquePrefill = null
                showAddMosqueDialog = true
            },
            onAddTimes = { mosque ->
                addMosquePrefill = mosque
                showAddMosqueDialog = true
            }
        )
    }

    // Add a mosque / add jamaat times (any signed-in user; Admin approves)
    if (showMosqueSearch) {
        com.hamidiqbal.quransalah.ui.components.MosqueSearchDialog(
            salahViewModel = salahViewModel,
            onDismiss = { showMosqueSearch = false },
            onAddTimes = { mosque ->
                showMosqueSearch = false
                addMosquePrefill = mosque
                showAddMosqueDialog = true
            },
            onAddMosque = {
                showMosqueSearch = false
                addMosquePrefill = null
                showAddMosqueDialog = true
            }
        )
    }

    if (showAddMosqueDialog) {
        com.hamidiqbal.quransalah.ui.components.AddMosqueDialog(
            salahViewModel = salahViewModel,
            prefill = addMosquePrefill,
            onDismiss = { showAddMosqueDialog = false }
        )
    }

    // Quick Default Mosque Selector Dialog
    if (showSelectDefaultMosqueDialog) {
        SelectDefaultMosqueDialog(
            nearbyMosques = nearbyMosques,
            currentDefaultMosqueId = defaultMosqueId,
            cityName = userLocation.cityName,
            onSelectDefaultMosque = { mosque ->
                salahViewModel.setDefaultMosque(mosque)
            },
            onViewAllNearby = {
                showNearbyMosquesSheet = true
            },
            onDismiss = {
                showSelectDefaultMosqueDialog = false
            }
        )
    }

    // Location Selection & GPS Detection Dialog
    if (showLocationSelectionDialog) {
        LocationSelectionDialog(
            currentLocation = userLocation,
            isDetecting = isDetectingLocation,
            detectionMessage = locationMessage,
            onDetectClick = {
                salahViewModel.detectDeviceLocation()
            },
            onSelectLocation = { newLoc ->
                salahViewModel.updateUserLocation(newLoc)
            },
            onDismiss = {
                showLocationSelectionDialog = false
                salahViewModel.clearLocationMessage()
            }
        )
    }

    selectedMosqueForDialog?.let { mosque ->
        MosqueDetailDialog(
            mosque = mosque,
            onDismiss = { selectedMosqueForDialog = null }
        )
    }
}

@Composable
private fun ContinueReadingCard(
    label: String,
    title: String,
    titleArabic: String,
    subtitle: String,
    onContinue: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("continue_reading_card")
            .clip(RoundedCornerShape(24.dp))
            .clickable { onContinue() }
            .border(1.dp, CleanMinBorder, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = CleanMinPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle Islamic geometric rosette watermark overlay
            IslamicArabesqueRosette(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 24.dp)
                    .size(130.dp),
                color = CleanMinPrimary,
                alpha = 0.12f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(CleanMinPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = CleanMinPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // English name and Arabic name kept apart so mixed-direction text never overlaps
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinOnPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = titleArabic,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = CleanMinTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("continue_reading_btn")
                ) {
                    Text("Resume", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

