package com.hamidiqbal.quransalah.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.UserLocation
import com.hamidiqbal.quransalah.ui.theme.*

/**
 * Bottom Sheet displaying all mosques near the user's current/home location,
 * allowing instant filtering, map directions, and setting as Default Mosque.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyMosquesSheet(
    nearbyMosques: List<Mosque>,
    userLocation: UserLocation,
    defaultMosqueId: Long?,
    onSetDefaultMosque: (Mosque) -> Unit,
    onDirectionsClick: (Mosque) -> Unit,
    onLocationClick: () -> Unit,
    onDismiss: () -> Unit,
    onAddMosque: (() -> Unit)? = null,
    onAddTimes: ((Mosque) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var filterWomen by remember { mutableStateOf(false) }
    var filterParking by remember { mutableStateOf(false) }
    var filterWheelchair by remember { mutableStateOf(false) }

    val filteredList = remember(nearbyMosques, searchQuery, filterWomen, filterParking, filterWheelchair) {
        nearbyMosques.filter { mosque ->
            val matchesQuery = searchQuery.isBlank() ||
                    mosque.name.contains(searchQuery, ignoreCase = true) ||
                    mosque.address.contains(searchQuery, ignoreCase = true)
            val matchesWomen = !filterWomen || mosque.hasWomenPrayerArea
            val matchesParking = !filterParking || mosque.hasParking
            val matchesWheelchair = !filterWheelchair || mosque.hasWheelchairAccess
            matchesQuery && matchesWomen && matchesParking && matchesWheelchair
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("nearby_mosques_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
        ) {
            // Sheet Header: Title & Nearby/Home Location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nearby Mosques",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary
                    )
                    Text(
                        text = "Mosques sorted by distance from your location",
                        style = MaterialTheme.typography.bodySmall,
                        color = CleanMinTextMuted
                    )
                }

                // Location Chip
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onLocationClick() }
                        .border(1.dp, CleanMinPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                    color = CleanMinPrimaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = userLocation.cityName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search input field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nearby_mosque_search_input"),
                placeholder = { Text("Search by mosque name or locality...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = CleanMinPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanMinPrimary,
                    unfocusedBorderColor = CleanMinBorder
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = filterWomen,
                        onClick = { filterWomen = !filterWomen },
                        label = { Text("Women Area", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Woman, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CleanMinPrimaryContainer,
                            selectedLabelColor = CleanMinPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = filterParking,
                        onClick = { filterParking = !filterParking },
                        label = { Text("Parking", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.LocalParking, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CleanMinPrimaryContainer,
                            selectedLabelColor = CleanMinPrimary
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = filterWheelchair,
                        onClick = { filterWheelchair = !filterWheelchair },
                        label = { Text("Wheelchair Accessible", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Accessible, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CleanMinPrimaryContainer,
                            selectedLabelColor = CleanMinPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Anyone can add a mosque that's missing (sent to Admin for approval)
            if (onAddMosque != null) {
                OutlinedButton(
                    onClick = onAddMosque,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_mosque_btn")
                ) {
                    Icon(Icons.Filled.AddLocationAlt, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add a mosque that's not listed", color = CleanMinPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // List of Nearby Mosques
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.SearchOff,
                            contentDescription = null,
                            tint = CleanMinTextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (nearbyMosques.isEmpty()) "No mosques found near you yet — add the one you pray at!"
                            else "No mosques found matching criteria",
                            fontSize = 13.sp,
                            color = CleanMinTextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("nearby_mosques_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredList, key = { it.id }) { mosque ->
                        val isDefault = (defaultMosqueId != null && mosque.id == defaultMosqueId) || mosque.isDefault
                        NearbyMosqueItemCard(
                            mosque = mosque,
                            isDefault = isDefault,
                            onSetDefault = { onSetDefaultMosque(mosque) },
                            onDirectionsClick = { onDirectionsClick(mosque) },
                            onAddTimes = onAddTimes?.let { cb -> { cb(mosque) } }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual Mosque card in the Nearby Mosques sheet.
 * Displays:
 * - Mosque name
 * - Distance from user
 * - Address
 * - Salah timings (Fajr, Dhuhr, Asr, Maghrib, Isha, Jumu'ah)
 * - Map / Directions option
 * - Set as Default Mosque option
 */
@Composable
fun NearbyMosqueItemCard(
    mosque: Mosque,
    isDefault: Boolean,
    onSetDefault: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAddTimes: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isDefault) 1.8.dp else 1.dp,
                color = if (isDefault) CleanMinPrimary else CleanMinBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("nearby_mosque_item_${mosque.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isDefault) CleanMinPrimaryContainer.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Mosque Name & Distance Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = if (isDefault) CleanMinPrimary else CleanMinPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isDefault) Icons.Filled.Star else Icons.Filled.Mosque,
                                contentDescription = null,
                                tint = if (isDefault) IslamicGold else CleanMinPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = mosque.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isDefault) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = CleanMinPrimary,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "DEFAULT",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = mosque.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = CleanMinTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Distance Badge
                Surface(
                    color = CleanMinSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NearMe,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${mosque.distanceKm} km",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timings Row (Jama'at Iqamah Timings) — only when the mosque has its own times
            if (!mosque.hasOwnTimes) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CleanMinSurfaceVariant.copy(alpha = 0.85f))
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No jamaat times yet — Hanafi calculated times are used",
                        fontSize = 11.sp,
                        color = CleanMinTextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    if (onAddTimes != null) {
                        TextButton(onClick = onAddTimes) {
                            Text("Add times", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                        }
                    }
                }
            } else Surface(
                color = CleanMinSurfaceVariant.copy(alpha = 0.85f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TimingPillItem(name = "Fajr", time = mosque.fajrTime)
                    TimingPillItem(name = "Dhuhr", time = mosque.dhuhrTime)
                    TimingPillItem(name = "Asr", time = mosque.asrTime)
                    TimingPillItem(name = "Maghrib", time = mosque.maghribTime)
                    TimingPillItem(name = "Isha", time = mosque.ishaTime)
                    TimingPillItem(name = "Jumu'ah", time = mosque.jumuahTime1, isHighlight = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Facilities Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mosque.hasWomenPrayerArea) {
                    FacilityBadge("Women", Icons.Filled.Woman)
                }
                if (mosque.hasWuduFacility) {
                    FacilityBadge("Wudu", Icons.Filled.WaterDrop)
                }
                if (mosque.hasParking) {
                    FacilityBadge("Parking", Icons.Filled.LocalParking)
                }
                if (mosque.hasWheelchairAccess) {
                    FacilityBadge("Access", Icons.Filled.Accessible)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons: "Directions" & "Set as Default Mosque"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Directions Button
                OutlinedButton(
                    onClick = onDirectionsClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directions_btn_${mosque.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = "Directions",
                        tint = CleanMinPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Directions", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                }

                // Set as Default Button
                if (isDefault) {
                    Button(
                        onClick = { },
                        enabled = false,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = CleanMinPrimaryContainer,
                            disabledContentColor = CleanMinPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("is_default_btn_${mosque.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Current Default",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                    }
                } else {
                    Button(
                        onClick = onSetDefault,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("set_default_btn_${mosque.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = IslamicGold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Set as Default", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimingPillItem(
    name: String,
    time: String,
    isHighlight: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = name,
            fontSize = 9.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlight) IslamicGold else CleanMinTextMuted
        )
        Text(
            text = time.replace(" AM", "a").replace(" PM", "p"),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) IslamicAmber else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FacilityBadge(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(11.dp), tint = CleanMinTextMuted)
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = label, fontSize = 9.sp, color = CleanMinTextMuted)
        }
    }
}
