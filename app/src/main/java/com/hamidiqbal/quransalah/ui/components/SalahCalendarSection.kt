package com.hamidiqbal.quransalah.ui.components

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.local.SalahRecordEntity
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MonthDayItem(
    val dayOfMonth: Int,
    val dateString: String,
    val isCurrentMonth: Boolean,
    val isToday: Boolean
)

private val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val WEEKDAY_LABELS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/**
 * Generates the list of days for a 7-column calendar grid starting on Monday.
 */
private fun generateCalendarDays(year: Int, month: Int): List<MonthDayItem> {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month)
    cal.set(Calendar.DAY_OF_MONTH, 1)

    val todayCal = Calendar.getInstance()
    val todayStr = String.format("%04d-%02d-%02d", todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH) + 1, todayCal.get(Calendar.DAY_OF_MONTH))

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sunday=1, Monday=2, ...
    val leadingDays = (firstDayOfWeek + 5) % 7 // Monday=0, Tuesday=1, ..., Sunday=6

    val result = mutableListOf<MonthDayItem>()

    // Previous month leading days
    val prevCal = cal.clone() as Calendar
    prevCal.add(Calendar.MONTH, -1)
    val prevMax = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prevYear = prevCal.get(Calendar.YEAR)
    val prevMonth = prevCal.get(Calendar.MONTH) + 1
    for (i in (leadingDays - 1) downTo 0) {
        val d = prevMax - i
        val dStr = String.format("%04d-%02d-%02d", prevYear, prevMonth, d)
        result.add(MonthDayItem(dayOfMonth = d, dateString = dStr, isCurrentMonth = false, isToday = dStr == todayStr))
    }

    // Current month days
    val curMonthNum = month + 1
    for (d in 1..daysInMonth) {
        val dStr = String.format("%04d-%02d-%02d", year, curMonthNum, d)
        result.add(MonthDayItem(dayOfMonth = d, dateString = dStr, isCurrentMonth = true, isToday = dStr == todayStr))
    }

    // Trailing days to fill the final week
    val remainder = result.size % 7
    if (remainder != 0) {
        val trailing = 7 - remainder
        val nextCal = cal.clone() as Calendar
        nextCal.add(Calendar.MONTH, 1)
        val nextYear = nextCal.get(Calendar.YEAR)
        val nextMonth = nextCal.get(Calendar.MONTH) + 1
        for (d in 1..trailing) {
            val dStr = String.format("%04d-%02d-%02d", nextYear, nextMonth, d)
            result.add(MonthDayItem(dayOfMonth = d, dateString = dStr, isCurrentMonth = false, isToday = dStr == todayStr))
        }
    }

    return result
}

/**
 * Formats "yyyy-MM-dd" to friendly human string like "Sunday, 27 September 2026"
 */
private fun formatFriendlyDate(dateString: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = sdf.parse(dateString)
        val outSdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        outSdf.format(date ?: return dateString)
    } catch (e: Exception) {
        dateString
    }
}

/**
 * Full Salah Calendar & Habit Tracker component rendered on the User Profile screen.
 * Allows user to browse months, select any day, and mark the 5 daily prayers (Fajr, Dhuhr, Asr, Maghrib, Isha)
 * with instant reactive Room database persistence.
 */
@Composable
fun SalahCalendarSection(
    profileViewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val year by profileViewModel.calendarYear.collectAsState()
    val month by profileViewModel.calendarMonth.collectAsState()
    val selectedDateStr by profileViewModel.selectedDateString.collectAsState()
    val monthRecords by profileViewModel.monthRecords.collectAsState()
    val selectedRecord by profileViewModel.selectedDateRecord.collectAsState()

    val days = remember(year, month) {
        generateCalendarDays(year, month)
    }
    // Opens showing today only; the calendar icon expands the full month
    var expanded by rememberSaveable { mutableStateOf(false) }

    // Calculate monthly statistics
    val totalPossiblePrayers = days.filter { it.isCurrentMonth }.size * 5
    val totalPerformedPrayers = days.filter { it.isCurrentMonth }
        .mapNotNull { monthRecords[it.dateString] }
        .sumOf { it.completedCount }
    val daysWithAllFive = days.filter { it.isCurrentMonth }
        .mapNotNull { monthRecords[it.dateString] }
        .count { it.isAllCompleted }
    // Qaza: prayers not marked on days that have already passed (today excluded, future ignored)
    val todayStr = remember {
        val c = java.util.Calendar.getInstance()
        String.format(Locale.US, "%04d-%02d-%02d", c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1, c.get(java.util.Calendar.DAY_OF_MONTH))
    }
    val qazaPrayers = days.filter { it.isCurrentMonth && it.dateString < todayStr }
        .sumOf { 5 - (monthRecords[it.dateString]?.completedCount ?: 0) }
    val monthlyPercent = if (totalPossiblePrayers > 0) {
        (totalPerformedPrayers * 100) / totalPossiblePrayers
    } else 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, CleanMinPrimary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .testTag("salah_calendar_section"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 1. Header with Title & Stats Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (expanded) profileViewModel.goToToday()
                            expanded = !expanded
                        }
                        .testTag("calendar_expand_toggle")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (expanded) CleanMinPrimary else CleanMinPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = if (expanded) Color.White else CleanMinPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "SALAH CALENDAR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Daily Prayer Tracker",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (expanded) "Tap to close calendar" else "Tap the calendar to see the month",
                            fontSize = 10.5.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }

                // Month Performance Chip
                Surface(
                    color = CleanMinPrimaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = IslamicGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$monthlyPercent% Done",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(visible = expanded) {
            Column {
            // 2. Month Selector Navigation Bar (Prev, Month Year, Next, Today)
            Surface(
                color = CleanMinSurfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CleanMinBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { profileViewModel.prevMonth() },
                        modifier = Modifier.size(34.dp).testTag("calendar_prev_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Previous Month",
                            tint = CleanMinPrimary
                        )
                    }

                    Text(
                        text = "${MONTH_NAMES.getOrElse(month) { "" }} $year",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { profileViewModel.goToToday() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("calendar_today_btn")
                        ) {
                            Text(
                                text = "Today",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary
                            )
                        }

                        IconButton(
                            onClick = { profileViewModel.nextMonth() },
                            modifier = Modifier.size(34.dp).testTag("calendar_next_month_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Next Month",
                                tint = CleanMinPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Weekday Labels Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WEEKDAY_LABELS.forEach { label ->
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (label == "Fri") CleanMinPrimary else CleanMinTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4. Calendar Days Grid (7 columns)
            val chunkedWeeks = remember(days) { days.chunked(7) }

            chunkedWeeks.forEach { week ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    week.forEach { day ->
                        val isSelected = day.dateString == selectedDateStr
                        val record = monthRecords[day.dateString]
                        val completedCount = record?.completedCount ?: 0

                        CalendarDayCell(
                            day = day,
                            isSelected = isSelected,
                            completedCount = completedCount,
                            onClick = {
                                // Future days can't be marked yet
                                if (day.dateString <= todayStr) profileViewModel.selectDate(day.dateString)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (day.dateString > todayStr) 0.35f else 1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            }
            }

            // 5. Selected Day's Interactive Salah Checklist
            SelectedDayPrayerTrackerCard(
                dateString = selectedDateStr,
                record = selectedRecord,
                onTogglePrayer = { prayerName -> profileViewModel.togglePrayer(prayerName) },
                onMarkAll = { done -> profileViewModel.markAllPrayersForSelectedDate(done) }
            )

            run {
            Spacer(modifier = Modifier.height(14.dp))

            // 6. Monthly Overview Quick Stats Strip (this month)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Completed Prayers Stat
                Surface(
                    color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanMinBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$totalPerformedPrayers",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Offered",
                            fontSize = 10.5.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }

                // Qaza (missed) Prayers Stat
                Surface(
                    color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanMinBorder),
                    modifier = Modifier.weight(1f).testTag("qaza_stat")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$qazaPrayers",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (qazaPrayers > 0) Color(0xFFDC2626) else CleanMinPrimary
                        )
                        Text(
                            text = "Qaza",
                            fontSize = 10.5.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }

                // Perfect 5/5 Days Stat
                Surface(
                    color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanMinBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$daysWithAllFive",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = IslamicGold
                        )
                        Text(
                            text = "5/5 Days",
                            fontSize = 10.5.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }

                // Completion Rate Stat
                Surface(
                    color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanMinBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$monthlyPercent%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (monthlyPercent >= 70) CleanMinPrimary else CleanMinTextPrimary
                        )
                        Text(
                            text = "Rate",
                            fontSize = 10.5.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }
            }
            }
        }
    }
}

/**
 * Individual cell for a day in the calendar grid.
 * Displays day number, selection state, and prayer completion dots/checkmark.
 */
@Composable
private fun CalendarDayCell(
    day: MonthDayItem,
    isSelected: Boolean,
    completedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAllDone = completedCount == 5
    val hasSome = completedCount in 1..4

    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> CleanMinPrimaryContainer
            day.isToday -> CleanMinSurfaceVariant
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "cellBg"
    )

    val borderColor = when {
        isSelected -> CleanMinPrimary
        day.isToday -> CleanMinPrimary.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .padding(1.5.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(if (isSelected || day.isToday) 1.2.dp else 0.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("calendar_day_${day.dateString}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${day.dayOfMonth}",
                fontSize = 11.5.sp,
                fontWeight = if (isSelected || day.isToday || isAllDone) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    !day.isCurrentMonth -> CleanMinTextMuted.copy(alpha = 0.4f)
                    isSelected -> CleanMinPrimary
                    day.isToday -> CleanMinPrimary
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Completion indicator dot or badge
            when {
                isAllDone -> {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(IslamicGold)
                    )
                }
                hasSome -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(completedCount) {
                            Box(
                                modifier = Modifier
                                    .size(3.5.dp)
                                    .clip(CircleShape)
                                    .background(CleanMinPrimary)
                            )
                        }
                    }
                }
                else -> {
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}

/**
 * Card displaying the selected day's 5 daily Salah checklist.
 * Allows user to mark/unmark each prayer performed with interactive toggle cards.
 */
@Composable
private fun SelectedDayPrayerTrackerCard(
    dateString: String,
    record: SalahRecordEntity?,
    onTogglePrayer: (String) -> Unit,
    onMarkAll: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = record?.completedCount ?: 0
    val isAllCompleted = completedCount == 5

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CleanMinSurfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, CleanMinBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Selected Date & Mark All Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatFriendlyDate(dateString),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = if (isAllCompleted) "All 5 prayers completed! Alhamdulillah ⭐" else "$completedCount of 5 prayers completed",
                        fontSize = 11.sp,
                        fontWeight = if (isAllCompleted) FontWeight.Bold else FontWeight.Medium,
                        color = if (isAllCompleted) IslamicEmerald else CleanMinTextSecondary
                    )
                }

                TextButton(
                    onClick = { onMarkAll(!isAllCompleted) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("mark_all_prayers_btn")
                ) {
                    Text(
                        text = if (isAllCompleted) "Clear All" else "Mark All Done",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAllCompleted) Color(0xFFDC2626) else CleanMinPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Linear Progress Bar
            LinearProgressIndicator(
                progress = { completedCount / 5f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isAllCompleted) IslamicGold else CleanMinPrimary,
                trackColor = CleanMinBorder
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5 Interactive Prayer Rows
            val prayers = listOf(
                Triple("Fajr", "الفجر", record?.fajr ?: false),
                Triple("Dhuhr", "الظهر", record?.dhuhr ?: false),
                Triple("Asr", "العصر", record?.asr ?: false),
                Triple("Maghrib", "المغرب", record?.maghrib ?: false),
                Triple("Isha", "العشاء", record?.isha ?: false)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                prayers.forEach { (name, arabicName, isDone) ->
                    PrayerCheckChip(
                        prayerName = name,
                        arabicName = arabicName,
                        isDone = isDone,
                        onToggle = { onTogglePrayer(name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/** One prayer as a small checkbox with its name (five sit in one row). */
@Composable
private fun PrayerCheckChip(
    prayerName: String,
    arabicName: String,
    isDone: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isDone) CleanMinPrimaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "chipBg"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggle() }
            .testTag("prayer_check_item_$prayerName"),
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isDone) CleanMinPrimary.copy(alpha = 0.45f) else CleanMinBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isDone) CleanMinPrimary else CleanMinSurfaceVariant)
                    .border(1.5.dp, if (isDone) CleanMinPrimary else CleanMinTextMuted.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(Icons.Filled.Check, contentDescription = "$prayerName done", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = prayerName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) CleanMinPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = arabicName,
                fontSize = 10.sp,
                color = if (isDone) CleanMinPrimary.copy(alpha = 0.8f) else CleanMinTextMuted,
                maxLines = 1
            )
        }
    }
}

/**
 * Individual interactive prayer item row.
 */
@Composable
private fun PrayerChecklistItem(
    prayerName: String,
    arabicName: String,
    isDone: Boolean,
    onToggle: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isDone) CleanMinPrimaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "itemBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggle() }
            .testTag("prayer_check_item_$prayerName"),
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isDone) CleanMinPrimary.copy(alpha = 0.4f) else CleanMinBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Interactive Checkmark Icon Button
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isDone) CleanMinPrimary else CleanMinSurfaceVariant)
                        .border(1.dp, if (isDone) CleanMinPrimary else CleanMinBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = prayerName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) CleanMinPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isDone) "Performed" else "Tap to mark performed",
                        fontSize = 10.5.sp,
                        color = if (isDone) CleanMinPrimary.copy(alpha = 0.8f) else CleanMinTextMuted
                    )
                }
            }

            // Arabic prayer name
            Text(
                text = arabicName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) CleanMinPrimary else CleanMinTextSecondary
            )
        }
    }
}
