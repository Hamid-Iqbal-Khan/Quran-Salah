package com.hamidiqbal.quransalah.ui.components

import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.MosqueStatus
import com.hamidiqbal.quransalah.data.model.parseClockMinutes
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel
import java.util.Locale

/**
 * Lets any signed-in user add a mosque: its GPS location (captured while standing at the mosque),
 * name, address and — optionally — its jamaat times. The submission goes to the Admin for approval.
 * [prefill] adds times to an existing map mosque (name and location already known).
 */
@Composable
fun AddMosqueDialog(
    salahViewModel: SalahViewModel,
    prefill: Mosque? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDetecting by salahViewModel.isDetectingLocation.collectAsState()
    val isSignedIn by salahViewModel.isSignedIn.collectAsState()
    val submitState by salahViewModel.submitState.collectAsState()

    var name by remember { mutableStateOf(prefill?.name.orEmpty()) }
    var address by remember { mutableStateOf(prefill?.address.orEmpty()) }
    var lat by remember { mutableStateOf(prefill?.latitude) }
    var lng by remember { mutableStateOf(prefill?.longitude) }
    var waitingForGps by remember { mutableStateOf(false) }

    val times = remember {
        mutableStateMapOf(
            "Fajr" to prefill?.fajrTime.orEmpty(),
            "Dhuhr" to prefill?.dhuhrTime.orEmpty(),
            "Asr" to prefill?.asrTime.orEmpty(),
            "Maghrib" to prefill?.maghribTime.orEmpty(),
            "Isha" to prefill?.ishaTime.orEmpty(),
            "Jumu'ah" to prefill?.jumuahTime1.orEmpty()
        )
    }
    var women by remember { mutableStateOf(prefill?.hasWomenPrayerArea ?: false) }
    var parking by remember { mutableStateOf(prefill?.hasParking ?: false) }
    var wheelchair by remember { mutableStateOf(prefill?.hasWheelchairAccess ?: false) }

    LaunchedEffect(Unit) { salahViewModel.clearSubmitState() }

    FullScreenPage(onDismiss = onDismiss, dimmed = true) {
      Box(
          Modifier
              .fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(vertical = 12.dp),
          contentAlignment = Alignment.Center
      ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            // Sent: close the form right away and confirm with a message
            val submitContext = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(submitState) {
                if (submitState == "SENT") {
                    android.widget.Toast.makeText(
                        submitContext,
                        "✓ Sent for approval. It will appear for everyone nearby once approved.",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    salahViewModel.clearSubmitState()
                    onDismiss()
                }
            }

            Column(Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (prefill != null) "Add prayer times" else "Add a mosque",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("It will be reviewed before it's shown to everyone", fontSize = 12.sp, color = CleanMinTextMuted)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Location
                    SectionLabel("1. Mosque location")
                    if (prefill == null) {
                        Text(
                            "Stand at the mosque (inside or at the gate), then tap the button below.",
                            fontSize = 12.sp,
                            color = CleanMinTextSecondary
                        )
                        Button(
                            onClick = {
                                waitingForGps = true
                                salahViewModel.detectDeviceLocation { ok ->
                                    waitingForGps = false
                                    if (ok) {
                                        val loc = salahViewModel.userLocation.value
                                        lat = loc.latitude
                                        lng = loc.longitude
                                        if (address.isBlank()) address = loc.displayName
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Couldn't get your location. Turn on Location and try again.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            enabled = !isDetecting,
                            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isDetecting && waitingForGps) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Getting your location…")
                            } else {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (lat == null) "Use my current location" else "Update location", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    val la = lat
                    val lo = lng
                    if (la != null && lo != null) {
                        val coords = String.format(Locale.US, "%.6f, %.6f", la, lo)
                        val mapsLink = "https://maps.google.com/?q=$la,$lo"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CleanMinPrimaryContainer)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = CleanMinPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(coords, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Mosque location", "$coords\n$mapsLink"))
                                Toast.makeText(context, "Location copied", Toast.LENGTH_SHORT).show()
                            }) { Icon(Icons.Filled.ContentCopy, contentDescription = "Copy location", tint = CleanMinPrimary) }
                            IconButton(onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsLink))) }
                            }) { Icon(Icons.Filled.Map, contentDescription = "Open in Maps", tint = CleanMinPrimary) }
                        }
                    }

                    // 2. Details
                    SectionLabel("2. Mosque details")
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Mosque name *") },
                        placeholder = { Text("e.g. Masjid-e-Noor") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address / area") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = women, onClick = { women = !women }, label = { Text("Women's area") })
                        FilterChip(selected = parking, onClick = { parking = !parking }, label = { Text("Parking") })
                    }
                    FilterChip(selected = wheelchair, onClick = { wheelchair = !wheelchair }, label = { Text("Wheelchair access") })

                    // 3. Jamaat times
                    SectionLabel("3. Jamaat times (optional)")
                    Text(
                        "Tap a prayer to set its time. Leave blank if unsure — calculated Hanafi times are shown instead.",
                        fontSize = 12.sp,
                        color = CleanMinTextSecondary
                    )
                    listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha", "Jumu'ah").forEach { prayer ->
                        TimeRow(
                            label = prayer,
                            value = times[prayer].orEmpty(),
                            onPick = { picked -> times[prayer] = picked },
                            onClear = { times[prayer] = "" }
                        )
                    }

                    if (!salahViewModel.isCloudAvailable) {
                        Notice("Adding mosques will work once sign-in is set up for this app.")
                    } else if (!isSignedIn) {
                        Notice("Please sign in from the Profile tab to add a mosque.")
                    }
                    val err = submitState
                    if (err != null && err != "SENDING" && err != "SENT") {
                        Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                }

                // Submit
                Button(
                    onClick = {
                        val la = lat
                        val lo = lng
                        if (la == null || lo == null) {
                            Toast.makeText(context, "Tap 'Use my current location' at the mosque first", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        salahViewModel.submitMosque(
                            Mosque(
                                name = name.trim(),
                                address = address.trim(),
                                latitude = la,
                                longitude = lo,
                                fajrTime = times["Fajr"].orEmpty(),
                                dhuhrTime = times["Dhuhr"].orEmpty(),
                                asrTime = times["Asr"].orEmpty(),
                                maghribTime = times["Maghrib"].orEmpty(),
                                ishaTime = times["Isha"].orEmpty(),
                                jumuahTime1 = times["Jumu'ah"].orEmpty(),
                                hasWomenPrayerArea = women,
                                hasParking = parking,
                                hasWheelchairAccess = wheelchair,
                                status = MosqueStatus.PENDING
                            )
                        )
                    },
                    enabled = submitState != "SENDING" && isSignedIn && salahViewModel.isCloudAvailable,
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp)
                ) {
                    if (submitState == "SENDING") {
                        CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send for approval", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
      }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CleanMinPrimary)
}

@Composable
private fun Notice(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFFFFBEB))
            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = Color(0xFF92400E))
    }
}

@Composable
private fun TimeRow(label: String, value: String, onPick: (String) -> Unit, onClear: () -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, CleanMinBorder, RoundedCornerShape(10.dp))
            .clickable {
                val current = parseClockMinutes(value)
                TimePickerDialog(
                    context,
                    { _, h, m ->
                        val h12 = if (h % 12 == 0) 12 else h % 12
                        onPick(String.format(Locale.US, "%02d:%02d %s", h12, m, if (h < 12) "AM" else "PM"))
                    },
                    (current ?: 13 * 60) / 60,
                    (current ?: 0) % 60,
                    false
                ).show()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(
            if (value.isBlank()) "Not set" else value,
            color = if (value.isBlank()) CleanMinTextMuted else CleanMinPrimary,
            fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.Bold
        )
        if (value.isNotBlank()) {
            IconButton(onClick = onClear, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Clear $label time", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SubmittedView(onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("JazakAllahu khairan!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Thank you! The mosque has been sent for review. Once approved, everyone nearby will see it and its prayer times.",
            fontSize = 14.sp,
            color = CleanMinTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onDone, colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)) {
            Text("Done")
        }
    }
}
