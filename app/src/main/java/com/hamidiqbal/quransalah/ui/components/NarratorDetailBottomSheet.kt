package com.hamidiqbal.quransalah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.HadithItem
import com.hamidiqbal.quransalah.data.model.NarratorInfo
import com.hamidiqbal.quransalah.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NarratorDetailBottomSheet(
    narrator: NarratorInfo,
    narratorHadiths: List<HadithItem>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(CleanMinBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .testTag("narrator_detail_sheet")
        ) {
            // Header with Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = CleanMinPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = narrator.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = narrator.nameArabic,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = CleanMinPrimary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = CleanMinTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Narrations count
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = CleanMinSurfaceVariant),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (narrator.totalNarrationsApprox > 0) "~${narrator.totalNarrationsApprox}" else "—",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Narrations",
                            fontSize = 11.sp,
                            color = CleanMinTextSecondary
                        )
                    }
                }

                // Demise Year
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = CleanMinSurfaceVariant),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${narrator.deathYearHijri} AH",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Passed Away",
                            fontSize = 11.sp,
                            color = CleanMinTextSecondary
                        )
                    }
                }

                // Rest Place
                Card(
                    modifier = Modifier
                        .weight(1.3f)
                        .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = CleanMinSurfaceVariant),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = narrator.burialPlace.split(",").firstOrNull() ?: "Madinah",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CleanMinPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "Burial Place",
                            fontSize = 11.sp,
                            color = CleanMinTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Biography Section
            Text(
                text = "BIOGRAPHY & SCHOLARSHIP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanMinTextSecondary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CleanMinBorder, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = narrator.biography,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Key Virtues
            Text(
                text = "KEY VIRTUES & DISTINCTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanMinTextSecondary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                narrator.keyVirtues.forEach { virtue ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = CleanMinPrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = virtue,
                            fontSize = 12.sp,
                            color = CleanMinTextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
