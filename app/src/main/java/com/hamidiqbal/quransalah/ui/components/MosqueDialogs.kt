package com.hamidiqbal.quransalah.ui.components

import com.hamidiqbal.quransalah.data.quran.bismillahFor
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun MosqueDetailDialog(
    mosque: Mosque,
    onDismiss: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    onSetDefaultClick: (() -> Unit)? = null,
    isDefault: Boolean = false
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(IslamicEmerald.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mosque,
                                contentDescription = null,
                                tint = IslamicEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = mosque.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${mosque.distanceKm} km away",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Address & Phone
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = IslamicEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = mosque.address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (mosque.contactPhone.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Phone,
                                    contentDescription = null,
                                    tint = IslamicEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = mosque.contactPhone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Daily Salah Iqamah Timings Table
                Text(
                    text = "Daily Salah & Iqamah Timings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IslamicEmerald
                )
                Spacer(modifier = Modifier.height(8.dp))

                TimingRow(name = "Fajr (فجر)", time = mosque.fajrTime)
                TimingRow(name = "Dhuhr (ظهر)", time = mosque.dhuhrTime)
                TimingRow(name = "Asr (عصر)", time = mosque.asrTime)
                TimingRow(name = "Maghrib (مغرب)", time = mosque.maghribTime)
                TimingRow(name = "Isha (عشاء)", time = mosque.ishaTime)
                TimingRow(name = "Jumu'ah 1st (جمعة)", time = mosque.jumuahTime1, isJumuah = true)
                if (mosque.jumuahTime2.isNotBlank()) {
                    TimingRow(name = "Jumu'ah 2nd", time = mosque.jumuahTime2, isJumuah = true)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Facilities
                Text(
                    text = "Mosque Facilities",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IslamicEmerald
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FacilityItem(
                        title = "Women Prayer",
                        available = mosque.hasWomenPrayerArea,
                        icon = Icons.Filled.Woman
                    )
                    FacilityItem(
                        title = "Wudu Area",
                        available = mosque.hasWuduFacility,
                        icon = Icons.Filled.WaterDrop
                    )
                    FacilityItem(
                        title = "Car Parking",
                        available = mosque.hasParking,
                        icon = Icons.Filled.LocalParking
                    )
                    FacilityItem(
                        title = "Wheelchair",
                        available = mosque.hasWheelchairAccess,
                        icon = Icons.Filled.Accessible
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons: Open Maps & Edit & Set as Default
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onSetDefaultClick != null) {
                        if (isDefault) {
                            FilledTonalButton(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    disabledContainerColor = CleanMinPrimaryContainer,
                                    disabledContentColor = CleanMinPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Current Default Mosque for Prayer", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onSetDefaultClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Set as Default Mosque for Prayer", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val mapsUri = if (mosque.mapsUrl.isNotBlank()) {
                                    Uri.parse(mosque.mapsUrl)
                                } else {
                                    Uri.parse("geo:0,0?q=${mosque.latitude},${mosque.longitude}(${Uri.encode(mosque.name)})")
                                }
                                val mapIntent = Intent(Intent.ACTION_VIEW, mapsUri)
                                try {
                                    context.startActivity(mapIntent)
                                } catch (e: Exception) {
                                    val browserIntent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://www.google.com/maps/search/?api=1&query=${mosque.latitude},${mosque.longitude}")
                                    )
                                    context.startActivity(browserIntent)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald)
                        ) {
                            Icon(imageVector = Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Directions / Maps", fontSize = 13.sp)
                        }

                        if (onEditClick != null) {
                            OutlinedButton(
                                onClick = onEditClick,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.MoreTime, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Add times", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimingRow(name: String, time: String, isJumuah: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = if (isJumuah) FontWeight.Bold else FontWeight.Normal,
            color = if (isJumuah) IslamicGold else MaterialTheme.colorScheme.onSurface
        )
        Surface(
            color = if (isJumuah) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = time,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isJumuah) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun RowScope.FacilityItem(title: String, available: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        modifier = Modifier.weight(1f),
        color = if (available) IslamicEmerald.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (available) IslamicEmerald else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (available) IslamicEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun AddEditMosqueDialog(
    existingMosque: Mosque? = null,
    managerEmail: String,
    onDismiss: () -> Unit,
    onSave: (Mosque) -> Unit
) {
    var name by remember { mutableStateOf(existingMosque?.name ?: "") }
    var address by remember { mutableStateOf(existingMosque?.address ?: "") }
    var mapsUrl by remember { mutableStateOf(existingMosque?.mapsUrl ?: "") }
    var phone by remember { mutableStateOf(existingMosque?.contactPhone ?: "") }
    var managerName by remember { mutableStateOf(existingMosque?.managerName ?: "Imam / Committee") }

    var fajrTime by remember { mutableStateOf(existingMosque?.fajrTime ?: "05:15 AM") }
    var dhuhrTime by remember { mutableStateOf(existingMosque?.dhuhrTime ?: "01:15 PM") }
    var asrTime by remember { mutableStateOf(existingMosque?.asrTime ?: "05:15 PM") }
    var maghribTime by remember { mutableStateOf(existingMosque?.maghribTime ?: "06:50 PM") }
    var ishaTime by remember { mutableStateOf(existingMosque?.ishaTime ?: "08:15 PM") }
    var jumuahTime1 by remember { mutableStateOf(existingMosque?.jumuahTime1 ?: "01:30 PM") }
    var jumuahTime2 by remember { mutableStateOf(existingMosque?.jumuahTime2 ?: "") }

    var hasWudu by remember { mutableStateOf(existingMosque?.hasWuduFacility ?: true) }
    var hasWomenArea by remember { mutableStateOf(existingMosque?.hasWomenPrayerArea ?: true) }
    var hasParking by remember { mutableStateOf(existingMosque?.hasParking ?: true) }
    var hasWheelchair by remember { mutableStateOf(existingMosque?.hasWheelchairAccess ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (existingMosque == null) "Register New Mosque" else "Manage Mosque & Salah Timings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = IslamicEmerald
                )
                Text(
                    text = "Authorized Mosque Manager Portal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Mosque Name *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosque_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Complete Address & Locality *") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mapsUrl,
                    onValueChange = { mapsUrl = it },
                    label = { Text("Google Maps Link (e.g. https://maps.app.goo.gl/...)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Contact Phone") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = managerName,
                        onValueChange = { managerName = it },
                        label = { Text("Manager Name") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Daily Salah Timings (Iqamah / Jama'at)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fajrTime,
                        onValueChange = { fajrTime = it },
                        label = { Text("Fajr") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dhuhrTime,
                        onValueChange = { dhuhrTime = it },
                        label = { Text("Dhuhr") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = asrTime,
                        onValueChange = { asrTime = it },
                        label = { Text("Asr") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = maghribTime,
                        onValueChange = { maghribTime = it },
                        label = { Text("Maghrib") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ishaTime,
                        onValueChange = { ishaTime = it },
                        label = { Text("Isha") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = jumuahTime1,
                        onValueChange = { jumuahTime1 = it },
                        label = { Text("Jumu'ah 1") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Facilities Available",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasWomenArea, onCheckedChange = { hasWomenArea = it })
                    Text("Women Prayer Area Available", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasWudu, onCheckedChange = { hasWudu = it })
                    Text("Wudu Facility Available", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasParking, onCheckedChange = { hasParking = it })
                    Text("Parking Facility Available", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasWheelchair, onCheckedChange = { hasWheelchair = it })
                    Text("Wheelchair Accessible Ramp", fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && address.isNotBlank()) {
                                val m = Mosque(
                                    id = existingMosque?.id ?: 0,
                                    name = name.trim(),
                                    address = address.trim(),
                                    mapsUrl = mapsUrl.trim(),
                                    fajrTime = fajrTime.trim(),
                                    dhuhrTime = dhuhrTime.trim(),
                                    asrTime = asrTime.trim(),
                                    maghribTime = maghribTime.trim(),
                                    ishaTime = ishaTime.trim(),
                                    jumuahTime1 = jumuahTime1.trim(),
                                    jumuahTime2 = jumuahTime2.trim(),
                                    contactPhone = phone.trim(),
                                    managerName = managerName.trim(),
                                    managerEmail = managerEmail,
                                    hasWuduFacility = hasWudu,
                                    hasWomenPrayerArea = hasWomenArea,
                                    hasParking = hasParking,
                                    hasWheelchairAccess = hasWheelchair
                                )
                                onSave(m)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicEmerald),
                        modifier = Modifier.testTag("save_mosque_btn")
                    ) {
                        Text("Save & Submit")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRejectDialog(
    mosqueName: String,
    onDismiss: () -> Unit,
    onConfirmReject: (reason: String) -> Unit
) {
    var reason by remember { mutableStateOf("Address or contact information could not be verified.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Reject Mosque Listing") },
        text = {
            Column {
                Text(text = "Specify rejection feedback for $mosqueName:")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for Rejection") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReject(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Reject Listing")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun FontSizeSettingsDialog(
    arabicSize: Float,
    translationSize: Float,
    showTransliteration: Boolean,
    showTranslation: Boolean = true,
    selectedArabicFont: com.hamidiqbal.quransalah.data.model.QuranArabicFont = com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK,
    onArabicChange: (Float) -> Unit,
    onTranslationChange: (Float) -> Unit,
    onArabicFontChange: (com.hamidiqbal.quransalah.data.model.QuranArabicFont) -> Unit = {},
    onToggleTransliteration: () -> Unit,
    onToggleTranslation: () -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Text & Reading Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary
                )
                Text(
                    text = "Configure Quran Arabic script, translations, and font sizes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Arabic Script Selector (4 options)
                Text(
                    text = "Arabic Calligraphy Style (4 Scripts)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.hamidiqbal.quransalah.data.model.QuranArabicFont.values().forEach { font ->
                        val isSelected = font == selectedArabicFont
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) CleanMinPrimary else CleanMinSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) CleanMinPrimary else CleanMinBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onArabicFontChange(font) }
                        ) {
                            Text(
                                text = when (font) {
                                    com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK -> "IndoPak"
                                    com.hamidiqbal.quransalah.data.model.QuranArabicFont.UTHMANI -> "Uthmani"
                                    com.hamidiqbal.quransalah.data.model.QuranArabicFont.AMIRI -> "Amiri"
                                    com.hamidiqbal.quransalah.data.model.QuranArabicFont.SCHEHERAZADE -> "Naskh"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Arabic font slider
                Text(
                    text = "Arabic Text Size: ${arabicSize.toInt()} sp",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Slider(
                    value = arabicSize,
                    onValueChange = onArabicChange,
                    valueRange = 22f..42f,
                    steps = 10,
                    modifier = Modifier.testTag("arabic_font_slider")
                )

                // Preview box
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bismillahFor(selectedArabicFont),
                        fontFamily = selectedArabicFont.getFontFamily(),
                        fontSize = arabicSize.sp,
                        color = CleanMinPrimary,
                        modifier = Modifier.padding(10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Show Translations Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Show Translations", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (showTranslation) "Displaying English, Urdu, or Hindi" else "Arabic text only (Pure Tilawat Book Page)",
                            fontSize = 11.sp,
                            color = CleanMinTextMuted
                        )
                    }
                    Switch(
                        checked = showTranslation,
                        onCheckedChange = { onToggleTranslation() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CleanMinPrimary)
                    )
                }

                if (showTranslation) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Translation font slider
                    Text(
                        text = "Translation Text Size: ${translationSize.toInt()} sp",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Slider(
                        value = translationSize,
                        onValueChange = onTranslationChange,
                        valueRange = 12f..24f,
                        steps = 6,
                        modifier = Modifier.testTag("translation_font_slider")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Show Phonetic Transliteration", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(text = "Pronunciation guide for non-Arabic readers", fontSize = 11.sp, color = CleanMinTextMuted)
                    }
                    Switch(
                        checked = showTransliteration,
                        onCheckedChange = { onToggleTransliteration() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CleanMinPrimary)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
                ) {
                    Text("Apply & Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
