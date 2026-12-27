package com.hamidiqbal.quransalah.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.HadithItem
import com.hamidiqbal.quransalah.ui.theme.*

enum class DailyGuidanceTab {
    QURAN,
    HADITH
}

/**
 * Merged Daily Guidance Card combining Verse of the Day (Quran)
 * and Prophetic Hadith Guidance (Sunnah) into a unified, harmonious card on the homepage.
 */
@Composable
fun DailyGuidanceCard(
    dailyHadith: HadithItem,
    onReadSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onNavigateToHadith: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(DailyGuidanceTab.QURAN) }

    fun shareContent() {
        val verseText = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ\n\n“So remember Me; I will remember you. And be grateful to Me and do not deny Me.”\n— [Surah Al-Baqarah 2:152]"
        val hadithText = "${dailyHadith.matnArabic}\n\n“${dailyHadith.translationEnglish}”\n— [${dailyHadith.bookName} • ${dailyHadith.reference} (Narrated by ${dailyHadith.narrator.name})]"

        val textToShare = when (selectedTab) {
            DailyGuidanceTab.QURAN -> "📖 VERSE OF THE DAY\n\n$verseText"
            DailyGuidanceTab.HADITH -> "📜 DAILY HADITH GUIDANCE\n\n$hadithText"
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, textToShare)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Daily Guidance"))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, CleanMinBorder, RoundedCornerShape(24.dp))
            .testTag("daily_guidance_merged_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Elegant background arabesque watermark
            IslamicArabesqueRosette(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 28.dp, y = (-20).dp)
                    .size(160.dp),
                color = CleanMinPrimary,
                alpha = 0.06f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // 1. Header with Title & Action Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CleanMinPrimaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoStories,
                                    contentDescription = null,
                                    tint = CleanMinPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "DAILY GUIDANCE",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = CleanMinPrimary
                            )
                            Text(
                                text = "Quran & Hadith",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Share button
                    Surface(
                        shape = CircleShape,
                        color = CleanMinSurfaceVariant,
                        border = BorderStroke(1.dp, CleanMinBorder),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { shareContent() }
                            .testTag("guidance_share_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share Guidance",
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Filter Pills Segmented Switcher (Quran vs Hadith only)
                Surface(
                    color = CleanMinSurfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GuidancePillButton(
                            title = "Quran (Verse)",
                            isSelected = selectedTab == DailyGuidanceTab.QURAN,
                            onClick = { selectedTab = DailyGuidanceTab.QURAN },
                            modifier = Modifier.weight(1f)
                        )
                        GuidancePillButton(
                            title = "Hadith (Sunnah)",
                            isSelected = selectedTab == DailyGuidanceTab.HADITH,
                            onClick = { selectedTab = DailyGuidanceTab.HADITH },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. Animated Content Switching
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                    },
                    label = "guidanceContent"
                ) { tab ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (tab) {
                            DailyGuidanceTab.QURAN -> {
                                GuidanceVerseSection(onReadSurah = onReadSurah)
                            }
                            DailyGuidanceTab.HADITH -> {
                                GuidanceHadithSection(
                                    dailyHadith = dailyHadith,
                                    onNavigateToHadith = onNavigateToHadith
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidancePillButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) CleanMinPrimary else Color.Transparent,
        animationSpec = tween(180),
        label = "pillBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else CleanMinTextSecondary,
        animationSpec = tween(180),
        label = "pillText"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Verse Section inside the merged guidance card
 */
@Composable
private fun GuidanceVerseSection(
    onReadSurah: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Sub-header badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = CleanMinPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Verse of the Day • Al-Baqarah (2:152)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }

            Surface(
                color = CleanMinPrimaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "Ayah",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Ornate Arabic Text Container with Calligraphy styling & Tazhib corner accents
        Surface(
            color = CleanMinSurfaceVariant,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CleanMinBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Background Rosette
                IslamicArabesqueRosette(
                    modifier = Modifier
                        .size(120.dp)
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
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.TOP_RIGHT,
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.BottomStart).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.BOTTOM_LEFT,
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.BOTTOM_RIGHT,
                    sizeDp = 20f
                )

                Text(
                    text = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
                    fontSize = 19.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Urdu Translation for Verse
        Surface(
            color = CleanMinSurfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CleanMinBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CleanMinPrimaryContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "اردو ترجمہ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "سورۃ البقرۃ: ۱۵۲",
                        fontSize = 11.sp,
                        color = CleanMinTextMuted
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "پس تم مجھے یاد رکھو، میں تمہیں یاد رکھوں گا، اور میرا شکر ادا کرو اور ناشکری نہ کرو۔",
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 23.sp,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // English Translation for Verse
        Text(
            text = "“So remember Me; I will remember you. And be grateful to Me and do not deny Me.”",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Topic: Remembrance & Gratitude",
                fontSize = 11.sp,
                color = CleanMinTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )

            TextButton(
                onClick = { onReadSurah(2, 152) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    "Read in Quran",
                    color = CleanMinPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = CleanMinPrimary)
            }
        }
    }
}

/**
 * Prophetic Hadith Section inside the merged guidance card
 */
@Composable
private fun GuidanceHadithSection(
    dailyHadith: HadithItem,
    onNavigateToHadith: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Sub-header badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoStories,
                    contentDescription = null,
                    tint = CleanMinPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${dailyHadith.bookName} • ${dailyHadith.reference}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }

            Surface(
                color = CleanMinPrimaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = dailyHadith.grade,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Ornate Arabic Hadith Text Container with Calligraphy styling & Tazhib corner accents
        Surface(
            color = CleanMinSurfaceVariant,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CleanMinBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Background Rosette
                IslamicArabesqueRosette(
                    modifier = Modifier
                        .size(120.dp)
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
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.TOP_RIGHT,
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.BottomStart).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.BOTTOM_LEFT,
                    sizeDp = 20f
                )
                IslamicCornerArabesque(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
                    color = CleanMinPrimary,
                    alpha = 0.35f,
                    corner = CornerPosition.BOTTOM_RIGHT,
                    sizeDp = 20f
                )

                Text(
                    text = dailyHadith.matnArabic,
                    fontSize = 18.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanMinPrimary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Urdu Translation for Hadith
        if (dailyHadith.translationUrdu.isNotBlank()) {
            Surface(
                color = CleanMinSurfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CleanMinBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CleanMinPrimaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "اردو ترجمہ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = "${dailyHadith.bookNameUrdu} • حدیث ${dailyHadith.hadithNumber}",
                            fontSize = 11.sp,
                            color = CleanMinTextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dailyHadith.translationUrdu,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                        textAlign = TextAlign.Start,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 23.sp,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // English Translation for Hadith
        if (dailyHadith.translationEnglish.isNotBlank()) {
            Text(
                text = "“${dailyHadith.translationEnglish}”",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Narrated by ${dailyHadith.narrator.name}",
                fontSize = 11.sp,
                color = CleanMinTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )

            TextButton(
                onClick = onNavigateToHadith,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    "Explore Hadiths",
                    color = CleanMinPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = CleanMinPrimary)
            }
        }
    }
}
