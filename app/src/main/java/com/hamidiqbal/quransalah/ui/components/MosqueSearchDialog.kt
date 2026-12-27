package com.hamidiqbal.quransalah.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel

/**
 * Full-screen mosque search. Looks in the app's own list first (mosques already loaded around you and
 * approved user-added ones); when nothing matches it searches online around your location
 * (your phone's map search and OpenStreetMap). The last resort opens the same search in Google Maps.
 */
@Composable
fun MosqueSearchDialog(
    salahViewModel: SalahViewModel,
    initialQuery: String = "",
    onDismiss: () -> Unit,
    onAddTimes: (Mosque) -> Unit,
    onAddMosque: () -> Unit
) {
    val context = LocalContext.current
    val state by salahViewModel.mosqueSearch.collectAsState()
    val location by salahViewModel.userLocation.collectAsState()
    var text by remember { mutableStateOf(initialQuery) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        salahViewModel.searchMosques(initialQuery)
        if (initialQuery.isBlank()) runCatching { focus.requestFocus() }
    }
    DisposableEffect(Unit) { onDispose { salahViewModel.clearMosqueSearch() } }

    fun close() {
        salahViewModel.clearMosqueSearch()
        onDismiss()
    }

    Dialog(
        onDismissRequest = { close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Search bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 4.dp)
                ) {
                    IconButton(onClick = { close() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = {
                            text = it
                            salahViewModel.searchMosques(it)
                        },
                        placeholder = { Text("Search mosque by name…") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (text.isNotEmpty()) {
                                IconButton(onClick = {
                                    text = ""
                                    salahViewModel.searchMosques("")
                                }) { Icon(Icons.Filled.Close, contentDescription = "Clear") }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            keyboard?.hide()
                            salahViewModel.searchMosquesOnline()
                        }),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focus)
                    )
                }
                Text(
                    text = "Near ${location.cityName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 64.dp, bottom = 6.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.query.isBlank()) {
                        item {
                            HintText("Type a mosque name, e.g. \"Alamgir Masjid\". We look in the app first, then online around you.")
                        }
                    } else {
                        // 1. In the app
                        if (state.inApp.isNotEmpty()) {
                            item { SectionLabel("In the app", Icons.Filled.Mosque) }
                            items(state.inApp, key = { "a${it.id}" }) { m ->
                                SearchResultCard(
                                    mosque = m,
                                    sourceLabel = if (m.remoteId.isNotBlank()) "Added by users" else "Map",
                                    onChoose = { salahViewModel.chooseSearchResult(m) { close() } },
                                    onDirections = { salahViewModel.openMapsDirections(context, m) },
                                    onAddTimes = if (!m.hasOwnTimes) ({ onAddTimes(m) }) else null
                                )
                            }
                            if (!state.onlineSearched && !state.searchingOnline) {
                                item {
                                    OutlinedButton(
                                        onClick = { salahViewModel.searchMosquesOnline() },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.TravelExplore, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Not the one? Search online")
                                    }
                                }
                            }
                        }

                        // 2. Online
                        if (state.searchingOnline) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = CleanMinPrimary)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        if (state.inApp.isEmpty()) "Not in the app yet — searching online near you…"
                                        else "Searching online near you…",
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        if (state.online.isNotEmpty()) {
                            item { SectionLabel("Found online", Icons.Filled.Public) }
                            items(state.online, key = { "o${it.id}" }) { m ->
                                SearchResultCard(
                                    mosque = m,
                                    sourceLabel = "Online",
                                    onChoose = { salahViewModel.chooseSearchResult(m) { close() } },
                                    onDirections = { salahViewModel.openMapsDirections(context, m) },
                                    onAddTimes = {
                                        salahViewModel.chooseSearchResult(m) { saved -> onAddTimes(saved) }
                                    }
                                )
                            }
                        }
                        if (state.onlineSearched && state.online.isEmpty() && state.inApp.isEmpty()) {
                            item { HintText("No mosque named \"${state.query}\" found near ${location.cityName}.") }
                        }

                        // 3. Last resort: Google Maps, or add it yourself
                        if (state.onlineSearched || state.inApp.isEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val q = Uri.encode(state.query)
                                            val geo = Uri.parse("geo:${location.latitude},${location.longitude}?q=$q")
                                            val ok = runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, geo).setPackage("com.google.android.apps.maps"))
                                            }.isSuccess
                                            if (!ok) runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://www.google.com/maps/search/$q/@${location.latitude},${location.longitude},14z")
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Search \"${state.query}\" in Google Maps", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    TextButton(onClick = onAddMosque, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Filled.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Still missing? Add it to the app")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        Icon(icon, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanMinPrimary, letterSpacing = 1.sp)
    }
}

@Composable
private fun HintText(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 16.dp)
    )
}

@Composable
private fun SearchResultCard(
    mosque: Mosque,
    sourceLabel: String,
    onChoose: () -> Unit,
    onDirections: () -> Unit,
    onAddTimes: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .size(40.dp)
                        .background(CleanMinPrimaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Mosque, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(mosque.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (mosque.address.isNotBlank()) {
                        Text(
                            mosque.address,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${mosque.distanceKm} km • $sourceLabel • " +
                            if (mosque.hasOwnTimes) "has jamaat times" else "Hanafi times",
                        fontSize = 11.sp,
                        color = CleanMinPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onChoose,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("My mosque", fontSize = 13.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDirections,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp), tint = CleanMinPrimary)
                    Spacer(Modifier.width(4.dp))
                    Text("Directions", fontSize = 13.sp, color = CleanMinPrimary, maxLines = 1)
                }
            }
            if (onAddTimes != null) {
                TextButton(onClick = onAddTimes, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Icon(Icons.Filled.MoreTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFB45309))
                    Spacer(Modifier.width(4.dp))
                    Text("Add this mosque's jamaat times", fontSize = 12.sp, color = Color(0xFFB45309))
                }
            }
        }
    }
}
