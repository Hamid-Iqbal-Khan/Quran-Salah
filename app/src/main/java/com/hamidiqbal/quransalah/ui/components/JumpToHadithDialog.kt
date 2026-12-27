package com.hamidiqbal.quransalah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.data.model.HadithBookType
import com.hamidiqbal.quransalah.ui.theme.*

@Composable
fun JumpToHadithDialog(
    initialBook: HadithBookType = HadithBookType.SAHIH_BUKHARI,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onJump: (book: HadithBookType, number: Int) -> Unit
) {
    var selectedBook by remember {
        mutableStateOf(if (initialBook == HadithBookType.ALL) HadithBookType.SAHIH_BUKHARI else initialBook)
    }
    var numberText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val maxNumber = if (selectedBook == HadithBookType.SAHIH_BUKHARI) 7563 else 7500
    val bookUrdu = if (selectedBook == HadithBookType.SAHIH_BUKHARI) "صحیح بخاری" else "صحیح مسلم"

    val quickPicks = if (selectedBook == HadithBookType.SAHIH_BUKHARI) {
        listOf(1 to "1 (نیت)", 8 to "8 (ارکان)", 50 to "50 (ایمان)", 6114 to "6114 (اخلاق)", 6306 to "6306 (استغفار)", 7563 to "7563 (کلمتان)")
    } else {
        listOf(8 to "8 (حدیث جبریل)", 55 to "55 (نصیحت)", 223 to "223 (طہارت)", 482 to "482 (نماز)", 2779 to "2779 (روزہ)", 6775 to "6775 (توبہ)")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, CleanMinPrimary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .testTag("jump_to_hadith_dialog"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CleanMinPrimaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = CleanMinPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "حدیث نمبر پر جائیں",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanMinPrimary
                        )
                        Text(
                            text = "Jump to any Hadith in Full Book",
                            fontSize = 11.sp,
                            color = CleanMinTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Book Selection Tabs
                Text(
                    text = "کتاب منتخب فرمائیں (Select Book):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CleanMinTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(HadithBookType.SAHIH_BUKHARI, HadithBookType.SAHIH_MUSLIM).forEach { book ->
                        val isSelected = selectedBook == book
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBook = book },
                            label = {
                                Text(
                                    text = if (book == HadithBookType.SAHIH_BUKHARI) "صحیح بخاری (1–7563)" else "صحیح مسلم (1–7500)",
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CleanMinPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = CleanMinSurfaceVariant,
                                labelColor = CleanMinTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) CleanMinPrimary else CleanMinBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Input Field
                OutlinedTextField(
                    value = numberText,
                    onValueChange = {
                        numberText = it.filter { char -> char.isDigit() }
                        errorMessage = null
                    },
                    label = { Text("حدیث نمبر (1 تا $maxNumber)") },
                    placeholder = { Text("مثال: 1 یا 8 یا 223") },
                    leadingIcon = {
                        Icon(Icons.Filled.Numbers, contentDescription = null, tint = CleanMinPrimary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            val num = numberText.toIntOrNull()
                            if (num != null && num in 1..maxNumber) {
                                onJump(selectedBook, num)
                            } else {
                                errorMessage = "براہ کرم 1 سے $maxNumber کے درمیان درست نمبر درج کریں۔"
                            }
                        }
                    ),
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanMinPrimary,
                        unfocusedBorderColor = CleanMinBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jump_hadith_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick picks
                Text(
                    text = "مشہور احادیث (Quick Access):",
                    fontSize = 11.sp,
                    color = CleanMinTextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickPicks) { (num, label) ->
                        Surface(
                            color = CleanMinSurfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    numberText = num.toString()
                                    errorMessage = null
                                }
                                .border(1.dp, CleanMinBorder, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = CleanMinPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("منسوخ کریں (Cancel)")
                    }

                    Button(
                        onClick = {
                            val num = numberText.toIntOrNull()
                            if (num != null && num in 1..maxNumber) {
                                onJump(selectedBook, num)
                            } else {
                                errorMessage = "براہ کرم 1 سے $maxNumber کے درمیان درست نمبر درج کریں۔"
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("jump_hadith_submit_btn")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مطالعہ کریں (Read)")
                        }
                    }
                }
            }
        }
    }
}
