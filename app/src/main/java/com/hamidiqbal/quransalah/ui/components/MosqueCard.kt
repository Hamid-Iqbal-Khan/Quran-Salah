package com.hamidiqbal.quransalah.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.MosqueStatus
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun MosqueCard(
    mosque: Mosque,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    onSetDefaultClick: (() -> Unit)? = null,
    isManagerView: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mosque_card_${mosque.id}")
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .border(
                width = if (mosque.isDefault) 1.8.dp else 1.dp,
                color = if (mosque.isDefault) CleanMinPrimary else CleanMinBorder,
                shape = RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (mosque.isDefault) CleanMinPrimaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Top Row: Mosque Name, Distance, Verification Badge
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CleanMinPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = "Mosque",
                            tint = CleanMinPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = mosque.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (mosque.isDefault) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = CleanMinPrimary,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = IslamicGold,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "DEFAULT",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = mosque.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = CleanMinTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                    }
                }

                // Distance Badge
                Surface(
                    color = CleanMinSurfaceVariant,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NearMe,
                            contentDescription = "Distance",
                            modifier = Modifier.size(12.dp),
                            tint = CleanMinPrimary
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

            // Manager or Admin Status Banner if not purely approved
            if (isManagerView || mosque.status != MosqueStatus.APPROVED) {
                Spacer(modifier = Modifier.height(10.dp))
                val (badgeColor, textColor, label) = when (mosque.status) {
                    MosqueStatus.APPROVED -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "Verified & Public")
                    MosqueStatus.PENDING -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "Pending review")
                    MosqueStatus.REJECTED -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "Rejected: ${mosque.rejectionReason}")
                }
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Timings Grid (Jama'at Iqamah Timings)
            Surface(
                color = CleanMinSurfaceVariant,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TimingPill(name = "Fajr", time = mosque.fajrTime)
                    TimingPill(name = "Dhuhr", time = mosque.dhuhrTime)
                    TimingPill(name = "Asr", time = mosque.asrTime)
                    TimingPill(name = "Maghrib", time = mosque.maghribTime)
                    TimingPill(name = "Isha", time = mosque.ishaTime)
                    TimingPill(name = "Jumu'ah", time = mosque.jumuahTime1, isHighlight = true)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Facilities Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mosque.hasWomenPrayerArea) {
                    FacilityChip(label = "Women Area", icon = Icons.Filled.Woman)
                }
                if (mosque.hasWuduFacility) {
                    FacilityChip(label = "Wudu", icon = Icons.Filled.WaterDrop)
                }
                if (mosque.hasParking) {
                    FacilityChip(label = "Parking", icon = Icons.Filled.LocalParking)
                }
                if (mosque.hasWheelchairAccess) {
                    FacilityChip(label = "Accessible", icon = Icons.Filled.Accessible)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Actions: "Open in Google Maps" + "Edit" (if manager)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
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
                            // Fallback to browser
                            val browserIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.google.com/maps/search/?api=1&query=${mosque.latitude},${mosque.longitude}")
                            )
                            context.startActivity(browserIntent)
                        }
                    },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("open_maps_btn_${mosque.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = "Maps",
                        modifier = Modifier.size(16.dp),
                        tint = CleanMinPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Open in Maps", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = CleanMinPrimary)
                }

                if (onEditClick != null) {
                    Button(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreTime,
                            contentDescription = "Add prayer times",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Update Timings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onSetDefaultClick != null) {
                            if (mosque.isDefault) {
                                FilledTonalButton(
                                    onClick = {},
                                    enabled = false,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        disabledContainerColor = CleanMinPrimaryContainer,
                                        disabledContentColor = CleanMinPrimary
                                    )
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Default", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onSetDefaultClick,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Set Default", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        TextButton(onClick = onClick) {
                            Text(text = "Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimingPill(
    name: String,
    time: String,
    isHighlight: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            fontSize = 10.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlight) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time.replace(" AM", "a").replace(" PM", "p"),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) IslamicAmber else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FacilityChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
