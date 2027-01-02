package com.hamidiqbal.quransalah.ui.components

import com.hamidiqbal.quransalah.data.quran.bismillahFor
import com.hamidiqbal.quransalah.data.quran.displayArabic
import com.hamidiqbal.quransalah.data.quran.IndoPakQuranText
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.hamidiqbal.quransalah.data.audio.AudioPlaybackState
import com.hamidiqbal.quransalah.data.model.Ayah
import com.hamidiqbal.quransalah.data.model.QuranArabicFont
import com.hamidiqbal.quransalah.data.model.TranslationLanguage
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.QuranReaderTarget
import kotlinx.coroutines.launch

/**
 * Converts Western digits to Eastern Arabic (Hindi-Arabic) numerals
 * e.g., 1 -> ١, 12 -> ١٢, 114 -> ١١٤
 */
fun Int.toArabicNumerals(): String {
    val digits = "٠١٢٣٤٥٦٧٨٩"
    return this.toString().map { digits[it - '0'] }.joinToString("")
}

enum class MushafPageTheme(
    val title: String,
    val pageBg: Color,
    val textMain: Color,
    val rosetteColor: Color,
    val borderCol: Color
) {
    PARCHMENT(
        title = "Parchment",
        pageBg = Color(0xFFFDFBF7),
        textMain = Color(0xFF1E293B),
        rosetteColor = CleanMinPrimary,
        borderCol = Color(0xFFE2D9C8)
    ),
    PURE_WHITE(
        title = "Pure White",
        pageBg = Color(0xFFFFFFFF),
        textMain = Color(0xFF0F172A),
        rosetteColor = CleanMinPrimary,
        borderCol = Color(0xFFE2E8F0)
    ),
    WARM_SEPIA(
        title = "Warm Sepia",
        pageBg = Color(0xFFF6EEDF),
        textMain = Color(0xFF2C2216),
        rosetteColor = Color(0xFF8B5E34),
        borderCol = Color(0xFFDCC8AA)
    ),
    NIGHT_MUSHAF(
        title = "Night",
        pageBg = Color(0xFF161E2E),
        textMain = Color(0xFFF1F5F9),
        rosetteColor = Color(0xFF68D391),
        borderCol = Color(0xFF2D3748)
    )
}

@Composable
fun MushafPageReader(
    ayahs: List<Ayah>,
    target: QuranReaderTarget?,
    surahTitle: String,
    surahArabicTitle: String,
    arabicFont: QuranArabicFont,
    arabicFontSize: Float,
    playbackState: AudioPlaybackState,
    bookmarks: List<com.hamidiqbal.quransalah.data.local.BookmarkEntity>,
    highlightedAyah: Pair<Int, Int>? = null,
    selectedLanguage: TranslationLanguage,
    onPlayAudio: (Ayah) -> Unit,
    onToggleBookmark: (Ayah) -> Unit,
    onOpenTranslationView: () -> Unit,
    onChangeFont: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var selectedAyahForAction by remember { mutableStateOf<Ayah?>(null) }
    var showQuickTranslationDialog by remember { mutableStateOf(false) }
    var currentMushafTheme by remember { mutableStateOf(MushafPageTheme.PARCHMENT) }

    val playingAyahNumber = (playbackState as? AudioPlaybackState.Playing)?.ayahNumber
        ?: (playbackState as? AudioPlaybackState.Loading)?.ayahNumber

    val fontFamily = remember(arabicFont) { arabicFont.getFontFamily() }

    // Group ayahs into standard 6-8 verses per page chunk for authentic page display
    val pageChunks = remember(ayahs) {
        if (ayahs.isEmpty()) emptyList()
        else ayahs.chunked(7)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (currentMushafTheme == MushafPageTheme.NIGHT_MUSHAF) Color(0xFF0F172A) else CleanMinBackground)
            .testTag("mushaf_page_reader")
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mushaf Quick Control Bar (Font Name, Theme Toggle, View Mode)
            item {
                MushafTopBarControls(
                    selectedFont = arabicFont,
                    currentTheme = currentMushafTheme,
                    onThemeChange = { currentMushafTheme = it },
                    onChangeFont = onChangeFont,
                    onSwitchToTranslations = onOpenTranslationView
                )
            }

            // Mushaf Header Banner
            item {
                MushafSurahHeaderBanner(
                    target = target,
                    surahTitle = surahTitle,
                    surahArabicTitle = surahArabicTitle,
                    arabicFont = arabicFont,
                    fontFamily = fontFamily,
                    totalAyahs = ayahs.size,
                    theme = currentMushafTheme,
                    onChangeFont = onChangeFont
                )
            }

            // Bismillah Header (Except Surah At-Tawbah 9)
            val isTawbah = (target as? QuranReaderTarget.SurahTarget)?.surah?.number == 9
            if (!isTawbah) {
                item {
                    MushafBismillahDecor(
                        arabicFont = arabicFont,
                        fontFamily = fontFamily,
                        arabicFontSize = arabicFontSize,
                        theme = currentMushafTheme
                    )
                }
            }

            // Render each Mushaf Book Page (Exact representation of user's screenshot)
            items(pageChunks.size, key = { "page_${arabicFont.id}_$it" }) { pageIndex ->
                val pageAyahs = pageChunks[pageIndex]
                val pageNumber = pageIndex + 1

                MushafBookPage(
                    pageAyahs = pageAyahs,
                    pageNumber = pageNumber,
                    surahTitle = surahTitle,
                    arabicFont = arabicFont,
                    fontFamily = fontFamily,
                    arabicFontSize = arabicFontSize,
                    theme = currentMushafTheme,
                    playingAyahNumber = playingAyahNumber,
                    selectedAyah = selectedAyahForAction,
                    bookmarks = bookmarks,
                    highlightedAyah = highlightedAyah,
                    onAyahSelected = { ayah ->
                        selectedAyahForAction = if (selectedAyahForAction?.numberInSurah == ayah.numberInSurah) null else ayah
                    }
                )
            }

            // End of Surah Decoration
            item {
                MushafSurahFooterFrame(
                    surahTitle = surahTitle,
                    surahArabicTitle = surahArabicTitle,
                    arabicFont = arabicFont,
                    fontFamily = fontFamily,
                    totalAyahs = ayahs.size,
                    theme = currentMushafTheme
                )
            }
        }

        // Floating Bottom Quick Action Panel for Selected Ayah
        AnimatedVisibility(
            visible = selectedAyahForAction != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            selectedAyahForAction?.let { ayah ->
                val isPlaying = playingAyahNumber == ayah.numberInSurah
                val isBookmarked = bookmarks.any {
                    it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CleanMinPrimary,
                    shadowElevation = 12.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$surahTitle • Verse ${ayah.numberInSurah}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Juz ${ayah.juzNumber} • ${arabicFont.displayName}",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }

                            IconButton(
                                onClick = { selectedAyahForAction = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Play Recitation Button
                            Button(
                                onClick = { onPlayAudio(ayah) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPlaying) CleanMinPrimaryContainer else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = CleanMinPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPlaying) "Playing" else "Listen",
                                    color = CleanMinPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            // View Translation Quick Peek
                            OutlinedButton(
                                onClick = { showQuickTranslationDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Translation", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // Bookmark Button
                            IconButton(
                                onClick = {
                                    onToggleBookmark(ayah)
                                    android.widget.Toast.makeText(context, "Marked as Last Seen", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isBookmarked) "This is your Last Seen ayah" else "Mark as Last Seen",
                                    tint = if (isBookmarked) Color(0xFFFFD54F) else Color.White
                                )
                            }

                            // Copy Arabic Text
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(ayah.arabicText))
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = Color.White)
                            }

                            // Share Ayah
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        val text = "${ayah.arabicText}\n\n— [Surah $surahTitle, Verse ${ayah.numberInSurah}]"
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Verse via"))
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Quick Translation Peek Dialog
        if (showQuickTranslationDialog && selectedAyahForAction != null) {
            val ayah = selectedAyahForAction!!
            Dialog(onDismissRequest = { showQuickTranslationDialog = false }) {
                val maxDialogHeight = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.9f).dp
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxDialogHeight)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Verse Translation",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanMinPrimary
                                )
                                Text(
                                    text = "$surahTitle [${ayah.surahNumber}:${ayah.numberInSurah}]",
                                    fontSize = 12.sp,
                                    color = CleanMinTextMuted
                                )
                            }
                            IconButton(onClick = { showQuickTranslationDialog = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Scrollable body: long verses and translations scroll between the
                        // fixed header and the fixed bottom button.
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {
                        // Arabic text
                        Surface(
                            color = CleanMinSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = ayah.displayArabic(arabicFont),
                                fontFamily = fontFamily,
                                fontSize = (arabicFontSize * 0.9f).coerceAtLeast(20f).sp,
                                lineHeight = (arabicFontSize * 1.7f).sp,
                                textAlign = TextAlign.Center,
                                color = CleanMinPrimary,
                                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Translations
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TranslationSnippet(title = "English (Saheeh)", text = ayah.translationEnglish)
                            TranslationSnippet(title = "हिंदी (Hindi)", text = ayah.translationHindi)
                            TranslationSnippet(title = "اردو (Urdu)", text = ayah.translationUrdu, isRtl = true)
                        }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                showQuickTranslationDialog = false
                                onOpenTranslationView()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Switch to Verse-by-Verse View", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top control strip for switching scripts, page color themes, and reader layouts
 */
@Composable
private fun MushafTopBarControls(
    selectedFont: QuranArabicFont,
    currentTheme: MushafPageTheme,
    onThemeChange: (MushafPageTheme) -> Unit,
    onChangeFont: () -> Unit,
    onSwitchToTranslations: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Two rows so nothing gets squeezed on narrow phones:
        // [ Script ▾ ............ Show Meaning ]
        // [ Page colour: ○ ○ ○ ●              ]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Script Selector Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CleanMinPrimaryContainer,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { onChangeFont() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.TextFields, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedFont.displayName.substringBefore(" "),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Page colour (theme) circles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MushafPageTheme.values().forEach { theme ->
                        val isSelected = theme == currentTheme
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(theme.pageBg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) CleanMinPrimary else Color.Gray.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { onThemeChange(theme) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Authentic Mushaf Book Page Layout matching the user's screenshot:
 * - Pure white / parchment clean container
 * - Continuous Arabic text with inline decorative verse end rosettes ۝١
 * - Centered bottom page number
 */
@Composable
private fun MushafBookPage(
    pageAyahs: List<Ayah>,
    pageNumber: Int,
    surahTitle: String,
    arabicFont: QuranArabicFont,
    fontFamily: FontFamily,
    arabicFontSize: Float,
    theme: MushafPageTheme,
    playingAyahNumber: Int?,
    selectedAyah: Ayah?,
    bookmarks: List<com.hamidiqbal.quransalah.data.local.BookmarkEntity>,
    highlightedAyah: Pair<Int, Int>? = null,
    onAyahSelected: (Ayah) -> Unit
) {
    // Build annotated string containing all ayahs continuously with distinct font and rosettes
    val indoPakLoaded = IndoPakQuranText.lines.isNotEmpty()
    val fullPageAnnotatedString = remember(pageAyahs, playingAyahNumber, selectedAyah, arabicFontSize, arabicFont, theme, bookmarks, highlightedAyah, indoPakLoaded) {
        buildAnnotatedString {
            pageAyahs.forEachIndexed { index, ayah ->
                val isPlaying = playingAyahNumber == ayah.numberInSurah
                val isSelected = selectedAyah?.numberInSurah == ayah.numberInSurah
                val ayahText = ayah.displayArabic(arabicFont)
                val hasOwnMarker = IndoPakQuranText.hasBuiltInAyahMarker(ayahText)
                // "Last Seen" marker or the ayah the reader jumped to
                val isLastSeen = bookmarks.any {
                    it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
                } || highlightedAyah == (ayah.surahNumber to ayah.numberInSurah)

                pushStringAnnotation(tag = "AYAH_CLICK", annotation = ayah.numberInSurah.toString())

                if (isPlaying) {
                    withStyle(
                        SpanStyle(
                            background = Color(0xFF81C784).copy(alpha = 0.35f),
                            color = theme.rosetteColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                    ) {
                        append(ayahText)
                    }
                } else if (isLastSeen && !isSelected) {
                    withStyle(
                        SpanStyle(
                            background = Color(0xFFFFD54F).copy(alpha = 0.45f),
                            color = theme.textMain,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily
                        )
                    ) {
                        append(ayahText)
                    }
                } else if (isSelected) {
                    withStyle(
                        SpanStyle(
                            background = Color(0xFF64B5F6).copy(alpha = 0.3f),
                            color = theme.rosetteColor,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily
                        )
                    ) {
                        append(ayahText)
                    }
                } else {
                    withStyle(
                        SpanStyle(
                            color = theme.textMain,
                            fontWeight = FontWeight.Normal,
                            fontFamily = fontFamily
                        )
                    ) {
                        append(ayahText)
                    }
                }

                append(" ")

                // Authentic Ornate Rosette Marker: ۝١, ۝٢, etc.
                // (Indo-Pak text already carries the font's own round ayah marker)
                if (!hasOwnMarker) {
                    withStyle(
                        SpanStyle(
                            color = theme.rosetteColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            fontSize = (arabicFontSize * 0.9f).sp
                        )
                    ) {
                        append("۝${ayah.numberInSurah.toArabicNumerals()}")
                    }
                }

                append("  ")
                pop()
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = theme.pageBg),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, theme.borderCol)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Continuous Arabic Calligraphy Text Block with the Exact Selected Typeface
            androidx.compose.foundation.text.ClickableText(
                text = fullPageAnnotatedString,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = arabicFontSize.sp,
                    lineHeight = (arabicFontSize * 2.2f).sp,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl,
                    letterSpacing = 0.6.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                onClick = { offset ->
                    fullPageAnnotatedString.getStringAnnotations(tag = "AYAH_CLICK", start = offset, end = offset)
                        .firstOrNull()?.let { annotation ->
                            val clickedAyahNum = annotation.item.toIntOrNull()
                            val ayah = pageAyahs.find { it.numberInSurah == clickedAyahNum }
                            if (ayah != null) {
                                onAyahSelected(ayah)
                            }
                        }
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Centered Mushaf Page Number (Matching Screenshot)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = theme.borderCol.copy(alpha = 0.35f),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, theme.borderCol),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$pageNumber",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.textMain.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafSurahHeaderBanner(
    target: QuranReaderTarget?,
    surahTitle: String,
    surahArabicTitle: String,
    arabicFont: QuranArabicFont,
    fontFamily: FontFamily,
    totalAyahs: Int,
    theme: MushafPageTheme,
    onChangeFont: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, theme.borderCol, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = theme.pageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (target is QuranReaderTarget.SurahTarget) "Surah ${target.surah.number}" else "Para",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.rosetteColor
                )

                // Current Font Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.borderCol.copy(alpha = 0.4f),
                    modifier = Modifier.clickable { onChangeFont() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.FontDownload, contentDescription = null, tint = theme.rosetteColor, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = arabicFont.displayName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = theme.rosetteColor)
                    }
                }

                Text(
                    text = "$totalAyahs Verses",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.rosetteColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = surahArabicTitle,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                color = theme.rosetteColor,
                textAlign = TextAlign.Center
            )

            Text(
                text = surahTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = theme.textMain
            )

            if (target is QuranReaderTarget.SurahTarget) {
                Text(
                    text = "${target.surah.revelationType} Revelation • Starting Juz ${target.surah.startingJuz}",
                    fontSize = 11.sp,
                    color = theme.textMain.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun MushafBismillahDecor(
    arabicFont: QuranArabicFont,
    fontFamily: FontFamily,
    arabicFontSize: Float,
    theme: MushafPageTheme
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, theme.borderCol, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.pageBg)
    ) {
        Text(
            text = bismillahFor(arabicFont),
            fontFamily = fontFamily,
            fontSize = (arabicFontSize * 1.05f).coerceAtLeast(26f).sp,
            fontWeight = FontWeight.Bold,
            color = theme.rosetteColor,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 16.dp)
        )
    }
}

@Composable
private fun MushafSurahFooterFrame(
    surahTitle: String,
    surahArabicTitle: String,
    arabicFont: QuranArabicFont,
    fontFamily: FontFamily,
    totalAyahs: Int,
    theme: MushafPageTheme
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .border(1.dp, theme.borderCol, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = theme.pageBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "صَدَقَ اللّٰهُ الْعَظِيْمُ",
                fontFamily = fontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = theme.rosetteColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "End of Surah $surahTitle ($totalAyahs Verses)",
                fontSize = 12.sp,
                color = theme.textMain.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun TranslationSnippet(
    title: String,
    text: String,
    isRtl: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = CleanMinPrimary,
            textAlign = if (isRtl) TextAlign.End else TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = CleanMinTextSecondary,
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
            style = if (isRtl) MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl)
            else MaterialTheme.typography.bodySmall
        )
    }
}
