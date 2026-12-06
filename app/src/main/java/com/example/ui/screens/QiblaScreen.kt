package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserLocation
import com.example.ui.components.LocationSelectionDialog
import com.example.ui.components.QiblaCompassView
import com.example.ui.theme.*
import com.example.ui.viewmodel.QiblaViewModel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    viewModel: QiblaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    var showLocationDialog by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    // Start sensors when screen is active, stop on dispose
    DisposableEffect(Unit) {
        viewModel.startSensors()
        onDispose {
            viewModel.stopSensors()
        }
    }

    // Hardware back button intercepts
    BackHandler {
        onBack()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.detectGpsLocation()
        } else {
            showLocationDialog = true
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("qibla_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Qibla Direction",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Holy Kaaba Compass (المقبلة)",
                            fontSize = 11.sp,
                            color = CleanMinTextMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("qibla_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CleanMinPrimary
                        )
                    }
                },
                actions = {
                    // Manual calibration / simulation toggle
                    IconButton(
                        onClick = { viewModel.toggleSimulationMode() },
                        modifier = Modifier.testTag("qibla_toggle_sim_btn")
                    ) {
                        Icon(
                            imageVector = if (uiState.isSimulationMode) Icons.Filled.Tune else Icons.Outlined.Tune,
                            contentDescription = "Sensor Mode",
                            tint = if (uiState.isSimulationMode) IslamicGold else CleanMinPrimary
                        )
                    }

                    // Calibration Info Dialog
                    IconButton(
                        onClick = { showCalibrationDialog = true },
                        modifier = Modifier.testTag("qibla_calibration_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Sensor Info & Calibration",
                            tint = CleanMinPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Current Location Selector Bar
            LocationSelectorCard(
                userLocation = uiState.userLocation,
                onClick = { showLocationDialog = true }
            )

            // Quick Worldwide City Selector Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    // Auto GPS Detect Button
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                            .border(1.dp, CleanMinPrimary, RoundedCornerShape(12.dp)),
                        color = CleanMinPrimaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.isDetectingGps) "Detecting..." else "Use Live GPS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary
                            )
                        }
                    }
                }

                items(UserLocation.PRESET_CITIES) { city ->
                    val isSelected = uiState.userLocation.cityName.equals(city.cityName, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.setLocation(city) }
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CleanMinPrimary else CleanMinBorder,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        color = if (isSelected) CleanMinPrimary else CleanMinSurface
                    ) {
                        Text(
                            text = city.cityName,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else CleanMinTextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Device Tilt / Level Guidance Banner
            AnimatedVisibility(
                visible = !uiState.isDeviceFlat && !uiState.isSimulationMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                DeviceTiltWarningCard(pitch = uiState.pitch, roll = uiState.roll)
            }

            // 3. Primary Qibla Compass Dial
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                QiblaCompassView(
                    currentHeading = uiState.currentHeading,
                    qiblaBearing = uiState.qiblaBearing,
                    isAligned = uiState.isAligned,
                    isDeviceFlat = uiState.isDeviceFlat,
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .widthIn(max = 360.dp)
                )
            }

            // 4. Live Alignment Advice Banner
            AlignmentAdviceCard(
                isAligned = uiState.isAligned,
                turnInstruction = uiState.turnInstruction,
                turnAngleAbsolute = uiState.turnAngleAbsolute,
                turnDifference = uiState.turnDifference,
                qiblaBearing = uiState.qiblaBearing
            )

            // 5. Telemetry Stats Grid (Heading, Bearing, Distance, Kaaba Coordinates)
            TelemetryGrid(
                currentHeading = uiState.currentHeading,
                cardinalHeading = uiState.cardinalHeading,
                qiblaBearing = uiState.qiblaBearing,
                distanceKm = uiState.distanceKm,
                distanceMiles = uiState.distanceMiles
            )

            // 6. Manual Heading Simulation Bar (Available in simulation mode or when sensors are missing)
            if (uiState.isSimulationMode || !uiState.hasSensors) {
                SimulationControlCard(
                    currentHeading = uiState.currentHeading,
                    hasSensors = uiState.hasSensors,
                    onHeadingChange = { viewModel.setSimulationHeading(it) },
                    onSnapToQibla = { viewModel.setSimulationHeading(uiState.qiblaBearing.toFloat()) }
                )
            }

            // 7. Sensor Diagnostic & Calibration Status Bar
            SensorStatusCard(
                hasSensors = uiState.hasSensors,
                accuracy = uiState.accuracy,
                isSimulationMode = uiState.isSimulationMode,
                onCalibrateClick = { showCalibrationDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Location Selection Dialog
    if (showLocationDialog) {
        LocationSelectionDialog(
            currentLocation = uiState.userLocation,
            isDetecting = uiState.isDetectingGps,
            detectionMessage = uiState.statusMessage,
            onDetectClick = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onSelectLocation = { selected ->
                viewModel.setLocation(selected)
                showLocationDialog = false
            },
            onDismiss = {
                viewModel.clearStatusMessage()
                showLocationDialog = false
            }
        )
    }

    // Sensor & Compass Calibration Guide Dialog
    if (showCalibrationDialog) {
        CompassCalibrationDialog(
            accuracy = uiState.accuracy,
            hasSensors = uiState.hasSensors,
            onDismiss = { showCalibrationDialog = false }
        )
    }
}

@Composable
private fun LocationSelectorCard(
    userLocation: UserLocation,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .border(1.dp, CleanMinBorder, RoundedCornerShape(16.dp))
            .testTag("qibla_location_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CleanMinPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = userLocation.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = userLocation.coordinatesDisplay,
                        fontSize = 11.sp,
                        color = CleanMinTextMuted
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CleanMinPrimaryContainer.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Change",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CleanMinPrimary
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
        }
    }
}

@Composable
private fun DeviceTiltWarningCard(pitch: Float, roll: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, IslamicAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ScreenRotation,
                contentDescription = null,
                tint = IslamicAmber,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Hold Device Flat",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = IslamicAmber
                )
                Text(
                    text = "Keep your phone level with the ground for peak compass accuracy (Tilt: ${abs(pitch).roundToInt()}°, ${abs(roll).roundToInt()}°)",
                    fontSize = 11.sp,
                    color = CleanMinTextSecondary
                )
            }
        }
    }
}

@Composable
private fun AlignmentAdviceCard(
    isAligned: Boolean,
    turnInstruction: String,
    turnAngleAbsolute: Int,
    turnDifference: Float,
    qiblaBearing: Double
) {
    val cardColor = if (isAligned) CleanMinPrimary else MaterialTheme.colorScheme.surface
    val borderColor = if (isAligned) CleanMinPrimary else CleanMinBorder
    val textColor = if (isAligned) Color.White else MaterialTheme.colorScheme.onSurface
    val subTextColor = if (isAligned) Color.White.copy(alpha = 0.90f) else CleanMinTextSecondary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .testTag("qibla_alignment_status"),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(if (isAligned) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isAligned) Color.White.copy(alpha = 0.22f) else CleanMinPrimaryContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_kaaba_icon),
                            contentDescription = "Holy Kaaba",
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isAligned) {
                            Icon(
                                imageVector = if (turnDifference > 0) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isAligned) "✓ Facing Holy Kaaba (Qibla)" else turnInstruction,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textColor
                        )
                    }
                    Text(
                        text = if (isAligned) {
                            "الله أكبر • Aligned with Kaaba (${String.format(Locale.US, "%.1f°", qiblaBearing)})"
                        } else {
                            "Holy Kaaba is at ${String.format(Locale.US, "%.1f°", qiblaBearing)} from True North"
                        },
                        fontSize = 12.sp,
                        color = subTextColor
                    )
                }
            }

            // Deviation Badge
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isAligned) Color.White.copy(alpha = 0.25f) else CleanMinSurfaceVariant
            ) {
                Text(
                    text = if (isAligned) "ALIGNED" else "${turnAngleAbsolute}°",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAligned) Color.White else CleanMinPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TelemetryGrid(
    currentHeading: Float,
    cardinalHeading: String,
    qiblaBearing: Double,
    distanceKm: Double,
    distanceMiles: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Current Heading Card
        Card(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CleanMinBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CURRENT HEADING",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${currentHeading.roundToInt()}° $cardinalHeading",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary
                )
                Text(
                    text = "Device Orientation",
                    fontSize = 10.sp,
                    color = CleanMinTextMuted
                )
            }
        }

        // Qibla Bearing Card
        Card(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CleanMinBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "QIBLA BEARING",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format(Locale.US, "%.1f°", qiblaBearing)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGold
                )
                Text(
                    text = "From True North",
                    fontSize = 10.sp,
                    color = CleanMinTextMuted
                )
            }
        }

        // Distance to Kaaba Card
        Card(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CleanMinBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DISTANCE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format(Locale.US, "%,.0f", distanceKm)} km",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${String.format(Locale.US, "%,.0f", distanceMiles)} mi",
                    fontSize = 10.sp,
                    color = CleanMinTextMuted
                )
            }
        }
    }
}

@Composable
private fun SimulationControlCard(
    currentHeading: Float,
    hasSensors: Boolean,
    onHeadingChange: (Float) -> Unit,
    onSnapToQibla: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, IslamicGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .testTag("qibla_simulation_card"),
        colors = CardDefaults.cardColors(containerColor = CleanMinSurfaceVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = IslamicGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (!hasSensors) "Sensor Fallback: Manual Compass Control" else "Manual Compass Calibration Mode",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onSnapToQibla,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Snap to Qibla", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = currentHeading,
                onValueChange = onHeadingChange,
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = CleanMinPrimary,
                    activeTrackColor = CleanMinPrimary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0° (North)", fontSize = 10.sp, color = CleanMinTextMuted)
                Text("180° (South)", fontSize = 10.sp, color = CleanMinTextMuted)
                Text("360° (North)", fontSize = 10.sp, color = CleanMinTextMuted)
            }
        }
    }
}

@Composable
private fun SensorStatusCard(
    hasSensors: Boolean,
    accuracy: Int,
    isSimulationMode: Boolean,
    onCalibrateClick: () -> Unit
) {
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Sensors,
                    contentDescription = null,
                    tint = if (hasSensors) CleanMinPrimary else IslamicAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    val statusText = when {
                        !hasSensors -> "Sensors Simulated"
                        isSimulationMode -> "Manual Test Mode"
                        accuracy >= 3 -> "Sensors: Magnetometer & Accelerometer Active"
                        accuracy == 2 -> "Sensors: Medium Accuracy"
                        else -> "Sensors: Calibration Recommended"
                    }
                    Text(
                        text = statusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Real-time 3-axis rotation matrix via SensorManager",
                        fontSize = 10.sp,
                        color = CleanMinTextMuted
                    )
                }
            }

            TextButton(
                onClick = onCalibrateClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Calibrate",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary
                )
            }
        }
    }
}

@Composable
private fun CompassCalibrationDialog(
    accuracy: Int,
    hasSensors: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = CleanMinPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compass Calibration Guide", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "How the Qibla Finder Works:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CleanMinPrimary
                )
                Text(
                    text = "• Accelerometer measures gravity vector to detect device tilt and leveling.\n" +
                            "• Magnetometer measures Earth's magnetic field to determine compass azimuth.\n" +
                            "• The app calculates Great-Circle bearing directly to the Holy Kaaba in Mecca (21.4225° N, 39.8262° E).\n" +
                            "• True North adjustment is automatically computed using Geomagnetic Field declination for your location.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = CleanMinTextSecondary
                )

                Divider(color = CleanMinBorder)

                Text(
                    text = "Figure-8 Calibration Step:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CleanMinPrimary
                )
                Text(
                    text = "If the compass seems hesitant or erratic, wave your device smoothly in the air in a figure-8 pattern (∞) a few times away from metallic objects or laptops.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = CleanMinTextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CleanMinPrimaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasSensors) "Device Hardware Sensors Available" else "Emulator / Headless: Manual Control Active",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CleanMinPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
            ) {
                Text("Got It")
            }
        }
    )
}
