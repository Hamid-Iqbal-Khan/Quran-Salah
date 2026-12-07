package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioPlaybackState
import com.example.data.model.Ayah
import com.example.data.model.QuranArabicFont
import com.example.data.model.TranslationLanguage
import com.example.ui.components.ArabicFontSelectionDialog
import com.example.ui.components.AudioPlayerBottomBar
import com.example.ui.components.AyahItemCard
import com.example.ui.components.FontSizeSettingsDialog
import com.example.ui.components.MushafPageReader
import com.example.ui.components.ReciterSelectionBottomSheet
import com.example.ui.theme.*
import com.example.ui.viewmodel.QuranReaderTarget
import com.example.ui.viewmodel.QuranReadingMode
import com.example.ui.viewmodel.QuranViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    quranViewModel: QuranViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val currentTarget by quranViewModel.currentTarget.collectAsState()
    val ayahs by quranViewModel.currentAyahs.collectAsState()
    val isLoading by quranViewModel.isLoadingAyahs.collectAsState()
    val readingMode by quranViewModel.readingMode.collectAsState()
    val showTranslation by quranViewModel.showTranslation.collectAsState()
    val selectedArabicFont by quranViewModel.selectedArabicFont.collectAsState()
    val selectedLanguage by quranViewModel.selectedLanguage.collectAsState()
    val selectedReciter by quranViewModel.selectedReciter.collectAsState()
    val arabicFontSize by quranViewModel.arabicFontSize.collectAsState()
    val translationFontSize by quranViewModel.translationFontSize.collectAsState()
    val showTransliteration by quranViewModel.showTransliteration.collectAsState()
    val playbackState by quranViewModel.playbackState.collectAsState()
    val bookmarks by quranViewModel.allBookmarks.collectAsState()

    var showFontDialog by remember { mutableStateOf(false) }
    var showFontSelectionDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }

    val surahTitle = when (val t = currentTarget) {
        is QuranReaderTarget.SurahTarget -> t.surah.nameEnglish
        is QuranReaderTarget.JuzTarget -> "Para ${t.juz.juzNumber}: ${t.juz.nameEnglish}"
        else -> "Quran Reader"
    }

    val surahArabicTitle = when (val t = currentTarget) {
        is QuranReaderTarget.SurahTarget -> t.surah.nameArabic
        is QuranReaderTarget.JuzTarget -> t.juz.nameArabic
        else -> ""
    }

    // When translations are disabled or readingMode is MUSHAF_PAGE, display the full continuous Mushaf page
    val isMushafPageView = !showTranslation || readingMode == QuranReadingMode.MUSHAF_PAGE

    // Only show the script name next to its icon when there is room (tablets / landscape)
    val showScriptLabel = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = surahTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (surahArabicTitle.isNotBlank()) {
                            Text(
                                text = surahArabicTitle,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = CleanMinPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            quranViewModel.closeReader()
                            onBackClick()
                        },
                        modifier = Modifier.testTag("reader_back_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Arabic Font Selector Button (4 options: Indo-Pak, Uthmani, Amiri, Scheherazade)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CleanMinPrimaryContainer.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clickable { showFontSelectionDialog = true }
                            .testTag("font_picker_quick_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = "Arabic Font",
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            // On phones keep only the icon so the surah name has room
                            if (showScriptLabel) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (selectedArabicFont) {
                                    QuranArabicFont.INDO_PAK -> "IndoPak"
                                    QuranArabicFont.UTHMANI -> "Uthmani"
                                    QuranArabicFont.AMIRI -> "Amiri"
                                    QuranArabicFont.SCHEHERAZADE -> "Naskh"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            }
                        }
                    }

                    // Reading Mode Toggle: Ayah List vs Mushaf Page
                    IconButton(
                        onClick = { quranViewModel.toggleReadingMode() },
                        modifier = Modifier.testTag("reading_mode_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isMushafPageView) Icons.Filled.MenuBook else Icons.Outlined.AutoStories,
                            contentDescription = if (isMushafPageView) "Switch to Verse View" else "Switch to Mushaf Page View",
                            tint = if (isMushafPageView) CleanMinPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Translation Filter Toggle / Selector
                    Box {
                        IconButton(
                            onClick = { showLanguageMenu = true },
                            modifier = Modifier.testTag("language_selector_btn")
                        ) {
                            Badge(
                                containerColor = if (showTranslation) CleanMinPrimary else Color.Gray,
                                modifier = Modifier.offset(x = 10.dp, y = (-8).dp)
                            ) {
                                Text(
                                    text = if (showTranslation) "ON" else "OFF",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Icon(
                                imageVector = if (showTranslation) Icons.Filled.Translate else Icons.Outlined.Translate,
                                contentDescription = "Translation Settings",
                                tint = if (showTranslation) CleanMinPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false }
                        ) {
                            // Quick Filter: Read Arabic Only / Toggle Translation
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = if (showTranslation) "Hide Translations (Mushaf Page)" else "Show Translations (Verse Cards)",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (showTranslation) "Read full page Quran in pure Arabic" else "Enable English, Urdu, or Hindi",
                                            fontSize = 11.sp,
                                            color = CleanMinTextMuted
                                        )
                                    }
                                },
                                onClick = {
                                    quranViewModel.toggleTranslation()
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (showTranslation) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                        tint = CleanMinPrimary
                                    )
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("English (Saheeh)") },
                                onClick = {
                                    quranViewModel.setShowTranslation(true)
                                    quranViewModel.setLanguage(TranslationLanguage.ENGLISH)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (showTranslation && selectedLanguage == TranslationLanguage.ENGLISH) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = CleanMinPrimary)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("हिंदी (Hindi)") },
                                onClick = {
                                    quranViewModel.setShowTranslation(true)
                                    quranViewModel.setLanguage(TranslationLanguage.HINDI)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (showTranslation && selectedLanguage == TranslationLanguage.HINDI) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = CleanMinPrimary)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("اردو (Urdu)") },
                                onClick = {
                                    quranViewModel.setShowTranslation(true)
                                    quranViewModel.setLanguage(TranslationLanguage.URDU)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (showTranslation && selectedLanguage == TranslationLanguage.URDU) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = CleanMinPrimary)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("All 3 Languages (Trilingual)") },
                                onClick = {
                                    quranViewModel.setShowTranslation(true)
                                    quranViewModel.setLanguage(TranslationLanguage.ALL_THREE)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (showTranslation && selectedLanguage == TranslationLanguage.ALL_THREE) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = CleanMinPrimary)
                                    }
                                }
                            )
                        }
                    }

                    // Reciter Selection Control
                    IconButton(
                        onClick = { showReciterSheet = true },
                        modifier = Modifier.testTag("reciter_selector_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.RecordVoiceOver, contentDescription = "Select Reciter", tint = CleanMinPrimary)
                    }

                    // Font Size & Reading Settings Dialog
                    IconButton(
                        onClick = { showFontDialog = true },
                        modifier = Modifier.testTag("font_zoom_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.FormatSize, contentDescription = "Font & Display Settings", tint = CleanMinPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            AudioPlayerBottomBar(
                audioPlayer = quranViewModel.audioPlayer,
                surahName = surahTitle,
                reciterName = selectedReciter.name,
                onOpenReciterSelection = { showReciterSheet = true }
            )
        }
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("surah_reader_screen")
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CleanMinPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Loading Ayahs...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (isMushafPageView) {
                // Dedicated Full Page Mushaf Arabic Recitation View matching the screenshot
                MushafPageReader(
                    ayahs = ayahs,
                    target = currentTarget,
                    surahTitle = surahTitle,
                    surahArabicTitle = surahArabicTitle,
                    arabicFont = selectedArabicFont,
                    arabicFontSize = arabicFontSize,
                    playbackState = playbackState,
                    bookmarks = bookmarks,
                    selectedLanguage = selectedLanguage,
                    onPlayAudio = { quranViewModel.playAyahAudio(it) },
                    onToggleBookmark = { quranViewModel.toggleBookmark(it, surahTitle) },
                    onOpenTranslationView = {
                        quranViewModel.setShowTranslation(true)
                        quranViewModel.setReadingMode(QuranReadingMode.VERSE_BY_VERSE)
                    },
                    onChangeFont = { showFontSelectionDialog = true }
                )
            } else {
                // Verse-by-Verse Reader with Translations
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Banner: Surah info & Bismillah
                    item {
                        SurahHeaderBanner(
                            target = currentTarget,
                            surahTitle = surahTitle,
                            surahArabicTitle = surahArabicTitle,
                            arabicFont = selectedArabicFont,
                            totalAyahs = ayahs.size
                        )
                    }

                    // Quick Switch Filter Banner
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CleanMinSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = CleanMinPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Verse-by-Verse View",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Toggle off to switch to full-page Mushaf book view",
                                            fontSize = 11.sp,
                                            color = CleanMinTextMuted
                                        )
                                    }
                                }

                                Switch(
                                    checked = showTranslation,
                                    onCheckedChange = { quranViewModel.setShowTranslation(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = CleanMinPrimary
                                    )
                                )
                            }
                        }
                    }

                    // Ayah Items
                    itemsIndexed(ayahs, key = { _, item -> "${item.surahNumber}_${item.numberInSurah}" }) { index, ayah ->
                        val isPlaying = playbackState is AudioPlaybackState.Playing &&
                                (playbackState as AudioPlaybackState.Playing).surahNumber == ayah.surahNumber &&
                                (playbackState as AudioPlaybackState.Playing).ayahNumber == ayah.numberInSurah

                        val isLoadingAudio = playbackState is AudioPlaybackState.Loading &&
                                (playbackState as AudioPlaybackState.Loading).surahNumber == ayah.surahNumber &&
                                (playbackState as AudioPlaybackState.Loading).ayahNumber == ayah.numberInSurah

                        val isBookmarked = bookmarks.any {
                            it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
                        }

                        AyahItemCard(
                            ayah = ayah,
                            surahName = surahTitle,
                            isPlaying = isPlaying,
                            isLoadingAudio = isLoadingAudio,
                            isBookmarked = isBookmarked,
                            language = selectedLanguage,
                            arabicFont = selectedArabicFont,
                            arabicFontSize = arabicFontSize,
                            translationFontSize = translationFontSize,
                            showTransliteration = showTransliteration,
                            showTranslation = showTranslation,
                            onPlayAudio = {
                                quranViewModel.playAyahAudio(ayah)
                            },
                            onToggleBookmark = {
                                quranViewModel.toggleBookmark(ayah, surahTitle)
                            },
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    val content = buildString {
                                        appendLine(ayah.arabicText)
                                        if (showTransliteration && ayah.transliteration.isNotBlank()) {
                                            appendLine(ayah.transliteration)
                                        }
                                        if (showTranslation) {
                                            appendLine("Translation: ${ayah.translationEnglish}")
                                            appendLine("हिंदी: ${ayah.translationHindi}")
                                            appendLine("اردو: ${ayah.translationUrdu}")
                                        }
                                        append("— [Surah $surahTitle, Verse ${ayah.numberInSurah}]")
                                    }
                                    putExtra(Intent.EXTRA_TEXT, content)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Ayah via"))
                            }
                        )

                        // Update reading position when scrolling
                        DisposableEffect(index) {
                            if (index % 5 == 0) {
                                quranViewModel.updateReadingPosition(ayah, surahTitle, surahArabicTitle)
                            }
                            onDispose { }
                        }
                    }
                }
            }
        }
    }

    // 4 Arabic Font Selection Dialog
    if (showFontSelectionDialog) {
        ArabicFontSelectionDialog(
            selectedFont = selectedArabicFont,
            onFontSelected = {
                quranViewModel.setArabicFont(it)
                showFontSelectionDialog = false
            },
            onDismiss = { showFontSelectionDialog = false }
        )
    }

    if (showFontDialog) {
        FontSizeSettingsDialog(
            arabicSize = arabicFontSize,
            translationSize = translationFontSize,
            showTransliteration = showTransliteration,
            showTranslation = showTranslation,
            selectedArabicFont = selectedArabicFont,
            onArabicChange = { quranViewModel.setArabicFontSize(it) },
            onTranslationChange = { quranViewModel.setTranslationFontSize(it) },
            onArabicFontChange = { quranViewModel.setArabicFont(it) },
            onToggleTransliteration = { quranViewModel.toggleTransliteration() },
            onToggleTranslation = { quranViewModel.toggleTranslation() },
            onDismiss = { showFontDialog = false }
        )
    }

    if (showReciterSheet) {
        ReciterSelectionBottomSheet(
            selectedReciter = selectedReciter,
            availableReciters = quranViewModel.availableReciters,
            onSelectReciter = { quranViewModel.setReciter(it) },
            onDismiss = { showReciterSheet = false }
        )
    }
}

@Composable
private fun SurahHeaderBanner(
    target: QuranReaderTarget?,
    surahTitle: String,
    surahArabicTitle: String,
    arabicFont: QuranArabicFont,
    totalAyahs: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, CleanMinBorder, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = surahArabicTitle,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = arabicFont.getFontFamily(),
                color = CleanMinPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = surahTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (target is QuranReaderTarget.SurahTarget) {
                Text(
                    text = "${target.surah.revelationType} • $totalAyahs Verses • Juz ${target.surah.startingJuz}",
                    fontSize = 12.sp,
                    color = CleanMinTextMuted
                )
            }

            // Show Bismillah banner unless Surah At-Tawbah (9)
            val isTawbah = (target as? QuranReaderTarget.SurahTarget)?.surah?.number == 9
            if (!isTawbah) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = CleanMinSurfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontSize = 20.sp,
                        fontFamily = arabicFont.getFontFamily(),
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
