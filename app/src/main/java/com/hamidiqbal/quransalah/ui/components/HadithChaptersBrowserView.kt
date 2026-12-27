package com.hamidiqbal.quransalah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.HadithBookType
import com.hamidiqbal.quransalah.data.model.HadithChapter
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun HadithChaptersBrowserView(
    selectedBook: HadithBookType,
    chapters: List<HadithChapter>,
    onSelectChapter: (HadithChapter) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookTitleUrdu = when (selectedBook) {
        HadithBookType.ALL -> "تمام کتب و ابواب (صحاح ستہ)"
        HadithBookType.SAHIH_BUKHARI -> "صحیح بخاری شریف (مکمل 97 کتب)"
        HadithBookType.SAHIH_MUSLIM -> "صحیح مسلم شریف (مکمل 54 کتب)"
    }

    val bookSub = when (selectedBook) {
        HadithBookType.ALL -> "فہرست ابواب و کتب احادیث مع اردو ترجمہ"
        HadithBookType.SAHIH_BUKHARI -> "امام محمد بن اسماعیل بخاری رحمہ اللہ (کل احادیث 7563)"
        HadithBookType.SAHIH_MUSLIM -> "امام مسلم بن حجاج نیشاپوری رحمہ اللہ (کل احادیث 7500)"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hadith_chapters_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CleanMinPrimaryContainer.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CleanMinPrimary,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = bookTitleUrdu,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = bookSub,
                            fontSize = 11.5.sp,
                            color = CleanMinTextSecondary
                        )
                    }
                }
            }
        }

        items(chapters, key = { it.id }) { chapter ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectChapter(chapter) }
                    .border(1.dp, CleanMinBorder, RoundedCornerShape(16.dp))
                    .testTag("chapter_card_${chapter.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chapter number badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CleanMinSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "کتاب",
                                    fontSize = 9.sp,
                                    color = CleanMinTextMuted
                                )
                                Text(
                                    text = "${chapter.chapterNumber}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanMinPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        // Urdu Chapter Name (bold, highlighted)
                        Text(
                            text = chapter.titleUrdu,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinTextPrimary,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                            textAlign = TextAlign.Start
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Arabic & English Titles
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = chapter.titleArabic,
                                fontFamily = FontFamily.Serif,
                                fontSize = 13.sp,
                                color = CleanMinPrimary,
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl)
                            )
                            Text(
                                text = "•",
                                fontSize = 11.sp,
                                color = CleanMinTextMuted
                            )
                            Text(
                                text = chapter.titleEnglish,
                                fontSize = 11.sp,
                                color = CleanMinTextMuted,
                                maxLines = 1
                            )
                        }

                        if (chapter.hadithCountApprox > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CleanMinPrimary.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "تقریباً ${chapter.hadithCountApprox} احادیث",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CleanMinPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Read Chapter",
                        tint = CleanMinPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
