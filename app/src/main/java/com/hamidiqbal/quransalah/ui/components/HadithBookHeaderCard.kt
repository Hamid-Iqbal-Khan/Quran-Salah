package com.hamidiqbal.quransalah.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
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
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun HadithBookHeaderCard(
    book: HadithBookType,
    onClearBookFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, CleanMinPrimary.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .testTag("hadith_book_header_card"),
        colors = CardDefaults.cardColors(containerColor = CleanMinPrimaryContainer.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background rosette accent
            IslamicArabesqueRosette(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 24.dp, y = (-12).dp)
                    .size(140.dp),
                color = CleanMinPrimary,
                alpha = 0.08f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Top row: Badges and Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CleanMinPrimary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "صحیح مستند",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            color = CleanMinSurfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CleanMinBorder)
                        ) {
                            Text(
                                text = "${book.totalHadithsCount} احادیث مبارکہ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanMinPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onClearBookFilter,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Show All Books",
                            tint = CleanMinTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Arabic & Urdu Book Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.titleArabic,
                            fontFamily = FontFamily.Serif,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary,
                            style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = book.titleUrdu,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${book.titleEnglish}",
                                fontSize = 13.sp,
                                color = CleanMinTextSecondary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = CleanMinPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Author in Urdu & English
                Text(
                    text = "مؤلف: ${book.authorUrdu} (${book.authorEnglish})",
                    fontSize = 12.sp,
                    color = CleanMinPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Urdu Description
                Text(
                    text = book.descriptionUrdu,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = CleanMinTextPrimary,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
                )
            }
        }
    }
}
