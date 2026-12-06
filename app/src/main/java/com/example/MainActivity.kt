package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.audio.AyahAudioPlayer
import com.example.data.firebase.FirebaseAuthService
import com.example.data.firebase.FirestoreService
import com.example.data.local.QuranDatabase
import com.example.data.repository.HadithRepository
import com.example.data.repository.MosqueRepository
import com.example.data.repository.QuranRepository
import com.example.data.salah.LocationRepository
import com.example.data.salah.PrayerNotificationHelper
import com.example.data.salah.PrayerNotificationScheduler
import com.example.data.salah.PrayerReminderManager
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HadithViewModel
import com.example.ui.viewmodel.MosqueViewModel
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.QiblaViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.example.ui.viewmodel.SalahViewModel

enum class NavigationDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("Quran", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    SALAH("Salah", Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
    BOOKMARKS("Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    HADITH("Hadith", Icons.Filled.FormatQuote, Icons.Outlined.FormatQuote),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayer: AyahAudioPlayer
    private var externalDestinationIntent by mutableStateOf<NavigationDestination?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create local notification channel and schedule alarms on start
        PrayerNotificationHelper.createNotificationChannel(applicationContext)
        try {
            PrayerNotificationScheduler.scheduleAllPrayerAlarms(applicationContext)
        } catch (e: Exception) {
            // Ignore
        }

        // Check if opened from prayer alert notification
        if (intent?.getStringExtra("OPEN_DESTINATION") == "SALAH") {
            externalDestinationIntent = NavigationDestination.SALAH
        }

        val database = QuranDatabase.getDatabase(applicationContext)
        audioPlayer = AyahAudioPlayer(applicationContext)

        val authService = FirebaseAuthService(applicationContext)
        val firestoreService = FirestoreService(applicationContext)

        val quranRepository = QuranRepository(
            bookmarkDao = database.bookmarkDao(),
            lastReadDao = database.lastReadDao(),
            readingHistoryDao = database.readingHistoryDao(),
            firestoreService = firestoreService
        )
        val mosqueRepository = MosqueRepository(
            mosqueDao = database.mosqueDao(),
            firestoreService = firestoreService,
            context = applicationContext
        )
        val hadithRepository = HadithRepository()
        val salahCalendarRepository = com.example.data.repository.SalahCalendarRepository(database.salahRecordDao())

        val reminderManager = PrayerReminderManager(applicationContext)
        val locationRepository = LocationRepository(applicationContext)

        val quranViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QuranViewModel(quranRepository, audioPlayer) as T
            }
        }

        val salahViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SalahViewModel(
                    mosqueRepository = mosqueRepository,
                    reminderManager = reminderManager,
                    locationRepository = locationRepository,
                    appContext = applicationContext
                ) as T
            }
        }

        val mosqueViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MosqueViewModel(mosqueRepository) as T
            }
        }

        val hadithViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HadithViewModel(hadithRepository) as T
            }
        }

        val profileViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(authService, firestoreService, salahCalendarRepository) as T
            }
        }

        val qiblaViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QiblaViewModel(
                    locationRepository = locationRepository,
                    appContext = applicationContext
                ) as T
            }
        }

        setContent {
            QuranSalahTheme {
                val quranViewModel: QuranViewModel = viewModel(factory = quranViewModelFactory)
                val salahViewModel: SalahViewModel = viewModel(factory = salahViewModelFactory)
                val mosqueViewModel: MosqueViewModel = viewModel(factory = mosqueViewModelFactory)
                val hadithViewModel: HadithViewModel = viewModel(factory = hadithViewModelFactory)
                val profileViewModel: ProfileViewModel = viewModel(factory = profileViewModelFactory)
                val qiblaViewModel: QiblaViewModel = viewModel(factory = qiblaViewModelFactory)

                val currentUserId by profileViewModel.currentUserId.collectAsState()

                // Automatic location permission check & detection for local mosques & prayer times
                val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                            permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (granted) {
                        salahViewModel.detectDeviceLocation()
                    }
                }

                LaunchedEffect(Unit) {
                    if (!locationRepository.hasLocationPermission()) {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    } else {
                        salahViewModel.detectDeviceLocation()
                    }
                }

                // Keep QuranViewModel synced with current user's ID for Firestore bookmark & reading persistence
                LaunchedEffect(currentUserId) {
                    quranViewModel.setCurrentUserId(currentUserId)
                }

                var currentDestination by remember {
                    mutableStateOf(externalDestinationIntent ?: NavigationDestination.HOME)
                }

                var isShowingQiblaScreen by remember { mutableStateOf(false) }

                // If opened from intent while running
                LaunchedEffect(externalDestinationIntent) {
                    externalDestinationIntent?.let {
                        currentDestination = it
                        externalDestinationIntent = null
                    }
                }

                val currentTarget by quranViewModel.currentTarget.collectAsState()

                // Intercept hardware back button when inside Qibla screen or Surah reader
                if (isShowingQiblaScreen) {
                    BackHandler {
                        isShowingQiblaScreen = false
                    }
                } else if (currentTarget != null) {
                    BackHandler {
                        quranViewModel.closeReader()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        // Hide bottom bar when reader or Qibla screen is open for maximum immersion
                        if (currentTarget == null && !isShowingQiblaScreen) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                                modifier = Modifier.border(
                                    width = 1.dp,
                                    color = CleanMinBorder,
                                    shape = androidx.compose.ui.graphics.RectangleShape
                                )
                            ) {
                                NavigationDestination.values().forEach { destination ->
                                    val isSelected = currentDestination == destination
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentDestination = destination },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                                contentDescription = destination.title,
                                                tint = if (isSelected) CleanMinPrimary else CleanMinTextMuted
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destination.title,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (isSelected) CleanMinPrimary else CleanMinTextMuted
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CleanMinPrimary,
                                            unselectedIconColor = CleanMinTextMuted,
                                            indicatorColor = CleanMinPrimary.copy(alpha = 0.10f)
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${destination.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = Triple(currentTarget, isShowingQiblaScreen, currentDestination),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "ScreenTransition"
                        ) { (readerTarget, showingQibla, destination) ->
                            if (showingQibla) {
                                QiblaScreen(
                                    viewModel = qiblaViewModel,
                                    onBack = { isShowingQiblaScreen = false }
                                )
                            } else if (readerTarget != null) {
                                SurahReaderScreen(
                                    quranViewModel = quranViewModel,
                                    onBackClick = { quranViewModel.closeReader() }
                                )
                            } else {
                                when (destination) {
                                    NavigationDestination.HOME -> HomeScreen(
                                        quranViewModel = quranViewModel,
                                        salahViewModel = salahViewModel,
                                        hadithViewModel = hadithViewModel,
                                        onNavigateToQuran = { currentDestination = NavigationDestination.QURAN },
                                        onNavigateToSalah = { currentDestination = NavigationDestination.SALAH },
                                        onNavigateToQibla = { isShowingQiblaScreen = true },
                                        onNavigateToHadith = { currentDestination = NavigationDestination.HADITH },
                                        onNavigateToBookmarks = { currentDestination = NavigationDestination.BOOKMARKS },
                                        onOpenSurah = { surahNum, ayahNum ->
                                            quranViewModel.openSurah(surahNum, ayahNum)
                                        }
                                    )
                                    NavigationDestination.QURAN -> QuranScreen(
                                        quranViewModel = quranViewModel,
                                        onOpenSurah = { surahNum, ayahNum ->
                                            quranViewModel.openSurah(surahNum, ayahNum)
                                        },
                                        onOpenJuz = { juzNum ->
                                            quranViewModel.openJuz(juzNum)
                                        }
                                    )
                                    NavigationDestination.HADITH -> HadithScreen(
                                        viewModel = hadithViewModel
                                    )
                                    NavigationDestination.SALAH -> SalahScreen(
                                        salahViewModel = salahViewModel,
                                        mosqueViewModel = mosqueViewModel,
                                        profileViewModel = profileViewModel,
                                        onNavigateToQibla = { isShowingQiblaScreen = true }
                                    )
                                    NavigationDestination.BOOKMARKS -> BookmarksScreen(
                                        quranViewModel = quranViewModel,
                                        onOpenSurah = { surahNum, ayahNum ->
                                            quranViewModel.openSurah(surahNum, ayahNum)
                                        }
                                    )
                                    NavigationDestination.PROFILE -> ProfileScreen(
                                        profileViewModel = profileViewModel,
                                        mosqueViewModel = mosqueViewModel,
                                        quranViewModel = quranViewModel,
                                        salahViewModel = salahViewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getStringExtra("OPEN_DESTINATION") == "SALAH") {
            externalDestinationIntent = NavigationDestination.SALAH
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioPlayer.isInitialized) {
            audioPlayer.stop()
        }
    }
}
