package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.JuzInfo
import com.example.data.model.SurahInfo
import com.example.ui.theme.*
import com.example.ui.viewmodel.QuranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    quranViewModel: QuranViewModel,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenJuz: (juzNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Tab 0 = browse (Surah or Para via dropdown), 1 = Favourites, 2 = Bookmarks, 3 = History
    var selectedTabIndex by remember { mutableStateOf(0) }
    var browseByPara by remember { mutableStateOf(false) }
    var showBrowseMenu by remember { mutableStateOf(false) }
    val tabTitles = listOf("", "Favourites", "Bookmarks", "History")

    var searchQuery by remember { mutableStateOf("") }
    var revelationFilter by remember { mutableStateOf("All") } // "All", "Meccan", "Medinan"

    val surahs = quranViewModel.surahs
    val juzList = quranViewModel.juzList
    val bookmarks by quranViewModel.allBookmarks.collectAsState()
    val history by quranViewModel.readingHistory.collectAsState()
    val favoriteSurahs by quranViewModel.favoriteSurahs.collectAsState()
    val favoriteJuz by quranViewModel.favoriteJuz.collectAsState()

    // Filter surahs
    val filteredSurahs = remember(surahs, searchQuery, revelationFilter) {
        surahs.filter { surah ->
            val matchesQuery = searchQuery.isBlank() ||
                    surah.nameEnglish.contains(searchQuery, ignoreCase = true) ||
                    surah.nameArabic.contains(searchQuery, ignoreCase = true) ||
                    surah.nameTranslation.contains(searchQuery, ignoreCase = true) ||
                    surah.number.toString() == searchQuery.trim()

            val matchesFilter = when (revelationFilter) {
                "Meccan" -> surah.revelationType.equals("Meccan", ignoreCase = true)
                "Medinan" -> surah.revelationType.equals("Medinan", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    // Filter juz
    val filteredJuz = remember(juzList, searchQuery) {
        juzList.filter { juz ->
            searchQuery.isBlank() ||
                    juz.nameEnglish.contains(searchQuery, ignoreCase = true) ||
                    juz.nameArabic.contains(searchQuery, ignoreCase = true) ||
                    juz.juzNumber.toString() == searchQuery.trim()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_screen")
    ) {
        // Search and Filter Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (selectedTabIndex == 0 && browseByPara) "Search Para name or number" else "Search Surah name or number",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_bar"),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                // Revelation Filter Chips (only when browsing by Surah)
                if (selectedTabIndex == 0 && !browseByPara) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Meccan", "Medinan").forEach { filter ->
                            FilterChip(
                                selected = revelationFilter == filter,
                                onClick = { revelationFilter = filter },
                                label = { Text(filter, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Tabs
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = IslamicEmerald
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = {
                        if (index == 0) showBrowseMenu = true
                        selectedTabIndex = index
                    },
                    modifier = if (index == 0) Modifier.testTag("quran_browse_dropdown") else Modifier,
                    text = {
                        if (index == 0) {
                            // "By Surah / By Para" dropdown in a single tab
                            Box {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (browseByPara) "By Para" else "By Surah",
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Choose Surah or Para",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showBrowseMenu,
                                    onDismissRequest = { showBrowseMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("By Surah (114)") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (!browseByPara) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = CleanMinPrimary
                                            )
                                        },
                                        onClick = {
                                            browseByPara = false
                                            selectedTabIndex = 0
                                            showBrowseMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("By Para / Juz (30)") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (browseByPara) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = CleanMinPrimary
                                            )
                                        },
                                        onClick = {
                                            browseByPara = true
                                            selectedTabIndex = 0
                                            showBrowseMenu = false
                                        }
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                )
            }
        }

        // Content
        when (selectedTabIndex) {
            0 -> if (!browseByPara) {
                // Surahs List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        SurahListItem(
                            surah = surah,
                            isFavorite = surah.number in favoriteSurahs,
                            onToggleFavorite = { quranViewModel.toggleFavoriteSurah(surah.number) },
                            onClick = { onOpenSurah(surah.number, 1) }
                        )
                    }
                }
            } else {
                // Juz / Paras List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredJuz, key = { it.juzNumber }) { juz ->
                        JuzListItem(
                            juz = juz,
                            isFavorite = juz.juzNumber in favoriteJuz,
                            onToggleFavorite = { quranViewModel.toggleFavoriteJuz(juz.juzNumber) },
                            onClick = { onOpenJuz(juz.juzNumber) }
                        )
                    }
                }
            }
            1 -> {
                // Favourite Surahs and Paras
                val favSurahList = surahs.filter { it.number in favoriteSurahs }
                val favJuzList = juzList.filter { it.juzNumber in favoriteJuz }
                if (favSurahList.isEmpty() && favJuzList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Favourites Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the ♡ on any Surah or Para to add it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (favSurahList.isNotEmpty()) {
                            item(key = "fav_surah_header") {
                                FavoritesSectionHeader("Surahs (${favSurahList.size})")
                            }
                            items(favSurahList, key = { "fav_s_${it.number}" }) { surah ->
                                SurahListItem(
                                    surah = surah,
                                    isFavorite = true,
                                    onToggleFavorite = { quranViewModel.toggleFavoriteSurah(surah.number) },
                                    onClick = { onOpenSurah(surah.number, 1) }
                                )
                            }
                        }
                        if (favJuzList.isNotEmpty()) {
                            item(key = "fav_juz_header") {
                                FavoritesSectionHeader("Paras (${favJuzList.size})")
                            }
                            items(favJuzList, key = { "fav_j_${it.juzNumber}" }) { juz ->
                                JuzListItem(
                                    juz = juz,
                                    isFavorite = true,
                                    onToggleFavorite = { quranViewModel.toggleFavoriteJuz(juz.juzNumber) },
                                    onClick = { onOpenJuz(juz.juzNumber) }
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                // Bookmarks
                if (bookmarks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Bookmarks Saved",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the bookmark icon on any Ayah while reading to save it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarks, key = { "${it.surahNumber}_${it.ayahNumber}" }) { b ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(b.surahNumber, b.ayahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${quranViewModel.surahDisplayName(b.surahNumber, b.surahName)} • Ayah ${b.ayahNumber}",
                                            fontWeight = FontWeight.Bold,
                                            color = IslamicEmerald,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { quranViewModel.removeBookmark(b) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = b.arabicText,
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = b.translationEnglish,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Continue reading →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CleanMinPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                // Reading History
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Your recent reading sessions will appear here.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history, key = { it.id }) { h ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(h.surahNumber, h.ayahNumber) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = quranViewModel.surahDisplayName(h.surahNumber, h.surahName),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Ayah ${h.ayahNumber}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline
                                    )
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
private fun SurahListItem(
    surah: SurahInfo,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_item_${surah.number}")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number Rosette
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CleanMinPrimaryContainer)
                        .border(1.dp, CleanMinPrimary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${surah.number}",
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surah.nameEnglish,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${surah.revelationType} • ${surah.versesCount} Ayahs • Juz ${surah.startingJuz}",
                        fontSize = 11.sp,
                        color = CleanMinTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Arabic Name
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = surah.nameArabic,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary
                )
                Text(
                    text = surah.nameTranslation,
                    fontSize = 11.sp,
                    color = CleanMinTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FavoriteHeartButton(
                isFavorite = isFavorite,
                label = surah.nameEnglish,
                onToggle = onToggleFavorite
            )
        }
    }
}

@Composable
private fun JuzListItem(
    juz: JuzInfo,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("juz_item_${juz.juzNumber}")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                        .background(CleanMinPrimaryContainer)
                        .border(1.dp, CleanMinPrimary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${juz.juzNumber}",
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Para ${juz.juzNumber}: ${juz.nameEnglish}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Surah ${juz.startSurahName} (${juz.startAyah}) to Surah ${juz.endSurahName} (${juz.endAyah})",
                        fontSize = 11.sp,
                        color = CleanMinTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = juz.nameArabic,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = CleanMinPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )

            FavoriteHeartButton(
                isFavorite = isFavorite,
                label = "Para ${juz.juzNumber}",
                onToggle = onToggleFavorite
            )
        }
    }
}

@Composable
private fun FavoriteHeartButton(
    isFavorite: Boolean,
    label: String,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(40.dp)
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove $label from favourites" else "Add $label to favourites",
            tint = if (isFavorite) Color(0xFFD32F2F) else CleanMinTextMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun FavoritesSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = CleanMinPrimary,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp, start = 4.dp)
    )
}
