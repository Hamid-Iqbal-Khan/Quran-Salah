package com.hamidiqbal.quransalah

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hamidiqbal.quransalah.data.audio.AyahAudioPlayer
import com.hamidiqbal.quransalah.data.firebase.FirebaseAuthService
import com.hamidiqbal.quransalah.data.firebase.FirestoreService
import com.hamidiqbal.quransalah.data.local.QuranDatabase
import com.hamidiqbal.quransalah.data.repository.HadithRepository
import com.hamidiqbal.quransalah.data.repository.MosqueRepository
import com.hamidiqbal.quransalah.data.repository.QuranRepository
import com.hamidiqbal.quransalah.data.salah.LocationRepository
import com.hamidiqbal.quransalah.data.salah.PrayerNotificationHelper
import com.hamidiqbal.quransalah.data.salah.PrayerNotificationScheduler
import com.hamidiqbal.quransalah.data.salah.PrayerReminderManager
import com.hamidiqbal.quransalah.ui.screens.*
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.HadithViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.MosqueViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.QiblaViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.QuranViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel

enum class NavigationDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    /** Profile is opened from the top-right of Home, not from the bottom bar. */
    val inNavBar: Boolean = true
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("Quran", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    SALAH("Salah", Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
    HADITH("Hadith", Icons.Filled.FormatQuote, Icons.Outlined.FormatQuote),
    SHOP("Shop", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, inNavBar = false)
}

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayer: AyahAudioPlayer
    private var externalDestinationIntent by mutableStateOf<NavigationDestination?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Load the Indo-Pak Quran text in the background for the reader
        com.hamidiqbal.quransalah.data.quran.IndoPakQuranText.load(applicationContext)
        com.hamidiqbal.quransalah.data.shop.ShopCart.init(applicationContext)
        com.hamidiqbal.quransalah.data.shop.ShopStore.init(applicationContext)
        com.hamidiqbal.quransalah.data.shop.OrderStore.init(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.argb(0xE6, 0xFF, 0xFF, 0xFF),
                android.graphics.Color.argb(0x80, 0x1B, 0x1B, 0x1B)
            )
        )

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
            // Reading progress is NOT stored in the app's Firebase; it's backed up to the user's own Google Drive
            firestoreService = null
        )
        val mosqueRepository = MosqueRepository(
            mosqueDao = database.mosqueDao(),
            firestoreService = firestoreService,
            context = applicationContext
        )
        val hadithRepository = HadithRepository()
        val salahCalendarRepository = com.hamidiqbal.quransalah.data.repository.SalahCalendarRepository(database.salahRecordDao())

        val reminderManager = PrayerReminderManager(applicationContext)
        val locationRepository = LocationRepository(applicationContext)

        val quranViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QuranViewModel(
                    quranRepository,
                    audioPlayer,
                    applicationContext.getSharedPreferences("quran_favorites", MODE_PRIVATE)
                ) as T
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

        val hadithLibraryViewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return com.hamidiqbal.quransalah.ui.viewmodel.HadithLibraryViewModel(
                    com.hamidiqbal.quransalah.data.hadith.HadithLibrary(applicationContext),
                    applicationContext.getSharedPreferences("hadith_library", MODE_PRIVATE)
                ) as T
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
            // The design system uses hand-tuned light colours throughout, so render it
            // consistently instead of mixing them with a dark system theme.
            QuranSalahTheme(darkTheme = false) {
            ResponsiveFontScale {
                val quranViewModel: QuranViewModel = viewModel(factory = quranViewModelFactory)
                val salahViewModel: SalahViewModel = viewModel(factory = salahViewModelFactory)
                val mosqueViewModel: MosqueViewModel = viewModel(factory = mosqueViewModelFactory)
                val hadithViewModel: HadithViewModel = viewModel(factory = hadithViewModelFactory)
                val hadithLibraryViewModel: com.hamidiqbal.quransalah.ui.viewmodel.HadithLibraryViewModel =
                    viewModel(factory = hadithLibraryViewModelFactory)
                val profileViewModel: ProfileViewModel = viewModel(factory = profileViewModelFactory)
                val qiblaViewModel: QiblaViewModel = viewModel(factory = qiblaViewModelFactory)

                val currentUserId by profileViewModel.currentUserId.collectAsState()
                val signedInName by profileViewModel.userName.collectAsState()
                val signedInEmail by profileViewModel.userEmail.collectAsState()
                val signedInPhone by profileViewModel.userPhone.collectAsState()

                // Let the Salah features know who is signed in (needed to add a mosque)
                LaunchedEffect(currentUserId, signedInName, signedInEmail, signedInPhone) {
                    salahViewModel.setCurrentUser(
                        userId = currentUserId,
                        name = signedInName,
                        contact = signedInEmail.ifBlank { signedInPhone }
                    )
                }

                // Every time the app comes to the foreground, refresh the location so prayer times
                // and nearby mosques follow you (e.g. after travelling 5 or 50 km)
                val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_START &&
                            salahViewModel.locationRepository?.hasLocationPermission() == true
                        ) {
                            salahViewModel.detectDeviceLocation()
                        }
                        // Leaving the app: quiet backup of personal data to the user's own Google Drive
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                            salahViewModel.startLiveLocation()
                        }
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                            salahViewModel.stopLiveLocation()
                            com.hamidiqbal.quransalah.data.backup.DriveBackup.autoBackup(applicationContext)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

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
                    com.hamidiqbal.quransalah.data.backup.DriveBackup.setUser(applicationContext, currentUserId)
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
                } else if (currentDestination == NavigationDestination.PROFILE) {
                    BackHandler {
                        currentDestination = NavigationDestination.HOME
                    }
                }

                val showNavigation = currentTarget == null && !isShowingQiblaScreen

                // Asked once after the first sign-in (name, mobile number, city)
                val needsProfile by profileViewModel.needsProfile.collectAsState()
                if (needsProfile) {
                    com.hamidiqbal.quransalah.ui.components.CompleteProfileDialog(
                        profileViewModel = profileViewModel,
                        salahViewModel = salahViewModel
                    )
                }

                // Once per sign-in on this phone: offer to restore from (or start backing up to) Google Drive
                val uidForRestore = currentUserId
                var restoreDismissed by remember(uidForRestore) { mutableStateOf(false) }
                if (uidForRestore != null && !needsProfile && !restoreDismissed &&
                    !com.hamidiqbal.quransalah.data.backup.DriveBackup.wasRestoreOffered(applicationContext, uidForRestore)
                ) {
                    com.hamidiqbal.quransalah.ui.components.RestorePromptDialog(
                        uid = uidForRestore,
                        onDone = { restoreDismissed = true }
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // Responsive breakpoints: rail on tablets / landscape, compact labels on small phones
                    val useNavigationRail = maxWidth >= 600.dp
                    val isCompactWidth = maxWidth < 360.dp
                    val contentInsetSides = if (useNavigationRail) {
                        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom
                    } else {
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (showNavigation && useNavigationRail) {
                            AppNavigationRail(
                                currentDestination = currentDestination,
                                onSelect = { currentDestination = it }
                            )
                            VerticalDivider(thickness = 1.dp, color = CleanMinBorder)
                        }

                        Scaffold(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                // Hide bottom bar when reader or Qibla screen is open for maximum immersion
                                if (showNavigation && !useNavigationRail) {
                                    AppBottomNavigation(
                                        currentDestination = currentDestination,
                                        showAllLabels = !isCompactWidth,
                                        onSelect = { currentDestination = it }
                                    )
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
                                        // Tab content: keep clear of the status bar / cutouts and
                                        // cap the reading width on tablets so cards don't over-stretch.
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .windowInsetsPadding(WindowInsets.safeDrawing.only(contentInsetSides)),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .widthIn(max = 840.dp)
                                                    .fillMaxWidth()
                                            ) {
                                                    when (destination) {
                                                        NavigationDestination.HOME -> HomeScreen(
                                                            quranViewModel = quranViewModel,
                                                            salahViewModel = salahViewModel,
                                                            hadithViewModel = hadithViewModel,
                                                            onNavigateToQuran = { currentDestination = NavigationDestination.QURAN },
                                                            onNavigateToSalah = { currentDestination = NavigationDestination.SALAH },
                                                            onNavigateToQibla = { isShowingQiblaScreen = true },
                                                            onNavigateToHadith = { currentDestination = NavigationDestination.HADITH },
                                                            onNavigateToProfile = { currentDestination = NavigationDestination.PROFILE },
                                                            profileInitial = signedInName.trim().takeIf { currentUserId != null && it.isNotBlank() }?.first()?.uppercaseChar()?.toString(),
                                                            // Bookmark icon on Home jumps straight to the Last Seen ayah
                                                            onNavigateToBookmarks = {
                                                                val lastSeen = quranViewModel.lastSeen.value
                                                                if (lastSeen != null) {
                                                                    quranViewModel.openSurah(lastSeen.surahNumber, lastSeen.ayahNumber)
                                                                } else {
                                                                    currentDestination = NavigationDestination.QURAN
                                                                }
                                                            },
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
                                                        NavigationDestination.HADITH -> com.hamidiqbal.quransalah.ui.screens.HadithLibraryScreen(
                                                            viewModel = hadithLibraryViewModel,
                                                            prayerTimes = salahViewModel.displayPrayerTimes.collectAsState().value,
                                                            selectedHadithsContent = { HadithScreen(viewModel = hadithViewModel) }
                                                        )
                                                        NavigationDestination.SALAH -> SalahScreen(
                                                            salahViewModel = salahViewModel,
                                                            mosqueViewModel = mosqueViewModel,
                                                            profileViewModel = profileViewModel,
                                                            onNavigateToQibla = { isShowingQiblaScreen = true }
                                                        )
                                                        NavigationDestination.SHOP -> com.hamidiqbal.quransalah.ui.screens.ShopScreen(
                                                            isAdmin = profileViewModel.currentUserRole.collectAsState().value == com.hamidiqbal.quransalah.data.model.UserRole.ADMIN,
                                                            salahViewModel = salahViewModel,
                                                            customer = currentUserId?.let { uid ->
                                                                com.hamidiqbal.quransalah.ui.components.ShopCustomer(
                                                                    uid = uid,
                                                                    name = signedInName,
                                                                    email = signedInEmail,
                                                                    phone = signedInPhone,
                                                                    city = profileViewModel.userCity.collectAsState().value
                                                                )
                                                            }
                                                        )
                                                        NavigationDestination.PROFILE -> ProfileScreen(
                                                            onBack = { currentDestination = NavigationDestination.HOME },
                                                            onOpenShop = { currentDestination = NavigationDestination.SHOP },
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
                    
                    // Full-screen pages (cart, checkout, product, store editor…) above everything
                    com.hamidiqbal.quransalah.ui.components.FullScreenHostLayer()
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

/**
 * Caps very large system font scales so fixed-height cards, prayer rows and the
 * bottom navigation stay legible instead of clipping. Normal scales are untouched.
 */
@Composable
private fun ResponsiveFontScale(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    if (density.fontScale > MAX_FONT_SCALE) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, MAX_FONT_SCALE),
            content = content
        )
    } else {
        content()
    }
}

private const val MAX_FONT_SCALE = 1.3f

@Composable
private fun AppBottomNavigation(
    currentDestination: NavigationDestination,
    showAllLabels: Boolean,
    onSelect: (NavigationDestination) -> Unit
) {
    Column {
        HorizontalDivider(thickness = 1.dp, color = CleanMinBorder)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            NavigationDestination.values().filter { it.inNavBar && (it != NavigationDestination.SHOP || AppFeatures.SHOP_ENABLED) }.forEach { destination ->
                val isSelected = currentDestination == destination
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(destination) },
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
                            color = if (isSelected) CleanMinPrimary else CleanMinTextMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    alwaysShowLabel = showAllLabels,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CleanMinPrimary,
                        unselectedIconColor = CleanMinTextMuted,
                        indicatorColor = CleanMinPrimary.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier.testTag("nav_tab_${destination.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun AppNavigationRail(
    currentDestination: NavigationDestination,
    onSelect: (NavigationDestination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.weight(1f))
        NavigationDestination.values().filter { it.inNavBar && (it != NavigationDestination.SHOP || AppFeatures.SHOP_ENABLED) }.forEach { destination ->
            val isSelected = currentDestination == destination
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelect(destination) },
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
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) CleanMinPrimary else CleanMinTextMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CleanMinPrimary,
                    unselectedIconColor = CleanMinTextMuted,
                    indicatorColor = CleanMinPrimary.copy(alpha = 0.12f)
                ),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag("nav_tab_${destination.name.lowercase()}")
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}
