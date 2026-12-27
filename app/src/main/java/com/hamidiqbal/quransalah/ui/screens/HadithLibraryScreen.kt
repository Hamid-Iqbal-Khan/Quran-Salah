package com.hamidiqbal.quransalah.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.R
import com.hamidiqbal.quransalah.data.hadith.HadithCollection
import com.hamidiqbal.quransalah.data.hadith.HadithEntry
import com.hamidiqbal.quransalah.data.hadith.HadithSection
import com.hamidiqbal.quransalah.data.model.DailyPrayerTimes
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.BookDownloadState
import com.hamidiqbal.quransalah.ui.viewmodel.HadithLibraryPage
import com.hamidiqbal.quransalah.ui.viewmodel.HadithLibraryViewModel

private val ArabicNaskh = FontFamily(Font(R.font.font_amiri))

/**
 * Hadith tab: prayer-time header, search, and the six major collections
 * (downloaded on demand), with chapters and Arabic / English / Urdu text.
 */
@Composable
fun HadithLibraryScreen(
    viewModel: HadithLibraryViewModel,
    prayerTimes: DailyPrayerTimes?,
    selectedHadithsContent: @Composable () -> Unit
) {
    val page by viewModel.page.collectAsState()

    BackHandler(enabled = page != HadithLibraryPage.Home) {
        viewModel.navigateBack()
    }

    when (val p = page) {
        HadithLibraryPage.Home -> LibraryHome(viewModel, prayerTimes)
        HadithLibraryPage.Selected -> Column(Modifier.fillMaxSize()) {
            PageTopBar(
                title = "Selected Hadiths",
                subtitle = "Verified collection • English, Hindi, Urdu",
                onBack = { viewModel.navigateBack() }
            )
            Box(Modifier.weight(1f)) { selectedHadithsContent() }
        }
        is HadithLibraryPage.Book -> BookChapters(viewModel, p.collection)
        is HadithLibraryPage.Chapter -> ChapterReader(viewModel, p.collection, p.section)
        HadithLibraryPage.Search -> SearchPage(viewModel)
    }
}

// ---------------------------------------------------------------------------------------------
// Home
// ---------------------------------------------------------------------------------------------

@Composable
private fun LibraryHome(viewModel: HadithLibraryViewModel, prayerTimes: DailyPrayerTimes?) {
    val states by viewModel.downloadStates.collectAsState()
    val lastRead by viewModel.continueReading.collectAsState()
    val lastReadNow = lastRead
    var bookToRemove by remember { mutableStateOf<HadithCollection?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hadith_library_home"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { PrayerHeader(prayerTimes) }

        item {
            // Search bar
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .clickable { viewModel.openSearch() }
                    .testTag("hadith_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = CleanMinPrimary)
                    Spacer(Modifier.width(12.dp))
                    Text("Search in Hadith books", color = CleanMinTextSecondary, fontSize = 15.sp)
                }
            }
        }

        // Continue where the reader stopped
        if (lastReadNow != null) {
            item {
                val ready = states[lastReadNow.collection] is BookDownloadState.Ready
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth()
                        .clickable { viewModel.resumeReading() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = CleanMinPrimary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Continue reading", fontSize = 12.sp, color = CleanMinTextSecondary, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${lastReadNow.collection.shortName} • ${lastReadNow.section.name.ifBlank { "Chapter ${lastReadNow.section.number}" }}",
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            if (!ready) {
                                Text("Tap to download the book again and continue", fontSize = 11.sp, color = CleanMinTextMuted)
                            }
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = CleanMinPrimary)
                    }
                }
            }
        }

        item {
            // Selected (curated & verified) hadiths with Hindi translation
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clickable { viewModel.openSelectedHadiths() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CleanMinPrimaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AutoStories, contentDescription = null, tint = CleanMinPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Selected Hadiths", fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                        Text(
                            "Hand-picked & verified, with English, Hindi and Urdu",
                            fontSize = 12.sp,
                            color = CleanMinTextSecondary
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = CleanMinPrimary)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Hadith Books",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Text(
                text = "Tap a book to download it once — then read offline",
                fontSize = 12.sp,
                color = CleanMinTextMuted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        // 2-column grid of books
        items(HadithCollection.values().toList().chunked(2)) { row ->
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { c ->
                    BookCard(
                        collection = c,
                        state = states[c] ?: BookDownloadState.NotDownloaded,
                        onClick = { viewModel.onBookClick(c) },
                        onRemove = { bookToRemove = c },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

    }

    bookToRemove?.let { c ->
        AlertDialog(
            onDismissRequest = { bookToRemove = null },
            title = { Text("Remove ${c.shortName}?") },
            text = { Text("This frees up storage on your phone. You can download it again any time.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeBook(c)
                    bookToRemove = null
                }) { Text("Remove", color = Color(0xFFDC2626)) }
            },
            dismissButton = { TextButton(onClick = { bookToRemove = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PrayerHeader(prayerTimes: DailyPrayerTimes?) {
    val order = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    val next = prayerTimes?.nextPrayerName.orEmpty()
    val nextIndex = order.indexOfFirst { next.contains(it, ignoreCase = true) }
    val current = when {
        next.contains("Sunrise", ignoreCase = true) -> "Fajr"
        nextIndex >= 0 -> order[(nextIndex - 1 + order.size) % order.size]
        else -> ""
    }
    val hijriParts = prayerTimes?.hijriDate.orEmpty().split(" ", limit = 2)
    val hijriDay = hijriParts.firstOrNull()?.takeIf { it.all(Char::isDigit) }
    val hijriRest = if (hijriDay != null) hijriParts.getOrNull(1).orEmpty() else prayerTimes?.hijriDate.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1F4D2B), Color(0xFF2E6B3A), Color(0xFF3E7D47)))
            )
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 44.dp)
    ) {
        Text(
            text = "Hadith",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                if (current.isNotBlank()) {
                    Text("Now", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                    Text(current.uppercase(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                }
                if (next.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Upcoming", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                    Text(next.uppercase(), color = Color(0xFFFFD54F), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(prayerTimes?.nextPrayerTime.orEmpty(), color = Color.White, fontSize = 15.sp)
                }
            }
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.CenterVertically)
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                if (hijriDay != null) {
                    Text(hijriDay, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    text = hijriRest,
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
                Text(
                    text = prayerTimes?.gregorianDate.orEmpty(),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun BookCard(
    collection: HadithCollection,
    state: BookDownloadState,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("hadith_book_${collection.key}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .border(1.dp, CleanMinPrimary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            if (collection.isSahih) {
                Text(
                    text = "SAHIH",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(CleanMinPrimaryContainer, RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = collection.arabicName,
                    fontFamily = ArabicNaskh,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = collection.shortName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                when (state) {
                    BookDownloadState.NotDownloaded -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = CleanMinTextSecondary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Download • ~${collection.approxDownloadMb} MB", fontSize = 11.sp, color = CleanMinTextSecondary)
                    }
                    is BookDownloadState.Downloading -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = CleanMinPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Downloading ${(state.progress * 100).toInt()}%", fontSize = 11.sp, color = CleanMinTextSecondary)
                    }
                    is BookDownloadState.Ready -> Text(
                        text = "Remove data",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CleanMinPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onRemove)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    is BookDownloadState.Failed -> Text(
                        text = "Failed — tap to retry",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Book → chapters
// ---------------------------------------------------------------------------------------------

@Composable
private fun BookChapters(viewModel: HadithLibraryViewModel, collection: HadithCollection) {
    val sections by viewModel.sections.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column(Modifier.fillMaxSize()) {
        PageTopBar(
            title = collection.englishName,
            subtitle = "${sections.size} chapters",
            arabic = collection.arabicName,
            onBack = { viewModel.navigateBack() }
        )
        if (loading && sections.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CleanMinPrimary) }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections, key = { it.number }) { section ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.openChapter(collection, section) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CleanMinPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${section.number}", fontWeight = FontWeight.Bold, color = CleanMinPrimary, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = section.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Hadith ${section.firstHadith}–${section.lastHadith} • ${section.count} hadiths",
                                    fontSize = 11.sp,
                                    color = CleanMinTextMuted
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = CleanMinTextMuted)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Chapter → hadiths
// ---------------------------------------------------------------------------------------------

@Composable
private fun ChapterReader(viewModel: HadithLibraryViewModel, collection: HadithCollection, section: HadithSection) {
    val hadiths by viewModel.chapterHadiths.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val showEnglish by viewModel.showEnglish.collectAsState()
    val showUrdu by viewModel.showUrdu.collectAsState()

    Column(Modifier.fillMaxSize()) {
        PageTopBar(
            title = section.name,
            subtitle = "${collection.shortName} • ${section.count} hadiths",
            onBack = { viewModel.navigateBack() }
        )
        TranslationToggles(
            showEnglish = showEnglish,
            showUrdu = showUrdu,
            onEnglish = viewModel::setShowEnglish,
            onUrdu = viewModel::setShowUrdu
        )
        if (loading && hadiths.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CleanMinPrimary) }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hadiths, key = { it.number }) { h ->
                    HadithEntryCard(h, showEnglish, showUrdu, showBookName = false)
                }
            }
        }
    }
}

@Composable
private fun TranslationToggles(
    showEnglish: Boolean,
    showUrdu: Boolean,
    onEnglish: (Boolean) -> Unit,
    onUrdu: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Show:", fontSize = 12.sp, color = CleanMinTextMuted)
        FilterChip(
            selected = true,
            onClick = {},
            enabled = false,
            label = { Text("العربية") }
        )
        FilterChip(selected = showEnglish, onClick = { onEnglish(!showEnglish) }, label = { Text("English") })
        FilterChip(selected = showUrdu, onClick = { onUrdu(!showUrdu) }, label = { Text("اردو") })
    }
}

@Composable
private fun HadithEntryCard(h: HadithEntry, showEnglish: Boolean, showUrdu: Boolean, showBookName: Boolean) {
    val context = LocalContext.current
    var showAllGrades by remember { mutableStateOf(false) }
    val primaryGrade = h.grades.firstOrNull()
    val gradeLabel = primaryGrade?.grade ?: if (h.collection.isSahih) "Sahih" else null
    val reference = "${h.collection.englishName} ${h.referenceNumber}"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (showBookName) reference else "Hadith ${h.referenceNumber}",
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (gradeLabel != null) {
                    val (bg, fg) = gradeColors(gradeLabel)
                    Text(
                        text = gradeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = fg,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(bg)
                            .clickable(enabled = h.grades.isNotEmpty()) { showAllGrades = true }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (h.arabic.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = h.arabic,
                    fontFamily = ArabicNaskh,
                    fontSize = 20.sp,
                    lineHeight = 38.sp,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (showEnglish && h.english.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(text = h.english, fontSize = 14.sp, lineHeight = 21.sp)
            }
            if (showUrdu && h.urdu.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = h.urdu,
                    fontSize = 16.sp,
                    lineHeight = 30.sp,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Hadith", shareText(h, reference)))
                    Toast.makeText(context, "Hadith copied", Toast.LENGTH_SHORT).show()
                }) { Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = CleanMinTextSecondary, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText(h, reference))
                    }
                    context.startActivity(Intent.createChooser(send, "Share hadith"))
                }) { Icon(Icons.Filled.Share, contentDescription = "Share", tint = CleanMinTextSecondary, modifier = Modifier.size(20.dp)) }
            }
        }
    }

    if (showAllGrades) {
        AlertDialog(
            onDismissRequest = { showAllGrades = false },
            title = { Text("Grading of $reference") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    h.grades.forEach { g ->
                        Text("${g.scholar}: ${g.grade}", fontSize = 14.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAllGrades = false }) { Text("OK") } }
        )
    }
}

private fun shareText(h: HadithEntry, reference: String): String = buildString {
    if (h.arabic.isNotBlank()) appendLine(h.arabic).appendLine()
    if (h.english.isNotBlank()) appendLine(h.english).appendLine()
    if (h.urdu.isNotBlank()) appendLine(h.urdu).appendLine()
    append("— $reference")
    h.grades.firstOrNull()?.let { append(" (${it.grade}, ${it.scholar})") }
}

/** Green for authentic grades, red for weak/fabricated, amber otherwise. */
private fun gradeColors(grade: String): Pair<Color, Color> {
    val g = grade.lowercase()
    return when {
        listOf("da'if", "daif", "da`if", "dhaif", "weak", "munkar", "mawdu", "maudu", "fabricated", "shadh", "matruk").any { g.contains(it) } ->
            Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        g.contains("sahih") || g.contains("hasan") ->
            Color(0xFFDCFCE7) to Color(0xFF15803D)
        else -> Color(0xFFFEF3C7) to Color(0xFFB45309)
    }
}

// ---------------------------------------------------------------------------------------------
// Search
// ---------------------------------------------------------------------------------------------

@Composable
private fun SearchPage(viewModel: HadithLibraryViewModel) {
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val searching by viewModel.isSearching.collectAsState()
    val states by viewModel.downloadStates.collectAsState()
    val showEnglish by viewModel.showEnglish.collectAsState()
    val showUrdu by viewModel.showUrdu.collectAsState()
    val anyDownloaded = states.values.any { it is BookDownloadState.Ready }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Column(Modifier.fillMaxSize()) {
        PageTopBar(title = "Search Hadith", subtitle = "English, Urdu, Arabic or a hadith number", onBack = { viewModel.navigateBack() })
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = { Text("e.g. intention, prayer, 2564") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .focusRequester(focus)
        )
        when {
            !anyDownloaded -> EmptyMessage("Download a hadith book first, then you can search it — even offline.")
            searching -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CleanMinPrimary)
            }
            query.trim().length >= 2 && results.isEmpty() -> EmptyMessage("No hadith found for \"${query.trim()}\" in your downloaded books.")
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { "${it.collection.key}_${it.number}" }) { h ->
                    HadithEntryCard(h, showEnglish, showUrdu, showBookName = true)
                }
            }
        }
    }
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = CleanMinTextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
    )
}

// ---------------------------------------------------------------------------------------------

@Composable
private fun PageTopBar(title: String, subtitle: String, onBack: () -> Unit, arabic: String? = null) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 12.sp, color = CleanMinTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (arabic != null) {
                Text(
                    text = arabic,
                    fontFamily = ArabicNaskh,
                    fontSize = 20.sp,
                    color = CleanMinPrimary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        }
    }
}
