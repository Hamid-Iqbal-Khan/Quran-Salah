package com.hamidiqbal.quransalah.ui.components

import com.hamidiqbal.quransalah.data.quran.displayArabic
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.audio.AudioPlaybackState
import com.hamidiqbal.quransalah.data.model.Ayah
import com.hamidiqbal.quransalah.data.model.TranslationLanguage
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun AyahItemCard(
    ayah: Ayah,
    surahName: String,
    isPlaying: Boolean,
    isLoadingAudio: Boolean,
    isBookmarked: Boolean,
    language: TranslationLanguage,
    arabicFont: com.hamidiqbal.quransalah.data.model.QuranArabicFont = com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK,
    arabicFontSize: Float,
    translationFontSize: Float,
    showTransliteration: Boolean,
    showTranslation: Boolean = true,
    isHighlighted: Boolean = false,
    onPlayAudio: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var showCopiedSnackbar by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.numberInSurah}")
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = if (isPlaying || isHighlighted || isBookmarked) 2.dp else 1.dp,
                color = when {
                    isPlaying -> CleanMinPrimary
                    isHighlighted || isBookmarked -> Color(0xFFC9A227)
                    else -> CleanMinBorder
                },
                shape = RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isPlaying -> CleanMinPrimaryContainer.copy(alpha = 0.35f)
                isHighlighted || isBookmarked -> Color(0xFFFFF8E1)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Ayah Number Badge & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ayah Rosette / Badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CleanMinPrimaryContainer)
                        .border(1.dp, CleanMinPrimary.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${ayah.numberInSurah}",
                        color = CleanMinOnPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                if (isBookmarked) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "📍 Last Seen",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8D6E00),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Action icons: Play, Bookmark, Copy, Share
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Audio Play/Pause Button
                    IconButton(
                        onClick = onPlayAudio,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("play_audio_btn_${ayah.numberInSurah}")
                    ) {
                        if (isLoadingAudio) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = CleanMinPrimary
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircleOutline,
                                contentDescription = if (isPlaying) "Pause Audio" else "Play Audio",
                                tint = if (isPlaying) CleanMinPrimary else CleanMinTextSecondary
                            )
                        }
                    }

                    // Bookmark Button
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("bookmark_btn_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "This is your Last Seen ayah" else "Mark as Last Seen",
                            tint = if (isBookmarked) Color(0xFFC9A227) else CleanMinTextSecondary
                        )
                    }

                    // Copy Button
                    IconButton(
                        onClick = {
                            val copyText = buildString {
                                appendLine(ayah.arabicText)
                                if (showTransliteration && ayah.transliteration.isNotBlank()) {
                                    appendLine(ayah.transliteration)
                                }
                                when (language) {
                                    TranslationLanguage.ENGLISH -> appendLine(ayah.translationEnglish)
                                    TranslationLanguage.HINDI -> appendLine(ayah.translationHindi)
                                    TranslationLanguage.URDU -> appendLine(ayah.translationUrdu)
                                    TranslationLanguage.ALL_THREE -> {
                                        appendLine("EN: ${ayah.translationEnglish}")
                                        appendLine("HI: ${ayah.translationHindi}")
                                        appendLine("UR: ${ayah.translationUrdu}")
                                    }
                                }
                                append("— [Surah $surahName, Ayah ${ayah.numberInSurah}]")
                            }
                            clipboardManager.setText(AnnotatedString(copyText))
                            showCopiedSnackbar = true
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy Ayah Text",
                            tint = CleanMinTextSecondary
                        )
                    }

                    // Share Button
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share Ayah",
                            tint = CleanMinTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Arabic Text with selected calligraphy script
            Text(
                text = ayah.displayArabic(arabicFont),
                fontFamily = arabicFont.getFontFamily(),
                fontSize = arabicFontSize.sp,
                lineHeight = (arabicFontSize * 1.7f).sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Right,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Rtl
                )
            )

            // Phonetic Transliteration (for learning and elderly)
            if (showTransliteration && ayah.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = CleanMinSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinBorder)
                ) {
                    Text(
                        text = ayah.transliteration,
                        fontSize = (translationFontSize - 2f).coerceAtLeast(12f).sp,
                        color = CleanMinPrimary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Translations based on selected language (if enabled)
            if (showTranslation) {
                Spacer(modifier = Modifier.height(12.dp))
                when (language) {
                    TranslationLanguage.ENGLISH -> {
                        TranslationBlock(
                            title = "English (Saheeh)",
                            text = ayah.translationEnglish,
                            fontSize = translationFontSize,
                            color = CleanMinTextSecondary
                        )
                    }
                    TranslationLanguage.HINDI -> {
                        TranslationBlock(
                            title = "हिंदी तर्जुमा",
                            text = ayah.translationHindi,
                            fontSize = translationFontSize,
                            color = CleanMinTextSecondary
                        )
                    }
                    TranslationLanguage.URDU -> {
                        TranslationBlock(
                            title = "اردو ترجمہ",
                            text = ayah.translationUrdu,
                            fontSize = translationFontSize,
                            color = CleanMinTextSecondary,
                            isRtl = true
                        )
                    }
                    TranslationLanguage.ALL_THREE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TranslationBlock(
                                title = "English",
                                text = ayah.translationEnglish,
                                fontSize = translationFontSize - 1f,
                                color = CleanMinTextSecondary
                            )
                            TranslationBlock(
                                title = "हिंदी (Hindi)",
                                text = ayah.translationHindi,
                                fontSize = translationFontSize - 1f,
                                color = CleanMinTextSecondary
                            )
                            TranslationBlock(
                                title = "اردو (Urdu)",
                                text = ayah.translationUrdu,
                                fontSize = translationFontSize - 1f,
                                color = CleanMinTextSecondary,
                                isRtl = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationBlock(
    title: String,
    text: String,
    fontSize: Float,
    color: Color,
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
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.4f).sp,
            color = color,
            textAlign = if (isRtl) TextAlign.Right else TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
            style = if (isRtl) MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
            else MaterialTheme.typography.bodyMedium
        )
    }
}
