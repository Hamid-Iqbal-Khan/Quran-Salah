package com.hamidiqbal.quransalah.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import com.hamidiqbal.quransalah.data.model.Mosque
import com.hamidiqbal.quransalah.data.model.UserLocation
import com.hamidiqbal.quransalah.ui.theme.*
import java.util.Calendar

/**
 * Unified Merged Hero Card for Salah & Mosque information.
 * Features:
 * 1. Top Section: Atmospheric night/twilight sky banner with live canvas silhouette of minarets & domes,
 *    unobstructed crescent moon & stars, Gregorian & Hijri dates,
 *    centered glassmorphic Next Salah badge with active countdown (e.g. Dhuhr),
 *    and a unified 5-prayer timings strip with active prayer highlight.
 * 2. Bottom Section: Default Mosque details (Name, Address, Distance, Location Chip)
 *    and Quick Actions: Directions and Nearby Mosques.
 * 3. Responsive, compact layout tuned for small and standard mobile screens.
 */
@Composable
fun DefaultMosqueCard(
    defaultMosque: Mosque?,
    userLocation: UserLocation,
    nearbyMosquesCount: Int,
    prayerTimes: DailyPrayerTimes? = null,
    showPrayerTimes: Boolean = true,
    onPrayerBannerClick: (() -> Unit)? = null,
    onDirectionsClick: (Mosque) -> Unit,
    onViewNearbyClick: () -> Unit,
    onLocationClick: () -> Unit,
    onQiblaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, CleanMinPrimary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .testTag("default_mosque_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ==========================================
            // 1. TOP SECTION: ATMOSPHERIC PRAYER BANNER
            // ==========================================
            if (showPrayerTimes) {
                AtmosphericPrayerBannerSection(
                    prayerTimes = prayerTimes,
                    defaultMosque = defaultMosque,
                    userLocation = userLocation,
                    onBannerClick = onPrayerBannerClick
                )
            }

            // ==========================================
            // 2. BOTTOM SECTION: MOSQUE INFO & ACTIONS
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Header: Mosque status badge + Clickable Location Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Default Mosque badge or Status label
                    Surface(
                        color = if (defaultMosque != null) CleanMinPrimaryContainer else CleanMinSurfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (defaultMosque != null) Icons.Filled.Star else Icons.Filled.Mosque,
                                contentDescription = null,
                                tint = if (defaultMosque != null) IslamicGold else CleanMinPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (defaultMosque != null) "DEFAULT MOSQUE" else "NO MOSQUE SELECTED",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Clickable City / Location Chip
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onLocationClick() }
                            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
                        color = CleanMinSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Near ${userLocation.cityName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CleanMinTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = CleanMinTextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                if (defaultMosque != null) {
                    // Mosque Name, Address & Distance Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = "Mosque",
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(9.dp))

                            Column {
                                Text(
                                    text = defaultMosque.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = defaultMosque.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CleanMinTextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // Where the prayer times above come from
                                Text(
                                    text = if (defaultMosque.hasOwnTimes) "🕌 Mosque's own jamaat times"
                                    else "🕒 Hanafi calculated times",
                                    color = if (defaultMosque.hasOwnTimes) CleanMinPrimary else CleanMinTextMuted,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Distance Badge
                        Surface(
                            color = CleanMinSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CleanMinBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NearMe,
                                    contentDescription = null,
                                    tint = CleanMinPrimary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${defaultMosque.distanceKm} km",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanMinPrimary
                                )
                            }
                        }
                    }
                } else {
                    // No default mosque selected prompt
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, CleanMinBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = CleanMinTextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Showing calculated prayer times",
                                    fontSize = 11.sp,
                                    color = CleanMinTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = false
                                )
                            }

                            TextButton(
                                onClick = onViewNearbyClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Set Mosque",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanMinPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons Row: Directions and Nearby Mosques
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Get Directions Button (if mosque exists)
                    if (defaultMosque != null) {
                        Button(
                            onClick = { onDirectionsClick(defaultMosque) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("default_mosque_directions_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Directions,
                                contentDescription = "Directions",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Directions",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Change Default / Browse Nearby Button
                        OutlinedButton(
                            onClick = onViewNearbyClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CleanMinPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("top_nearby_mosques_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NearMe,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (nearbyMosquesCount > 0) "Nearby ($nearbyMosquesCount)" else "Change Mosque",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        // Prominent Call-to-action when no default mosque is set
                        Button(
                            onClick = onViewNearbyClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_default_mosque_cta_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = IslamicGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (nearbyMosquesCount > 0) "Select Mosque ($nearbyMosquesCount nearby)" else "Find & Select Mosque",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Parses time strings like "05:15 AM", "01:15 PM", "13:15" into minutes from midnight [0, 1440).
 */
private fun parseTimeToMinutes(timeStr: String): Int {
    try {
        val clean = timeStr.trim().uppercase()
        val isPm = clean.contains("PM") || clean.endsWith("P")
        val isAm = clean.contains("AM") || clean.endsWith("A")
        val digits = clean.replace("[^0-9:]".toRegex(), "")
        val parts = digits.split(":")
        var hour = parts[0].toIntOrNull() ?: 12
        val minute = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0
        if (isPm && hour < 12) hour += 12
        if (isAm && hour == 12) hour = 0
        return hour * 60 + minute
    } catch (e: Exception) {
        return 0
    }
}

/**
 * Top atmospheric sky prayer times section of the merged hero card.
 * Features:
 * - Location-aware active Salah calculation (accurately computes next prayer such as Dhuhr at midday).
 * - Compact, sleek glassmorphic Next Salah badge with vibrant gold prayer name and live countdown.
 * - Unified 5-prayer timing strip in frosted container with highlighted active prayer.
 * - Unobstructed golden crescent moon and twinkling stars in the top-right open sky.
 */
@Composable
private fun AtmosphericPrayerBannerSection(
    prayerTimes: DailyPrayerTimes?,
    defaultMosque: Mosque?,
    userLocation: UserLocation,
    onBannerClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Current minutes from midnight evaluated in the user location's timezone
    val currentMinutes = remember(userLocation.timeZoneOffsetHours) {
        val offsetMillis = (userLocation.timeZoneOffsetHours * 3600 * 1000).toInt()
        val tz = java.util.SimpleTimeZone(offsetMillis, "LocationZone")
        val cal = Calendar.getInstance(tz)
        cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    // Displayed timings for the 5 daily prayers
    // prayerTimes already holds the mosque's own times where it has them, Hanafi times otherwise
    val fajrTimeStr = prayerTimes?.fajr?.takeIf { it.isNotBlank() } ?: defaultMosque?.fajrTime.orEmpty()
    val dhuhrTimeStr = prayerTimes?.dhuhr?.takeIf { it.isNotBlank() } ?: defaultMosque?.dhuhrTime.orEmpty()
    val asrTimeStr = prayerTimes?.asr?.takeIf { it.isNotBlank() } ?: defaultMosque?.asrTime.orEmpty()
    val maghribTimeStr = prayerTimes?.maghrib?.takeIf { it.isNotBlank() } ?: defaultMosque?.maghribTime.orEmpty()
    val ishaTimeStr = prayerTimes?.isha?.takeIf { it.isNotBlank() } ?: defaultMosque?.ishaTime.orEmpty()

    val displayedPrayers = listOf(
        "Fajr" to fajrTimeStr,
        "Dhuhr" to dhuhrTimeStr,
        "Asr" to asrTimeStr,
        "Maghrib" to maghribTimeStr,
        "Isha" to ishaTimeStr
    )

    val prayerMins = displayedPrayers.map { (name, timeStr) ->
        name to parseTimeToMinutes(timeStr)
    }

    // Determine the true upcoming next Salah based on current local time
    val nextUpcoming = prayerMins.firstOrNull { it.second > currentMinutes }
    val effectiveNextName = nextUpcoming?.first ?: "Fajr"

    // Determine current active Salah period (most recently started prayer)
    val effectiveCurrentName = prayerMins.lastOrNull { it.second <= currentMinutes }?.first ?: "Isha"

    val nextPrayerLower = effectiveNextName.lowercase()

    // Sky gradient transitions smoothly with the time of day / active prayer
    val skyColors = when {
        nextPrayerLower.contains("fajr") -> listOf(
            Color(0xFF0F172A),
            Color(0xFF1E293B),
            Color(0xFF334155),
            Color(0xFFD97706).copy(alpha = 0.55f)
        )
        nextPrayerLower.contains("dhuhr") -> listOf(
            Color(0xFF0D9488),
            Color(0xFF14B8A6),
            Color(0xFF2DD4BF),
            Color(0xFFFDE047).copy(alpha = 0.35f)
        )
        nextPrayerLower.contains("asr") -> listOf(
            Color(0xFF065F46),
            Color(0xFF059669),
            Color(0xFF10B981),
            Color(0xFFF59E0B).copy(alpha = 0.45f)
        )
        nextPrayerLower.contains("maghrib") -> listOf(
            Color(0xFF31103F),
            Color(0xFF581C87),
            Color(0xFF9D174D),
            Color(0xFFF97316)
        )
        else -> listOf(
            Color(0xFF07141E),
            Color(0xFF0E2535),
            Color(0xFF173747),
            Color(0xFF204838)
        )
    }

    // Subtle star twinkle animation
    val infiniteTransition = rememberInfiniteTransition(label = "bannerStars")
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bannerStarTwinkle"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(Brush.verticalGradient(skyColors))
            .then(if (onBannerClick != null) Modifier.clickable { onBannerClick() } else Modifier)
    ) {
        // 1. Live Canvas Background: Tessellation, Stars, Golden Moon, Silhouette
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height

            // Delicate Mashrabiya lattice in sky
            drawIslamicSkyTessellation(w, h, color = Color.White.copy(alpha = 0.06f))

            // Twinkling stars
            val starPositions = listOf(
                Offset(w * 0.10f, h * 0.18f),
                Offset(w * 0.24f, h * 0.12f),
                Offset(w * 0.46f, h * 0.16f),
                Offset(w * 0.70f, h * 0.13f),
                Offset(w * 0.88f, h * 0.22f),
                Offset(w * 0.62f, h * 0.08f),
                Offset(w * 0.94f, h * 0.10f)
            )
            starPositions.forEach { pos ->
                drawCircle(
                    color = Color.White.copy(alpha = starAlpha),
                    radius = 1.8.dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = Color(0xFFFEF08A).copy(alpha = starAlpha * 0.4f),
                    radius = 3.5.dp.toPx(),
                    center = pos
                )
            }

            // Glowing Golden Crescent Moon (positioned in top-right with unobstructed clearance)
            val moonCenter = Offset(w * 0.88f, h * 0.18f)
            val moonRadius = 15.dp.toPx()
            drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = 0.2f),
                radius = moonRadius * 1.7f,
                center = moonCenter
            )
            val moonPath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(moonCenter, moonRadius))
            }
            val moonCutPath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(moonCenter - Offset(4.dp.toPx(), 2.8.dp.toPx()), moonRadius * 0.88f))
            }
            val finalCrescent = Path().apply {
                op(moonPath, moonCutPath, PathOperation.Difference)
            }
            drawPath(finalCrescent, color = Color(0xFFFFFBEB))

            // Small star next to crescent
            drawStar(
                center = moonCenter + Offset(-10.dp.toPx(), -2.dp.toPx()),
                radius = 3.dp.toPx(),
                color = Color(0xFFFFFBEB)
            )

            // Mosque silhouette along bottom of sky
            drawMosqueSkyline(w = w, h = h)
        }

        // 2. Content Overlay: Dates and Prayer Times Strip with In-place Next Salah Indicator
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            // Top Row: Gregorian & Hijri Date (Left) with open sky on Right for the Moon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prayerTimes?.gregorianDate ?: "Saturday, 26 September 2026",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = prayerTimes?.hijriDate ?: "13 Rabi' al-Thani 1448 AH",
                        color = Color(0xFFFEF08A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false
                    )
                }

                // Dedicated open space on the right so the background Golden Crescent Moon shines clearly
                Spacer(modifier = Modifier.width(40.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prayer Times Horizontal Strip with inline Next Salah indicator inplace
            Surface(
                color = Color.Black.copy(alpha = 0.32f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    displayedPrayers.forEach { (name, rawTime) ->
                        val isNext = name.equals(effectiveNextName, ignoreCase = true)
                        val isCurrent = name.equals(effectiveCurrentName, ignoreCase = true)
                        val cleanTime = rawTime.replace(" AM", "a").replace(" PM", "p").replace("AM", "a").replace("PM", "p")

                        val targetBg = when {
                            isNext -> Color(0xFF10B981).copy(alpha = 0.90f) // Vibrant Emerald for Next
                            isCurrent -> Color(0xFF0F766E).copy(alpha = 0.85f) // Deep Teal/Emerald for Current
                            else -> Color.Transparent
                        }

                        val itemBg by animateColorAsState(
                            targetValue = targetBg,
                            animationSpec = tween(300),
                            label = "stripPrayerBg"
                        )

                        val itemWeight = if (isNext || isCurrent) 1.08f else 0.95f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(itemWeight)
                                .clip(RoundedCornerShape(10.dp))
                                .background(itemBg)
                                .then(
                                    when {
                                        isNext -> Modifier
                                            .border(1.dp, Color(0xFFFEF08A).copy(alpha = 0.90f), RoundedCornerShape(10.dp))
                                            .testTag("next_prayer_countdown_badge")
                                        isCurrent -> Modifier
                                            .border(1.dp, Color(0xFF5EEAD4).copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                                            .testTag("current_prayer_indicator_badge")
                                        else -> Modifier
                                    }
                                )
                                .padding(horizontal = 2.dp, vertical = 5.dp)
                        ) {
                            // Prayer Name with live dot indicator for current or next prayer
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isNext) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFEF08A))
                                    )
                                    Spacer(modifier = Modifier.width(2.5.dp))
                                } else if (isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF5EEAD4))
                                    )
                                    Spacer(modifier = Modifier.width(2.5.dp))
                                }

                                Text(
                                    text = name,
                                    fontSize = 10.sp,
                                    fontWeight = if (isNext || isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = when {
                                        isNext -> Color(0xFFFEF08A)
                                        isCurrent -> Color(0xFFCCFBF1)
                                        else -> Color.White.copy(alpha = 0.8f)
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // Prayer Time
                            Text(
                                text = cleanTime,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Inline Indicator inplace at the respective Salah
                            when {
                                isCurrent -> {
                                    Surface(
                                        color = Color(0xFF134E4A),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "Now",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF5EEAD4),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                isNext -> {
                                    Surface(
                                        color = Color(0xFF064E3B),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "Next",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFFEF08A),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                else -> {
                                    // Balanced empty placeholder to align column heights
                                    Spacer(modifier = Modifier.height(13.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
