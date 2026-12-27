package com.hamidiqbal.quransalah.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import com.hamidiqbal.quransalah.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dynamic Atmospheric Islamic Mosque Skyline Canvas
 * Draws domes, minarets with crescent finials, glowing crescent moon, and twilight stars.
 */
@Composable
fun IslamicMosqueSkylineHeader(
    prayerTimes: DailyPrayerTimes,
    onPrayerBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nextPrayer = prayerTimes.nextPrayerName.lowercase()

    // Sky gradient changes based on current prayer time of day
    val skyColors = when {
        nextPrayer.contains("fajr") -> listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155), Color(0xFFD97706).copy(alpha = 0.6f))
        nextPrayer.contains("dhuhr") -> listOf(Color(0xFF0D9488), Color(0xFF14B8A6), Color(0xFF2DD4BF), Color(0xFFFDE047).copy(alpha = 0.4f))
        nextPrayer.contains("asr") -> listOf(Color(0xFF065F46), Color(0xFF059669), Color(0xFF10B981), Color(0xFFF59E0B).copy(alpha = 0.5f))
        nextPrayer.contains("maghrib") -> listOf(Color(0xFF31103F), Color(0xFF581C87), Color(0xFF9D174D), Color(0xFFF97316))
        else -> listOf(Color(0xFF06141D), Color(0xFF0F2938), Color(0xFF1B3D2F), Color(0xFF2D5A27))
    }

    // Subtle star twinkle animation
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTwinkle"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .border(1.2.dp, CleanMinBorder, RoundedCornerShape(28.dp))
            .clickable { onPrayerBannerClick() }
            .testTag("islamic_mosque_skyline_header"),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Brush.verticalGradient(skyColors))
        ) {
            // 1. Canvas Layer: Stars, Crescent Moon, and Mosque Architecture Silhouette
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle Islamic Geometric Mashrabiya lattice in sky
                drawIslamicSkyTessellation(w, h, color = Color.White.copy(alpha = 0.07f))

                // Twinkling stars in the night/dawn sky
                val starPositions = listOf(
                    Offset(w * 0.12f, h * 0.18f),
                    Offset(w * 0.28f, h * 0.12f),
                    Offset(w * 0.45f, h * 0.22f),
                    Offset(w * 0.72f, h * 0.15f),
                    Offset(w * 0.88f, h * 0.26f),
                    Offset(w * 0.62f, h * 0.08f),
                    Offset(w * 0.94f, h * 0.10f)
                )
                starPositions.forEach { pos ->
                    drawCircle(
                        color = Color.White.copy(alpha = starAlpha),
                        radius = 2.dp.toPx(),
                        center = pos
                    )
                    drawCircle(
                        color = Color(0xFFFEF08A).copy(alpha = starAlpha * 0.4f),
                        radius = 4.dp.toPx(),
                        center = pos
                    )
                }

                // Glowing Golden Crescent Moon
                val moonCenter = Offset(w * 0.85f, h * 0.28f)
                val moonRadius = 20.dp.toPx()
                // Outer glow
                drawCircle(
                    color = Color(0xFFFEF08A).copy(alpha = 0.2f),
                    radius = moonRadius * 1.8f,
                    center = moonCenter
                )
                // Main crescent path
                val moonPath = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(moonCenter, moonRadius))
                }
                val moonCutPath = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(moonCenter - Offset(6.dp.toPx(), 4.dp.toPx()), moonRadius * 0.88f))
                }
                val finalCrescent = Path().apply {
                    op(moonPath, moonCutPath, PathOperation.Difference)
                }
                drawPath(finalCrescent, color = Color(0xFFFFFBEB))

                // Small 5-point star next to the crescent
                drawStar(
                    center = moonCenter + Offset(-14.dp.toPx(), -2.dp.toPx()),
                    radius = 4.dp.toPx(),
                    color = Color(0xFFFFFBEB)
                )

                // 2. Mosque Silhouette Skyline at the bottom
                drawMosqueSkyline(w = w, h = h)
            }

            // 2. Content Overlay: Greeting, Hijri Date, Next Prayer Status
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Greetings & Hijri Date Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Surface(
                            color = Color.Black.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "✨ ${prayerTimes.hijriDate}",
                                color = Color(0xFFFEF08A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Next Prayer Countdown Chip
                    Surface(
                        color = Color.White.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(50),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${prayerTimes.nextPrayerName}: ${prayerTimes.timeRemaining}",
                                color = CleanMinPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom Row: Today's 5 Prayer Quick Glance
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val prayers = listOf(
                        "Fajr" to prayerTimes.fajr,
                        "Dhuhr" to prayerTimes.dhuhr,
                        "Asr" to prayerTimes.asr,
                        "Maghrib" to prayerTimes.maghrib,
                        "Isha" to prayerTimes.isha
                    )

                    prayers.forEach { (name, time) ->
                        val isNext = prayerTimes.nextPrayerName.equals(name, ignoreCase = true)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = name,
                                fontSize = 9.sp,
                                color = if (isNext) Color(0xFFFEF08A) else Color.White.copy(alpha = 0.8f),
                                fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.Normal
                            )
                            Text(
                                text = time,
                                fontSize = 10.sp,
                                color = if (isNext) Color.White else Color.White.copy(alpha = 0.95f),
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws an authentic 5-point star on the canvas
 */
internal fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val points = 5
    val innerRadius = radius * 0.45f
    val angleStep = Math.PI / points
    var angle = -Math.PI / 2

    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    drawPath(path, color = color)
}

/**
 * Draws Islamic Mosque Architecture Silhouette with multiple minarets, main grand dome, and side arches
 */
internal fun DrawScope.drawMosqueSkyline(w: Float, h: Float) {
    val silhouetteColor = Color(0x35000000)
    val path = Path()

    val groundY = h
    path.moveTo(0f, groundY)

    // Left Minaret 1
    path.lineTo(w * 0.04f, groundY)
    path.lineTo(w * 0.04f, h * 0.45f)
    // Left Minaret Balcony
    path.lineTo(w * 0.02f, h * 0.45f)
    path.lineTo(w * 0.02f, h * 0.43f)
    path.lineTo(w * 0.05f, h * 0.43f)
    path.lineTo(w * 0.05f, h * 0.32f)
    // Left Minaret Spire & Finial
    path.lineTo(w * 0.06f, h * 0.24f)
    path.lineTo(w * 0.07f, h * 0.32f)
    path.lineTo(w * 0.07f, h * 0.43f)
    path.lineTo(w * 0.10f, h * 0.43f)
    path.lineTo(w * 0.10f, h * 0.45f)
    path.lineTo(w * 0.08f, h * 0.45f)
    path.lineTo(w * 0.08f, h * 0.70f)

    // Small Left Dome
    path.cubicTo(
        w * 0.08f, h * 0.58f,
        w * 0.22f, h * 0.58f,
        w * 0.22f, h * 0.70f
    )

    // Central Grand Dome
    val domeLeft = w * 0.35f
    val domeRight = w * 0.65f
    val domeApex = h * 0.40f

    path.lineTo(domeLeft, h * 0.68f)
    // Pointed Islamic Arch / Dome curvature
    path.cubicTo(
        domeLeft + w * 0.03f, h * 0.50f,
        w * 0.46f, domeApex + h * 0.02f,
        w * 0.50f, domeApex
    )
    path.cubicTo(
        w * 0.54f, domeApex + h * 0.02f,
        domeRight - w * 0.03f, h * 0.50f,
        domeRight, h * 0.68f
    )

    // Right Small Dome
    path.lineTo(w * 0.78f, h * 0.70f)
    path.cubicTo(
        w * 0.78f, h * 0.58f,
        w * 0.92f, h * 0.58f,
        w * 0.92f, h * 0.70f
    )

    // Right Minaret
    path.lineTo(w * 0.92f, h * 0.45f)
    path.lineTo(w * 0.90f, h * 0.45f)
    path.lineTo(w * 0.90f, h * 0.43f)
    path.lineTo(w * 0.93f, h * 0.43f)
    path.lineTo(w * 0.93f, h * 0.32f)
    path.lineTo(w * 0.94f, h * 0.24f) // Spire
    path.lineTo(w * 0.95f, h * 0.32f)
    path.lineTo(w * 0.95f, h * 0.43f)
    path.lineTo(w * 0.98f, h * 0.43f)
    path.lineTo(w * 0.98f, h * 0.45f)
    path.lineTo(w * 0.96f, h * 0.45f)
    path.lineTo(w * 0.96f, groundY)

    path.lineTo(w, groundY)
    path.close()

    drawPath(path, color = silhouetteColor)
}

/**
 * 8-pointed Islamic Star (Khatam Sulayman) Geometric Medallion Canvas
 */
@Composable
fun IslamicEightPointStar(
    modifier: Modifier = Modifier,
    color: Color = CleanMinPrimary,
    strokeWidth: Float = 2f
) {
    Canvas(modifier = modifier) {
        val size = size.minDimension
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = size / 2f * 0.85f

        // Draw two overlapping rotated squares to form authentic 8-point Islamic star
        rotate(0f, pivot = center) {
            val halfSide = radius * 0.707f
            drawRect(
                color = color,
                topLeft = Offset(center.x - halfSide, center.y - halfSide),
                size = Size(halfSide * 2, halfSide * 2),
                style = Stroke(width = strokeWidth.dp.toPx())
            )
        }

        rotate(45f, pivot = center) {
            val halfSide = radius * 0.707f
            drawRect(
                color = color,
                topLeft = Offset(center.x - halfSide, center.y - halfSide),
                size = Size(halfSide * 2, halfSide * 2),
                style = Stroke(width = strokeWidth.dp.toPx())
            )
        }

        drawCircle(
            color = color.copy(alpha = 0.3f),
            radius = radius * 0.35f,
            center = center
        )
    }
}

/**
 * Meaningful Daily Quran Ayah of the Day with Illumination frame
 */
@Composable
fun DailyAyahVisualCard(
    onReadSurah: (Int, Int) -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, CleanMinBorder, RoundedCornerShape(24.dp))
            .testTag("daily_ayah_visual_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header with 8-point Islamic Star
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IslamicEightPointStar(
                        modifier = Modifier.size(24.dp),
                        color = CleanMinPrimary,
                        strokeWidth = 1.5f
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "VERSE OF THE DAY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Surah Al-Baqarah (2:152)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = CleanMinPrimaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.size(32.dp).clickable { onShare() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = CleanMinPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Ornate Arabic Text Container with Calligraphy styling and Illuminated Manuscript Tazhib
            Surface(
                color = CleanMinSurfaceVariant,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle background rosette watermark
                    IslamicArabesqueRosette(
                        modifier = Modifier
                            .size(150.dp)
                            .align(Alignment.Center),
                        color = CleanMinPrimary,
                        alpha = 0.08f
                    )

                    // Corner arabesque accents
                    IslamicCornerArabesque(
                        modifier = Modifier.align(Alignment.TopStart).padding(3.dp),
                        color = CleanMinPrimary,
                        alpha = 0.35f,
                        corner = CornerPosition.TOP_LEFT,
                        sizeDp = 24f
                    )
                    IslamicCornerArabesque(
                        modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
                        color = CleanMinPrimary,
                        alpha = 0.35f,
                        corner = CornerPosition.TOP_RIGHT,
                        sizeDp = 24f
                    )
                    IslamicCornerArabesque(
                        modifier = Modifier.align(Alignment.BottomStart).padding(3.dp),
                        color = CleanMinPrimary,
                        alpha = 0.35f,
                        corner = CornerPosition.BOTTOM_LEFT,
                        sizeDp = 24f
                    )
                    IslamicCornerArabesque(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
                        color = CleanMinPrimary,
                        alpha = 0.35f,
                        corner = CornerPosition.BOTTOM_RIGHT,
                        sizeDp = 24f
                    )

                    Text(
                        text = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "“So remember Me; I will remember you. And be grateful to Me and do not deny Me.”",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = CleanMinTextPrimary,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Topic: Remembrance & Gratitude (Dhikr)",
                    fontSize = 11.sp,
                    color = CleanMinTextMuted
                )

                TextButton(
                    onClick = { onReadSurah(2, 152) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Read in Quran", color = CleanMinPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = CleanMinPrimary)
                }
            }
        }
    }
}

/**
 * Interactive Tasbih & Dhikr Quick Counter Card with Haptic Tap Visual
 */
@Composable
fun InteractiveTasbihCounterCard(
    modifier: Modifier = Modifier
) {
    var count by remember { mutableIntStateOf(0) }
    val targetCount = 33
    var dhikrIndex by remember { mutableIntStateOf(0) }

    val dhikrPhrases = listOf(
        "سُبْحَانَ اللَّهِ" to "SubhanAllah (Glory be to Allah)",
        "الْحَمْدُ لِلَّهِ" to "Alhamdulillah (All praise is for Allah)",
        "اللَّهُ أَكْبَرُ" to "Allahu Akbar (Allah is the Greatest)",
        "لَا إِلٰهَ إِلَّا اللَّهُ" to "La ilaha illallah (None worthy of worship but Allah)",
        "أَسْتَغْفِرُ اللَّهَ" to "Astaghfirullah (I seek forgiveness from Allah)"
    )

    val currentDhikr = dhikrPhrases[dhikrIndex]
    val progress = (count % targetCount).toFloat() / targetCount

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, CleanMinBorder, RoundedCornerShape(24.dp))
            .testTag("tasbih_counter_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CleanMinPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Adjust,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DAILY DHIKR & TASBIH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = CleanMinPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Tap bead ring to count",
                            fontSize = 12.sp,
                            color = CleanMinTextMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Switch Dhikr phrase button
                OutlinedButton(
                    onClick = {
                        dhikrIndex = (dhikrIndex + 1) % dhikrPhrases.size
                        count = 0
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Text("Change", fontSize = 11.sp, color = CleanMinPrimary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Interactive Tap Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = currentDhikr.first,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Rtl),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = currentDhikr.second,
                        fontSize = 11.5.sp,
                        color = CleanMinTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Target: 33 • Completed: ${count / targetCount}",
                        fontSize = 11.sp,
                        color = CleanMinTextMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Circular Tap Button with live progress ring and Islamic rosette halo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .clickable {
                            count++
                        }
                ) {
                    // Subtle geometric rosette halo
                    IslamicArabesqueRosette(
                        modifier = Modifier.fillMaxSize(),
                        color = CleanMinPrimary,
                        alpha = 0.16f
                    )

                    // Circular Progress Canvas
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        drawCircle(
                            color = CleanMinSurfaceVariant.copy(alpha = 0.7f),
                            radius = size.minDimension / 2f,
                            style = Stroke(width = 5.dp.toPx())
                        )
                        drawArc(
                            color = CleanMinPrimary,
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${count % targetCount}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "/$targetCount",
                            fontSize = 10.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }
            }
        }
    }
}

/**
 * Meaningful Islamic Spiritual Daily Goals & Check-in Tracker
 */
@Composable
fun IslamicDailyDeedsWidget(
    modifier: Modifier = Modifier
) {
    var fajrDone by remember { mutableStateOf(true) }
    var dhuhrDone by remember { mutableStateOf(true) }
    var asrDone by remember { mutableStateOf(false) }
    var maghribDone by remember { mutableStateOf(false) }
    var ishaDone by remember { mutableStateOf(false) }
    var quranReadDone by remember { mutableStateOf(true) }

    val completedCount = listOf(fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone, quranReadDone).count { it }
    val totalGoals = 6

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, CleanMinBorder, RoundedCornerShape(24.dp))
            .testTag("islamic_daily_deeds_widget"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CleanMinPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DAILY DEEN CHECKLIST",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "$completedCount of $totalGoals completed today",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { completedCount.toFloat() / totalGoals },
                    color = CleanMinPrimary,
                    trackColor = CleanMinSurfaceVariant,
                    modifier = Modifier
                        .width(70.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick 5 Salah checklist chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DeedSalahChip(name = "Fajr", isDone = fajrDone, onToggle = { fajrDone = !fajrDone }, modifier = Modifier.weight(1f))
                DeedSalahChip(name = "Dhuhr", isDone = dhuhrDone, onToggle = { dhuhrDone = !dhuhrDone }, modifier = Modifier.weight(1f))
                DeedSalahChip(name = "Asr", isDone = asrDone, onToggle = { asrDone = !asrDone }, modifier = Modifier.weight(1f))
                DeedSalahChip(name = "Maghrib", isDone = maghribDone, onToggle = { maghribDone = !maghribDone }, modifier = Modifier.weight(1f))
                DeedSalahChip(name = "Isha", isDone = ishaDone, onToggle = { ishaDone = !ishaDone }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quran Tilawat goal pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (quranReadDone) CleanMinPrimaryContainer.copy(alpha = 0.5f) else CleanMinSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (quranReadDone) CleanMinPrimary else CleanMinBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { quranReadDone = !quranReadDone }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (quranReadDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = null,
                            tint = if (quranReadDone) CleanMinPrimary else CleanMinTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Daily Quran Tilawat (Recited 1+ Ruku / Juz)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = if (quranReadDone) "Completed" else "Mark Done",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (quranReadDone) CleanMinPrimary else CleanMinTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun DeedSalahChip(
    name: String,
    isDone: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isDone) CleanMinPrimary else CleanMinSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDone) CleanMinPrimary else CleanMinBorder),
        modifier = modifier.clickable { onToggle() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
        ) {
            Icon(
                imageVector = if (isDone) Icons.Filled.Check else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (isDone) Color.White else CleanMinTextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = name,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Corner position for Islamic Arabesque illumination brackets
 */
enum class CornerPosition {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

/**
 * Ornate Islamic Arabesque Corner Bracket
 * Draws traditional manuscript illumination framing lines with pointed arches and star flourishes.
 */
@Composable
fun IslamicCornerArabesque(
    modifier: Modifier = Modifier,
    color: Color = CleanMinPrimary,
    alpha: Float = 0.28f,
    corner: CornerPosition = CornerPosition.TOP_LEFT,
    sizeDp: Float = 32f
) {
    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val effectiveColor = color.copy(alpha = alpha)
        val strokeW = 1.2.dp.toPx()

        rotate(
            degrees = when (corner) {
                CornerPosition.TOP_LEFT -> 0f
                CornerPosition.TOP_RIGHT -> 90f
                CornerPosition.BOTTOM_RIGHT -> 180f
                CornerPosition.BOTTOM_LEFT -> 270f
            },
            pivot = Offset(w / 2f, h / 2f)
        ) {
            // Corner outer framing border
            drawLine(
                color = effectiveColor,
                start = Offset(0f, 0f),
                end = Offset(w, 0f),
                strokeWidth = strokeW
            )
            drawLine(
                color = effectiveColor,
                start = Offset(0f, 0f),
                end = Offset(0f, h),
                strokeWidth = strokeW
            )

            // Inner framing line
            drawLine(
                color = effectiveColor.copy(alpha = alpha * 0.7f),
                start = Offset(3.dp.toPx(), 3.dp.toPx()),
                end = Offset(w * 0.85f, 3.dp.toPx()),
                strokeWidth = strokeW * 0.75f
            )
            drawLine(
                color = effectiveColor.copy(alpha = alpha * 0.7f),
                start = Offset(3.dp.toPx(), 3.dp.toPx()),
                end = Offset(4.dp.toPx(), h * 0.85f),
                strokeWidth = strokeW * 0.75f
            )

            // Curved arabesque pointed arch flourish
            val archPath = Path().apply {
                moveTo(0f, h * 0.75f)
                cubicTo(
                    w * 0.28f, h * 0.65f,
                    w * 0.65f, h * 0.28f,
                    w * 0.75f, 0f
                )
            }
            drawPath(archPath, color = effectiveColor, style = Stroke(width = strokeW))

            // Quarter of 8-pointed star at corner
            val starR = w * 0.45f
            val innerR = starR * 0.4142f
            val starCornerPath = Path().apply {
                moveTo(0f, 0f)
                val angles = listOf(0.0, Math.PI / 8.0, Math.PI / 4.0, 3 * Math.PI / 8.0, Math.PI / 2.0)
                for (i in angles.indices) {
                    val r = if (i % 2 == 0) starR else innerR
                    val px = (r * cos(angles[i])).toFloat()
                    val py = (r * sin(angles[i])).toFloat()
                    lineTo(px, py)
                }
                close()
            }
            drawPath(starCornerPath, color = effectiveColor.copy(alpha = alpha * 0.25f), style = Fill)
            drawPath(starCornerPath, color = effectiveColor, style = Stroke(width = strokeW * 0.9f))

            // Diagonal diamond accent
            val diagDist = w * 0.48f
            val diaCenter = Offset(diagDist * 0.707f, diagDist * 0.707f)
            val diaR = 2.5.dp.toPx()
            val diaPath = Path().apply {
                moveTo(diaCenter.x, diaCenter.y - diaR)
                lineTo(diaCenter.x + diaR, diaCenter.y)
                lineTo(diaCenter.x, diaCenter.y + diaR)
                lineTo(diaCenter.x - diaR, diaCenter.y)
                close()
            }
            drawPath(diaPath, color = effectiveColor, style = Fill)
        }
    }
}

/**
 * Concentric 16-point and 8-point Islamic Geometric Arabesque Rosette
 * Used for subtle card background watermarks and visual depth.
 */
@Composable
fun IslamicArabesqueRosette(
    modifier: Modifier = Modifier,
    color: Color = CleanMinPrimary,
    alpha: Float = 0.12f,
    rotateDeg: Float = 0f
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.94f
        val effectiveColor = color.copy(alpha = alpha)
        val strokeW = 1.2.dp.toPx()

        rotate(rotateDeg, pivot = center) {
            drawIslamicRosette(
                center = center,
                radius = radius,
                color = effectiveColor,
                strokeWidth = strokeW
            )
        }
    }
}

/**
 * Draws an authentic 16-point & 8-point concentric Islamic rosette on canvas
 */
private fun DrawScope.drawIslamicRosette(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    // 1. Central 8-pointed star (Khatam)
    val starR = radius * 0.42f
    val innerR = starR * 0.4142f
    val star8 = Path()
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) starR else innerR
        val angle = i * Math.PI / 8.0 - Math.PI / 2.0
        val px = center.x + (r * cos(angle)).toFloat()
        val py = center.y + (r * sin(angle)).toFloat()
        if (i == 0) star8.moveTo(px, py) else star8.lineTo(px, py)
    }
    star8.close()
    drawPath(star8, color = color.copy(alpha = color.alpha * 0.35f), style = Fill)
    drawPath(star8, color = color, style = Stroke(width = strokeWidth * 1.2f))

    // Central octagonal core ring
    drawCircle(
        color = color,
        radius = starR * 0.24f,
        center = center,
        style = Stroke(width = strokeWidth)
    )

    // 2. Middle 16-pointed star rosette ring
    val star16R = radius * 0.72f
    val inner16R = star16R * 0.68f
    val star16 = Path()
    for (i in 0 until 32) {
        val r = if (i % 2 == 0) star16R else inner16R
        val angle = i * Math.PI / 16.0 - Math.PI / 2.0
        val px = center.x + (r * cos(angle)).toFloat()
        val py = center.y + (r * sin(angle)).toFloat()
        if (i == 0) star16.moveTo(px, py) else star16.lineTo(px, py)
    }
    star16.close()
    drawPath(star16, color = color, style = Stroke(width = strokeWidth))

    // 3. Interlocking Arabesque circular arcs radiating outward
    for (i in 0 until 8) {
        val angle = i * Math.PI / 4.0
        val arcCenter = center + Offset((starR * 0.95f * cos(angle)).toFloat(), (starR * 0.95f * sin(angle)).toFloat())
        drawCircle(
            color = color,
            center = arcCenter,
            radius = radius * 0.32f,
            style = Stroke(width = strokeWidth * 0.8f)
        )
    }

    // 4. Outer concentric rings
    drawCircle(
        color = color,
        center = center,
        radius = radius * 0.92f,
        style = Stroke(width = strokeWidth * 0.8f)
    )
    drawCircle(
        color = color,
        center = center,
        radius = radius,
        style = Stroke(width = strokeWidth * 1.1f)
    )

    // Outer 16 perimeter pearl beads
    for (i in 0 until 16) {
        val angle = i * Math.PI / 8.0
        val beadCenter = center + Offset((radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat())
        drawCircle(
            color = color,
            center = beadCenter,
            radius = strokeWidth * 1.4f,
            style = Fill
        )
    }
}

/**
 * Subtle, elegant Islamic Geometric Lattice (Girih) Background Overlay
 * Renders an authentic repeating 8-point star and strapwork tessellation across the screen
 * with low opacity to add sophisticated tactile depth without hindering legibility.
 */
@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    patternColor: Color = CleanMinPrimary,
    alpha: Float = 0.04f,
    cellSizeDp: Float = 76f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cellSize = cellSizeDp.dp.toPx()
        val effectiveColor = patternColor.copy(alpha = alpha)
        val strokeW = 1.dp.toPx()

        drawIslamicGirihGrid(
            width = w,
            height = h,
            cellSize = cellSize,
            color = effectiveColor,
            strokeWidth = strokeW
        )
    }
}

/**
 * Draws Islamic 8-point Girih strapwork grid across canvas bounds
 */
private fun DrawScope.drawIslamicGirihGrid(
    width: Float,
    height: Float,
    cellSize: Float,
    color: Color,
    strokeWidth: Float
) {
    val cols = (width / cellSize).toInt() + 2
    val rows = (height / cellSize).toInt() + 2

    for (c in -1 until cols) {
        for (r in -1 until rows) {
            val cx = c * cellSize + cellSize / 2f
            val cy = r * cellSize + cellSize / 2f

            // 8-point star in center of cell
            val starRadius = cellSize * 0.32f
            val innerRadius = starRadius * 0.4142f
            val starPath = Path()
            for (i in 0 until 16) {
                val radius = if (i % 2 == 0) starRadius else innerRadius
                val angle = i * Math.PI / 8.0 - Math.PI / 2.0
                val px = cx + (radius * cos(angle)).toFloat()
                val py = cy + (radius * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()
            drawPath(starPath, color = color, style = Stroke(width = strokeWidth))

            // Central circle inside star
            drawCircle(
                color = color,
                radius = starRadius * 0.22f,
                center = Offset(cx, cy),
                style = Stroke(width = strokeWidth * 0.8f)
            )

            // Satellite corner diamond at grid intersection
            val cornerX = c * cellSize
            val cornerY = r * cellSize
            val diamondR = cellSize * 0.12f
            val diamondPath = Path().apply {
                moveTo(cornerX, cornerY - diamondR)
                lineTo(cornerX + diamondR, cornerY)
                lineTo(cornerX, cornerY + diamondR)
                lineTo(cornerX - diamondR, cornerY)
                close()
            }
            drawPath(diamondPath, color = color, style = Stroke(width = strokeWidth))

            // Connecting lines from star cardinal tips to grid boundaries
            drawLine(
                color = color,
                start = Offset(cx, cy - starRadius),
                end = Offset(cx, cy - cellSize / 2f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = color,
                start = Offset(cx, cy + starRadius),
                end = Offset(cx, cy + cellSize / 2f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = color,
                start = Offset(cx - starRadius, cy),
                end = Offset(cx - cellSize / 2f, cy),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = color,
                start = Offset(cx + starRadius, cy),
                end = Offset(cx + cellSize / 2f, cy),
                strokeWidth = strokeWidth
            )
        }
    }
}

/**
 * Draws delicate sky tessellation overlay across mosque header banner
 */
internal fun DrawScope.drawIslamicSkyTessellation(w: Float, h: Float, color: Color) {
    val cellSize = 44.dp.toPx()
    val strokeW = 0.8.dp.toPx()
    val cols = (w / cellSize).toInt() + 2
    val rows = (h * 0.72f / cellSize).toInt() + 1 // Upper sky above mosque silhouette

    for (c in 0 until cols) {
        for (r in 0 until rows) {
            val cx = c * cellSize
            val cy = r * cellSize

            // Faint 8-point star lattice
            val starR = cellSize * 0.35f
            val innerR = starR * 0.4142f
            val starPath = Path()
            for (i in 0 until 16) {
                val radius = if (i % 2 == 0) starR else innerR
                val angle = i * Math.PI / 8.0 - Math.PI / 2.0
                val px = cx + (radius * cos(angle)).toFloat()
                val py = cy + (radius * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()
            drawPath(starPath, color = color, style = Stroke(width = strokeW))

            // Diagonal connecting strapwork lines
            val nextCx = (c + 1) * cellSize
            val nextCy = (r + 1) * cellSize
            drawLine(
                color = color.copy(alpha = color.alpha * 0.6f),
                start = Offset(cx, cy),
                end = Offset(nextCx, nextCy),
                strokeWidth = strokeW * 0.7f
            )
            drawLine(
                color = color.copy(alpha = color.alpha * 0.6f),
                start = Offset(nextCx, cy),
                end = Offset(cx, nextCy),
                strokeWidth = strokeW * 0.7f
            )
        }
    }
}

/**
 * Decorative Islamic Geometric Horizontal Divider
 * Features a central 8-pointed star with flanking satellite diamonds and gradient-tapered strapwork.
 */
@Composable
fun IslamicGeometricDivider(
    modifier: Modifier = Modifier,
    color: Color = CleanMinPrimary,
    alpha: Float = 0.28f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val effectiveColor = color.copy(alpha = alpha)
        val strokeW = 1.2.dp.toPx()

        // Central 8-pointed star
        val starR = 7.dp.toPx()
        val innerR = starR * 0.4142f
        val starPath = Path()
        for (i in 0 until 16) {
            val r = if (i % 2 == 0) starR else innerR
            val angle = i * Math.PI / 8.0 - Math.PI / 2.0
            val px = center.x + (r * cos(angle)).toFloat()
            val py = center.y + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = effectiveColor, style = Fill)

        // Flanking small diamonds
        val diaR = 2.5.dp.toPx()
        val diaOffset1 = 15.dp.toPx()
        val diaOffset2 = 25.dp.toPx()

        listOf(-diaOffset1, diaOffset1).forEach { xOff ->
            val diaCenter = center + Offset(xOff, 0f)
            val dPath = Path().apply {
                moveTo(diaCenter.x, diaCenter.y - diaR)
                lineTo(diaCenter.x + diaR, diaCenter.y)
                lineTo(diaCenter.x, diaCenter.y + diaR)
                lineTo(diaCenter.x - diaR, diaCenter.y)
                close()
            }
            drawPath(dPath, color = effectiveColor, style = Fill)
        }

        listOf(-diaOffset2, diaOffset2).forEach { xOff ->
            drawCircle(
                color = effectiveColor,
                center = center + Offset(xOff, 0f),
                radius = 1.8.dp.toPx(),
                style = Fill
            )
        }

        // Tapered horizontal lines fading out to edges
        val lineStartLeft = center.x - 32.dp.toPx()
        val lineEndLeft = w * 0.12f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, effectiveColor),
                startX = lineEndLeft,
                endX = lineStartLeft
            ),
            start = Offset(lineEndLeft, center.y),
            end = Offset(lineStartLeft, center.y),
            strokeWidth = strokeW
        )

        val lineStartRight = center.x + 32.dp.toPx()
        val lineEndRight = w * 0.88f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(effectiveColor, Color.Transparent),
                startX = lineStartRight,
                endX = lineEndRight
            ),
            start = Offset(lineStartRight, center.y),
            end = Offset(lineEndRight, center.y),
            strokeWidth = strokeW
        )
    }
}
