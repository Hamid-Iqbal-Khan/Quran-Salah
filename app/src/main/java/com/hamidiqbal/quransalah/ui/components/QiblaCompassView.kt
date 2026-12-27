package com.hamidiqbal.quransalah.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.ui.theme.*
import kotlin.math.*

/**
 * Islamic Qibla Compass with Kaaba icon pointer.
 * Shows:
 * 1. Rotating compass rose (North points to real North)
 * 2. Kaaba icon at the tip of the directional pointer showing the exact Qibla direction
 * 3. Kaaba badge at the rim at the exact bearing
 * 4. Center Kaaba medallion with alignment glow
 */
@Composable
fun QiblaCompassView(
    currentHeading: Float,
    qiblaBearing: Double,
    isAligned: Boolean,
    isDeviceFlat: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    // Smooth continuous heading to avoid 360°/0° boundary spin jumps
    var continuousHeading by remember { mutableStateOf(currentHeading) }
    LaunchedEffect(currentHeading) {
        val diff = (currentHeading - continuousHeading) % 360f
        val shortestDiff = when {
            diff < -180f -> diff + 360f
            diff > 180f -> diff - 360f
            else -> diff
        }
        continuousHeading += shortestDiff
    }

    val animatedHeading by animateFloatAsState(
        targetValue = continuousHeading,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "CompassHeadingAnimation"
    )

    // Relative angle pointing to Qibla: (qiblaBearing - animatedHeading)
    val relativeQiblaAngle = (qiblaBearing.toFloat() - animatedHeading + 360f) % 360f

    // Smooth relative angle
    var continuousRelativeAngle by remember { mutableStateOf(relativeQiblaAngle) }
    LaunchedEffect(relativeQiblaAngle) {
        val diff = (relativeQiblaAngle - continuousRelativeAngle) % 360f
        val shortestDiff = when {
            diff < -180f -> diff + 360f
            diff > 180f -> diff - 360f
            else -> diff
        }
        continuousRelativeAngle += shortestDiff
    }
    val animatedRelativeQiblaAngle by animateFloatAsState(
        targetValue = continuousRelativeAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "RelativeQiblaAnimation"
    )

    // Alignment pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "AlignmentPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("qibla_compass_dial"),
        contentAlignment = Alignment.Center
    ) {
        val dialSize = maxWidth * 0.92f
        val dialRadius = dialSize / 2f

        // 1. Radiant Glowing Aura when aligned with Qibla
        if (isAligned) {
            Box(
                modifier = Modifier
                    .size(dialSize * pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                CleanMinPrimary.copy(alpha = pulseAlpha * 0.45f),
                                IslamicGold.copy(alpha = pulseAlpha * 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // 2. Base Compass Canvas (Dial, Ring, Rotating Compass Rose with Cardinal directions)
        Canvas(
            modifier = Modifier
                .size(dialSize)
                .shadow(elevation = if (isAligned) 14.dp else 4.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(CleanMinSurface)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            // Dial Background
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isAligned) {
                        listOf(
                            CleanMinPrimaryContainer.copy(alpha = 0.30f),
                            CleanMinSurfaceVariant.copy(alpha = 0.80f),
                            CleanMinSurface
                        )
                    } else {
                        listOf(
                            CleanMinSurface,
                            CleanMinSurfaceVariant.copy(alpha = 0.55f),
                            CleanMinSurfaceVariant
                        )
                    },
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Outer ring border
            val outerBorderColor = if (isAligned) CleanMinPrimary else CleanMinBorder
            val outerBorderWidth = if (isAligned) 5.dp.toPx() else 3.dp.toPx()
            drawCircle(
                color = outerBorderColor,
                radius = radius - outerBorderWidth / 2f,
                center = center,
                style = Stroke(width = outerBorderWidth)
            )

            // Inner concentric guide rings
            drawCircle(
                color = CleanMinBorder.copy(alpha = 0.5f),
                radius = radius * 0.80f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = CleanMinBorder.copy(alpha = 0.35f),
                radius = radius * 0.52f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // ROTATING COMPASS ROSE (Rotates by -animatedHeading so North points to real North)
            rotate(degrees = -animatedHeading, pivot = center) {
                // 8-point Islamic star watermark
                drawIslamicStarWatermark(center, radius * 0.45f, CleanMinPrimary.copy(alpha = 0.08f))

                // Compass ticks and degree numbers
                drawCompassTicksAndNumbers(
                    center = center,
                    radius = radius,
                    textMeasurer = textMeasurer,
                    isAligned = isAligned
                )
            }

            // Top fixed phone 12 o'clock notch
            drawTopHeadingIndicator(
                center = center,
                radius = radius,
                isAligned = isAligned
            )
        }

        // 3. ROTATING QIBLA DIRECTION POINTER WITH KAABA ICON
        // Rotates to animatedRelativeQiblaAngle (points in direction of Holy Kaaba)
        Box(
            modifier = Modifier
                .size(dialSize)
                .rotate(animatedRelativeQiblaAngle),
            contentAlignment = Alignment.Center
        ) {
            // Drawn Needle Body pointing UP towards the Kaaba
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f
                val needleLength = radius * 0.76f
                val needleWidth = 12.dp.toPx()

                // Forward arrow towards Kaaba
                val forwardPath = Path().apply {
                    moveTo(center.x, center.y - needleLength)
                    lineTo(center.x + needleWidth / 2f, center.y - radius * 0.22f)
                    lineTo(center.x, center.y - radius * 0.16f)
                    lineTo(center.x - needleWidth / 2f, center.y - radius * 0.22f)
                    close()
                }

                val primaryColor = if (isAligned) CleanMinPrimary else Color(0xFF1E5627)
                val accentColor = if (isAligned) IslamicEmeraldLight else IslamicGold

                drawPath(
                    path = forwardPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(primaryColor, accentColor),
                        startX = center.x - needleWidth / 2f,
                        endX = center.x + needleWidth / 2f
                    )
                )

                // Backward counter-pointer
                val counterLength = radius * 0.38f
                val counterPath = Path().apply {
                    moveTo(center.x, center.y + counterLength)
                    lineTo(center.x + (needleWidth * 0.35f), center.y + radius * 0.22f)
                    lineTo(center.x - (needleWidth * 0.35f), center.y + radius * 0.22f)
                    close()
                }
                drawPath(path = counterPath, color = CleanMinTextMuted.copy(alpha = 0.45f))
            }

            // THE KAABA ICON AT THE DIRECTION POINTER TIP
            // Placed at the top end of the needle pointing towards Kaaba
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = dialSize * 0.08f),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .size(dialSize * 0.16f)
                        .shadow(elevation = if (isAligned) 8.dp else 3.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (isAligned) IslamicGoldLight else CleanMinPrimary,
                            shape = CircleShape
                        ),
                    color = if (isAligned) CleanMinPrimaryContainer else CleanMinSurface
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_kaaba_icon),
                            contentDescription = "Holy Kaaba Direction",
                            modifier = Modifier
                                .fillMaxSize(0.85f)
                                .testTag("qibla_kaaba_direction_icon")
                        )
                    }
                }
            }
        }

        // 4. CENTER KAABA MEDALLION (Anchors the compass center with 3D Kaaba badge)
        Surface(
            modifier = Modifier
                .size(dialSize * 0.26f)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .clip(CircleShape)
                .border(
                    width = 2.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(IslamicGoldLight, IslamicGold, IslamicAmber)
                    ),
                    shape = CircleShape
                ),
            color = Color(0xFF141618)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kaaba_icon),
                    contentDescription = "Holy Kaaba Center Medallion",
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
        }
    }
}

/**
 * Draws the top 12 o'clock fixed heading notch.
 */
private fun DrawScope.drawTopHeadingIndicator(
    center: Offset,
    radius: Float,
    isAligned: Boolean
) {
    val indicatorColor = if (isAligned) CleanMinPrimary else IslamicGold
    val path = Path().apply {
        moveTo(center.x, center.y - radius + 2.dp.toPx())
        lineTo(center.x - 7.dp.toPx(), center.y - radius + 15.dp.toPx())
        lineTo(center.x + 7.dp.toPx(), center.y - radius + 15.dp.toPx())
        close()
    }
    drawPath(path = path, color = indicatorColor)
}

/**
 * Draws concentric ticks, cardinal letters (N, E, S, W, and Arabic equivalents), and degree numbers.
 */
private fun DrawScope.drawCompassTicksAndNumbers(
    center: Offset,
    radius: Float,
    textMeasurer: TextMeasurer,
    isAligned: Boolean
) {
    val cardinalColor = CleanMinPrimary
    val northColor = Color(0xFFC53030) // Red accent for North
    val tickColor = CleanMinTextMuted.copy(alpha = 0.6f)

    for (deg in 0 until 360 step 5) {
        val rad = Math.toRadians(deg.toDouble() - 90.0)
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()

        val isCardinal = deg % 90 == 0
        val isMajor = deg % 30 == 0
        val isMedium = deg % 10 == 0

        val tickLength = when {
            isCardinal -> 14.dp.toPx()
            isMajor -> 10.dp.toPx()
            isMedium -> 7.dp.toPx()
            else -> 4.dp.toPx()
        }

        val strokeW = when {
            isCardinal -> 2.5.dp.toPx()
            isMajor -> 1.8.dp.toPx()
            else -> 1.0.dp.toPx()
        }

        val startR = radius - 16.dp.toPx()
        val endR = startR - tickLength

        val start = Offset(center.x + cosA * startR, center.y + sinA * startR)
        val end = Offset(center.x + cosA * endR, center.y + sinA * endR)

        val color = if (deg == 0) northColor else if (isCardinal) cardinalColor else tickColor
        drawLine(
            color = color,
            start = start,
            end = end,
            strokeWidth = strokeW
        )

        // Draw Cardinal Letters (N, E, S, W)
        if (isCardinal) {
            val label = when (deg) {
                0 -> "N"
                90 -> "E"
                180 -> "S"
                270 -> "W"
                else -> ""
            }
            val arabicLabel = when (deg) {
                0 -> "ش"
                90 -> "ق"
                180 -> "ج"
                270 -> "غ"
                else -> ""
            }
            val textR = radius - 38.dp.toPx()
            val textPos = Offset(center.x + cosA * textR, center.y + sinA * textR)

            val textLayout = textMeasurer.measure(
                text = "$label $arabicLabel",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (deg == 0) northColor else CleanMinPrimary
                )
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(
                    textPos.x - textLayout.size.width / 2f,
                    textPos.y - textLayout.size.height / 2f
                )
            )
        } else if (isMajor && deg % 90 != 0) {
            // Draw degree numbers (30, 60, 120, etc.)
            val textR = radius - 34.dp.toPx()
            val textPos = Offset(center.x + cosA * textR, center.y + sinA * textR)
            val textLayout = textMeasurer.measure(
                text = "$deg°",
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = CleanMinTextMuted
                )
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(
                    textPos.x - textLayout.size.width / 2f,
                    textPos.y - textLayout.size.height / 2f
                )
            )
        }
    }
}

/**
 * Subtle Islamic 8-point star watermark.
 */
private fun DrawScope.drawIslamicStarWatermark(
    center: Offset,
    radius: Float,
    color: Color
) {
    val halfR = radius * 0.85f
    val rectSize = Size(halfR * 2, halfR * 2)
    val topLeft = Offset(center.x - halfR, center.y - halfR)

    drawRect(
        color = color,
        topLeft = topLeft,
        size = rectSize,
        style = Stroke(width = 1.5.dp.toPx())
    )
    rotate(degrees = 45f, pivot = center) {
        drawRect(
            color = color,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}
