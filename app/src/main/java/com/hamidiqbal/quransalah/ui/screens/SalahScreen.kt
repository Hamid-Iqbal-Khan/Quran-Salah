package com.hamidiqbal.quransalah.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.UserRole
import com.hamidiqbal.quransalah.ui.components.*
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.components.SalahCalendarSection
import com.hamidiqbal.quransalah.ui.viewmodel.MosqueViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalahScreen(
    salahViewModel: SalahViewModel,
    mosqueViewModel: MosqueViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToQibla: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val prayerTimes by salahViewModel.displayPrayerTimes.collectAsState()
    val reminderSettings by salahViewModel.reminderSettings.collectAsState()
    val isPlayingSoundPreview by salahViewModel.isPlayingSoundPreview.collectAsState()
    val userLocation by salahViewModel.userLocation.collectAsState()
    val scheduledAlarms by salahViewModel.scheduledAlarms.collectAsState()
    val isDetectingLocation by salahViewModel.isDetectingLocation.collectAsState()
    val locationMessage by salahViewModel.locationMessage.collectAsState()

    val filteredMosques by salahViewModel.filteredMosques.collectAsState()
    val nearbyMosques by salahViewModel.nearbyMosques.collectAsState()
    val defaultMosque by salahViewModel.defaultMosque.collectAsState()
    val defaultMosqueId by salahViewModel.defaultMosqueId.collectAsState()
    val searchQuery by salahViewModel.searchQuery.collectAsState()
    val filterWomen by salahViewModel.filterWomenArea.collectAsState()
    val filterParking by salahViewModel.filterParking.collectAsState()
    val filterWheelchair by salahViewModel.filterWheelchair.collectAsState()
    val userRole by profileViewModel.currentUserRole.collectAsState()
    val managerEmail by mosqueViewModel.managerEmail.collectAsState()

    var selectedMosqueForDetail by remember { mutableStateOf<Mosque?>(null) }
    var mosqueToEdit by remember { mutableStateOf<Mosque?>(null) }
    var showAddMosqueDialog by remember { mutableStateOf(false) }
    var showReminderSheet by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showNearbyMosquesSheet by remember { mutableStateOf(false) }
    var addMosquePrefill by remember { mutableStateOf<com.hamidiqbal.quransalah.data.model.Mosque?>(null) }
    var onlineSearchFor by remember { mutableStateOf<String?>(null) }

    // Check notification permission (Android 13+)
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            salahViewModel.scheduleAllPrayerAlarms()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            salahViewModel.detectDeviceLocation()
        } else {
            // Still allow manual preset selection
            showLocationDialog = true
        }
    }

    Scaffold(
        floatingActionButton = {
            run {
                FloatingActionButton(
                    onClick = {
                        addMosquePrefill = null
                        showAddMosqueDialog = true
                    },
                    containerColor = CleanMinPrimary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_mosque_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Mosque")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Add Mosque", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("salah_screen"),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Prayer Times Banner & Location Header
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Daily Salah Timings",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Timings calculated for your location",
                                style = MaterialTheme.typography.bodySmall,
                                color = CleanMinTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Location Chip Button
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { showLocationDialog = true }
                                    .border(1.dp, CleanMinPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                                color = CleanMinPrimaryContainer.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = userLocation.cityName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanMinPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        softWrap = false
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Holy Kaaba Icon Button: opens Qibla Direction Compass
                            IconButton(
                                onClick = onNavigateToQibla,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CleanMinSurfaceVariant)
                                    .border(1.dp, CleanMinBorder, CircleShape)
                                    .testTag("salah_kaaba_qibla_button")
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_kaaba_icon),
                                    contentDescription = "Qibla Direction (Holy Kaaba)",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // Notification Permission Prompt Card if needed
                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, CleanMinPrimary.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = CleanMinPrimaryContainer.copy(alpha = 0.4f)),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsNone,
                                        contentDescription = null,
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Enable Salah Notifications",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Get real-time Adhan alerts when prayer times arrive",
                                            fontSize = 11.sp,
                                            color = CleanMinTextMuted
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Allow", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // UNIFIED SALAH & MOSQUE HERO CARD (Merged Prayer Times & Default Mosque)
                    DefaultMosqueCard(
                        defaultMosque = defaultMosque,
                        userLocation = userLocation,
                        nearbyMosquesCount = nearbyMosques.size,
                        prayerTimes = prayerTimes,
                        showPrayerTimes = true,
                        onDirectionsClick = { mosque ->
                            salahViewModel.openMapsDirections(context, mosque)
                        },
                        onViewNearbyClick = {
                            showNearbyMosquesSheet = true
                        },
                        onLocationClick = {
                            showLocationDialog = true
                        },
                        onQiblaClick = onNavigateToQibla
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Prayer Reminders Quick Setting Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, CleanMinBorder, RoundedCornerShape(18.dp))
                            .clickable { showReminderSheet = true }
                            .testTag("salah_reminder_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = CircleShape,
                                    color = CleanMinPrimaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsActive,
                                            contentDescription = null,
                                            tint = CleanMinPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "Daily Prayer Reminders",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val nextAlert = scheduledAlarms.firstOrNull()
                                    val subtitle = if (nextAlert != null) {
                                        "Next: ${nextAlert.prayerName} at ${nextAlert.formattedTime} • ${scheduledAlarms.size} alerts"
                                    } else {
                                        "${reminderSettings.defaultSound.title} • ${reminderSettings.offset.label}"
                                    }
                                    Text(
                                        text = subtitle,
                                        fontSize = 11.sp,
                                        color = CleanMinPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { showReminderSheet = true },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = CleanMinPrimaryContainer,
                                    contentColor = CleanMinPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Customize", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 1b. Daily Prayer Tracker: mark prayers for today or past days, see Offered / Qaza
            item {
                SalahCalendarSection(
                    profileViewModel = profileViewModel,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // 2. Mosque Search & Facility Filters
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Mosque Directory & Jama'at Timetable",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Find mosques near you with real-time prayer timings and Google Maps navigation",
                        style = MaterialTheme.typography.bodySmall,
                        color = CleanMinTextMuted
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { salahViewModel.onSearchQueryChange(it) },
                        placeholder = { Text("Search mosque name or locality...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { salahViewModel.onSearchQueryChange("") }) {
                                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_search_input"),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Search
                        ),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = {
                            if (searchQuery.isNotBlank()) onlineSearchFor = searchQuery
                        })
                    )

                    if (searchQuery.trim().length >= 2) {
                        TextButton(
                            onClick = { onlineSearchFor = searchQuery },
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Filled.TravelExplore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Not listed? Search \"${searchQuery.trim()}\" online near you",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Facility filter chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = filterWomen,
                                onClick = { salahViewModel.toggleFilterWomenArea() },
                                label = { Text("Women Area", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Woman, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filterParking,
                                onClick = { salahViewModel.toggleFilterParking() },
                                label = { Text("Car Parking", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Filled.LocalParking, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filterWheelchair,
                                onClick = { salahViewModel.toggleFilterWheelchair() },
                                label = { Text("Wheelchair Ramp", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Accessible, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }
            }

            // 3. Mosque List
            if (filteredMosques.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Mosque,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "\"${searchQuery.trim()}\" isn't in the app yet."
                                else "No mosques matching criteria.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (searchQuery.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onlineSearchFor = searchQuery },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
                                ) {
                                    Icon(Icons.Filled.TravelExplore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Search online near you")
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredMosques, key = { it.id }) { mosque ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        MosqueCard(
                            mosque = mosque,
                            onClick = { selectedMosqueForDetail = mosque },
                            onSetDefaultClick = { salahViewModel.setDefaultMosque(mosque) },
                            onEditClick = if (!mosque.hasOwnTimes) {
                                {
                                    addMosquePrefill = mosque
                                    showAddMosqueDialog = true
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }

    // Detail Dialog
    selectedMosqueForDetail?.let { m ->
        MosqueDetailDialog(
            mosque = m,
            isDefault = (defaultMosqueId != null && m.id == defaultMosqueId) || m.isDefault,
            onSetDefaultClick = {
                salahViewModel.setDefaultMosque(m)
                selectedMosqueForDetail = null
            },
            onDismiss = { selectedMosqueForDetail = null },
            onEditClick = if (!m.hasOwnTimes) {
                {
                    selectedMosqueForDetail = null
                    addMosquePrefill = m
                    showAddMosqueDialog = true
                }
            } else null
        )
    }

    // Add / Edit Dialog

    // Prayer Reminder Bottom Sheet with Live Alert Status and Real Test Notification
    if (showReminderSheet) {
        PrayerReminderBottomSheet(
            prayerTimes = prayerTimes,
            reminderSettings = reminderSettings,
            playingSoundPreview = isPlayingSoundPreview,
            userLocation = userLocation,
            scheduledAlarms = scheduledAlarms,
            onTogglePrayer = { salahViewModel.togglePrayerReminder(it) },
            onSetPrayerSound = { prayer, sound -> salahViewModel.setPrayerSound(prayer, sound) },
            onSetOffset = { salahViewModel.setReminderOffset(it) },
            onSetVibrate = { salahViewModel.setVibrate(it) },
            onPreviewSound = { salahViewModel.previewSound(it) },
            onStopPreview = { salahViewModel.stopSoundPreview() },
            onTriggerTestNotification = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                salahViewModel.triggerTestNotification()
            },
            onDismiss = { showReminderSheet = false }
        )
    }

    // Location Selection & GPS Detection Dialog
    if (showLocationDialog) {
        LocationSelectionDialog(
            currentLocation = userLocation,
            isDetecting = isDetectingLocation,
            detectionMessage = locationMessage,
            onDetectClick = {
                val fineGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val coarseGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {
                    salahViewModel.detectDeviceLocation()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            onSelectLocation = { newLoc ->
                salahViewModel.updateUserLocation(newLoc)
            },
            onDismiss = {
                showLocationDialog = false
                salahViewModel.clearLocationMessage()
            }
        )
    }

    // Nearby Mosques Bottom Sheet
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
                showLocationDialog = true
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
    onlineSearchFor?.let { q ->
        com.hamidiqbal.quransalah.ui.components.MosqueSearchDialog(
            salahViewModel = salahViewModel,
            initialQuery = q,
            onDismiss = { onlineSearchFor = null },
            onAddTimes = { mosque ->
                onlineSearchFor = null
                addMosquePrefill = mosque
                showAddMosqueDialog = true
            },
            onAddMosque = {
                onlineSearchFor = null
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
}
