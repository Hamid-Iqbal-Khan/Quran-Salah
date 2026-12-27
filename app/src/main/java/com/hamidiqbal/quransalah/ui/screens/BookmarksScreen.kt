package com.hamidiqbal.quransalah.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.local.BookmarkEntity
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.QuranViewModel

@Composable
fun BookmarksScreen(
    quranViewModel: QuranViewModel,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lastSeen by quranViewModel.lastSeen.collectAsState()
    // Only one "Last Seen" ayah is kept now
    val bookmarks = listOfNotNull(lastSeen)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("bookmarks_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Last Seen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary
                )
                Text(
                    text = "Pick up your recitation exactly where you left off",
                    style = MaterialTheme.typography.bodySmall,
                    color = CleanMinTextMuted
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDone,
                        contentDescription = "Cloud Synced",
                        modifier = Modifier.size(12.dp),
                        tint = CleanMinPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Firestore Sync",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary
                    )
                }
            }
        }

        if (bookmarks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = CleanMinTextMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Last Seen Ayah",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "While reading, tap the bookmark icon on an ayah to mark it as Last Seen. Marking a new ayah replaces the old one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CleanMinTextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookmarks, key = { "${it.surahNumber}_${it.ayahNumber}" }) { bookmark ->
                    BookmarkItemCard(
                        bookmark = bookmark,
                        surahName = quranViewModel.surahDisplayName(bookmark.surahNumber, bookmark.surahName),
                        onOpen = { onOpenSurah(bookmark.surahNumber, bookmark.ayahNumber) },
                        onDelete = { quranViewModel.removeBookmark(bookmark) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookmarkItemCard(
    bookmark: BookmarkEntity,
    onOpen: () -> Unit,
    surahName: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpen() }
            .border(1.dp, CleanMinBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = CleanMinPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$surahName • Ayah ${bookmark.ayahNumber}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CleanMinPrimary
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove Bookmark",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic text
            Text(
                text = bookmark.arabicText,
                fontSize = 20.sp,
                lineHeight = 32.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // English translation
            if (bookmark.translationEnglish.isNotBlank()) {
                Text(
                    text = bookmark.translationEnglish,
                    fontSize = 13.sp,
                    color = CleanMinTextSecondary
                )
            }

            // Hindi translation
            if (bookmark.translationHindi.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "हिंदी: ${bookmark.translationHindi}",
                    fontSize = 12.sp,
                    color = CleanMinTextMuted
                )
            }

            // Urdu translation
            if (bookmark.translationUrdu.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "اردو: ${bookmark.translationUrdu}",
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    color = CleanMinTextMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Continue Reading",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanMinPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = null,
                        tint = CleanMinPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
