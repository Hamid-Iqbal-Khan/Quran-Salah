@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hamidiqbal.quransalah.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.data.shop.ShopOutlet
import com.hamidiqbal.quransalah.data.shop.ShopStore
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel
import kotlinx.coroutines.launch
import java.util.Locale

fun formatKm(km: Double): String = when {
    km < 1 -> "${(km * 1000).toInt().coerceAtLeast(50) / 50 * 50} m"
    km < 10 -> String.format(Locale.US, "%.1f km", km)
    else -> "${km.toInt()} km"
}

/** Reads "lat, lng" or a full Google Maps link (…@17.38,78.48… / …q=17.38,78.48…). */
fun parseLatLng(text: String): Pair<Double, Double>? {
    val m = Regex("(-?\\d{1,2}\\.\\d{3,})\\s*,\\s*(-?\\d{1,3}\\.\\d{3,})").find(text) ?: return null
    val lat = m.groupValues[1].toDoubleOrNull() ?: return null
    val lng = m.groupValues[2].toDoubleOrNull() ?: return null
    return if (lat in -90.0..90.0 && lng in -180.0..180.0) lat to lng else null
}

/** Small card in the "Stores near you" row. */
@Composable
fun OutletCard(outlet: ShopOutlet, distanceKm: Double?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .background(CleanMinPrimaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Storefront, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(8.dp))
                if (distanceKm != null) {
                    Surface(color = CleanMinSurfaceVariant, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            formatKm(distanceKm),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(outlet.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                outlet.address.ifBlank { "Tap for directions" },
                fontSize = 11.sp,
                color = CleanMinTextSecondary,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Directions / call buttons used on the store page and on products. */
@Composable
fun OutletActions(outlet: ShopOutlet) {
    val context = LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                val nav = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${outlet.latitude},${outlet.longitude}"))
                    .setPackage("com.google.android.apps.maps")
                runCatching { context.startActivity(nav) }
                    .onFailure { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(outlet.mapsUrl))) } }
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Directions", fontSize = 13.sp)
        }
        if (outlet.phone.isNotBlank()) {
            OutlinedButton(
                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${outlet.phone}"))) } },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = CleanMinPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Call", fontSize = 13.sp, color = CleanMinPrimary)
            }
        }
    }
}

/** Admin: add or edit a physical store with its location. */
@Composable
fun StoreEditorDialog(initial: ShopOutlet?, salahViewModel: SalahViewModel?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var address by remember { mutableStateOf(initial?.address.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var hours by remember { mutableStateOf(initial?.hours.orEmpty()) }
    var lat by remember { mutableStateOf(initial?.latitude) }
    var lng by remember { mutableStateOf(initial?.longitude) }
    var linkText by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val detecting by (salahViewModel?.isDetectingLocation ?: remember { kotlinx.coroutines.flow.MutableStateFlow(false) }).collectAsState()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text(
                        if (initial == null) "Add store" else "Edit store",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (initial != null) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFB91C1C))
                        }
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(name, { name = it.take(80) }, label = { Text("Store name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it.take(200) }, label = { Text("Address") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18) },
                        label = { Text("Phone") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(hours, { hours = it.take(80) }, label = { Text("Opening hours") }, placeholder = { Text("e.g. 10 am – 9 pm, Fri closed 1–2:30") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())

                    Text("Location *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(color = CleanMinSurfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                if (lat != null && lng != null) String.format(Locale.US, "📍 %.5f, %.5f", lat, lng) else "No location yet",
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            if (salahViewModel != null) {
                                OutlinedButton(
                                    onClick = {
                                        salahViewModel.detectDeviceLocation { ok ->
                                            if (ok) {
                                                val loc = salahViewModel.userLocation.value
                                                lat = loc.latitude
                                                lng = loc.longitude
                                            } else Toast.makeText(context, "Couldn't get your location. Is location turned on?", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    enabled = !detecting,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (detecting) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                    else Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("I'm at the store — use my location")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = linkText,
                                onValueChange = {
                                    linkText = it
                                    parseLatLng(it)?.let { (a, b) -> lat = a; lng = b }
                                },
                                label = { Text("…or paste a Google Maps link / \"lat, lng\"") },
                                supportingText = {
                                    Text(
                                        if (linkText.isNotBlank() && parseLatLng(linkText) == null)
                                            "Couldn't read coordinates. Open the place in Google Maps, long-press the pin and copy the numbers."
                                        else "Tip: in Google Maps, long-press the store's pin to copy its coordinates."
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    error?.let { Text(it, color = Color(0xFFB91C1C), fontSize = 13.sp) }
                    Spacer(Modifier.height(8.dp))
                }
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Button(
                        onClick = {
                            val la = lat ?: return@Button
                            val ln = lng ?: return@Button
                            saving = true
                            scope.launch {
                                val err = ShopStore.saveOutlet(
                                    ShopOutlet(
                                        id = initial?.id.orEmpty(),
                                        name = name.trim(),
                                        address = address.trim(),
                                        latitude = la,
                                        longitude = ln,
                                        phone = phone.trim(),
                                        hours = hours.trim()
                                    )
                                )
                                saving = false
                                if (err == null) {
                                    Toast.makeText(context, "Store saved", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                } else error = err
                            }
                        },
                        enabled = name.isNotBlank() && lat != null && lng != null && !saving,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp)
                    ) {
                        if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Save store", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (confirmDelete && initial != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this store?") },
            text = { Text("\"${initial.name}\" will be removed for everyone. Products stay in the shop. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        val err = ShopStore.deleteOutlet(initial)
                        if (err == null) onDismiss() else error = err
                    }
                }) { Text("Delete", color = Color(0xFFB91C1C)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
