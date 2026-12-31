package com.hamidiqbal.quransalah.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.ui.theme.*

/** One entry on the Sources & Credits page. */
private data class SourceCredit(
    val icon: ImageVector,
    val title: String,
    val details: String
)

private val SOURCES = listOf(
    SourceCredit(
        Icons.Filled.MenuBook,
        "Quran text (Uthmani)",
        "Arabic text from the Tanzil Project (tanzil.net), delivered by the AlQuran Cloud API (alquran.cloud)."
    ),
    SourceCredit(
        Icons.Filled.TextFields,
        "Indo-Pak Quran script",
        "\"Naskh Nastaleeq IndoPak\" Quran text (v9.6.1, Madinah version) and the \"AlQuran IndoPak by QuranWBW\" " +
            "font by Ayman Siddiqui & R. Siddiqua for QuranWBW.com and Quran.com " +
            "(github.com/marwan/indopak-quran-text). Used unmodified, with thanks, as Sadaqa-e-Jaria."
    ),
    SourceCredit(
        Icons.Filled.Translate,
        "Quran translations",
        "English: Saheeh International. Hindi: Suhel Farooq Khan & Saifur Rahman Nadwi. " +
            "Urdu: Fateh Muhammad Jalandhry. Delivered by the AlQuran Cloud API."
    ),
    SourceCredit(
        Icons.Filled.RecordVoiceOver,
        "Quran recitation audio",
        "Verse-by-verse recitations served by the Islamic Network CDN (cdn.islamic.network)."
    ),
    SourceCredit(
        Icons.Filled.FormatQuote,
        "Hadith books",
        "Sahih al-Bukhari, Sahih Muslim, Jami' at-Tirmidhi, Sunan Abi Dawud, Sunan an-Nasa'i and Sunan Ibn Majah " +
            "(Arabic, English and Urdu) from the open hadith-api by Fawaz Ahmed (github.com/fawazahmed0/hadith-api), " +
            "following sunnah.com numbering. Authenticity grades are those of the cited scholars " +
            "(e.g. Al-Albani, Zubair Ali Zai, Shuaib Al-Arnaut)."
    ),
    SourceCredit(
        Icons.Filled.Verified,
        "Selected Hadiths",
        "Each hadith, its narrator and number were cross-checked against sunnah.com and the original Arabic. " +
            "Hindi renderings were checked against the verified Arabic and Urdu meaning."
    ),
    SourceCredit(
        Icons.Filled.Schedule,
        "Prayer times",
        "Calculated on your phone from your location: Fajr and Isha at 18° below the horizon, " +
            "Asr by the Hanafi method (shadow twice an object's length). A mosque's own jamaat times replace these once added and approved."
    ),
    SourceCredit(
        Icons.Filled.Explore,
        "Qibla direction",
        "Great-circle bearing from your current GPS location to the Kaaba (21.4225° N, 39.8262° E), " +
            "measured from true North."
    ),
    SourceCredit(
        Icons.Filled.Mosque,
        "Nearby mosques & maps",
        "Mosque locations © OpenStreetMap contributors (Open Database License), via the Overpass API. " +
            "Directions open in Google Maps."
    ),
    SourceCredit(
        Icons.Filled.ShoppingBag,
        "Shop photos",
        "Sample product photos are free-licence images from Unsplash (unsplash.com/license), " +
            "used as placeholders until the shop's own product photos are added."
    )
)

/**
 * "About this app" opened from Profile. Contains a nested "Sources & Credits" page so
 * attribution lives here instead of on the main screens.
 */
@Composable
fun AboutAppDialog(onDismiss: () -> Unit) {
    var showSources by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (showSources) {
                BackHandler { showSources = false }
                SourcesPage(onBack = { showSources = false })
            } else {
                AboutPage(onBack = onDismiss, onOpenSources = { showSources = true })
            }
        }
    }
}

@Composable
private fun AboutPage(onBack: () -> Unit, onOpenSources: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: ""
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        AboutTopBar(title = "About this app", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CleanMinPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("Quran & Salah", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (version.isNotBlank()) {
                Text("Version $version", fontSize = 12.sp, color = CleanMinTextMuted)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Quran, prayer times, Qibla and authentic Hadith — in one place.",
                fontSize = 13.sp,
                color = CleanMinTextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenSources),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = CleanMinPrimary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Sources & Credits", fontWeight = FontWeight.Bold)
                    Text("Where the Quran, Hadith and data come from", fontSize = 12.sp, color = CleanMinTextMuted)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = CleanMinTextMuted)
            }
        }

        val ctx = androidx.compose.ui.platform.LocalContext.current
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(PRIVACY_POLICY_URL))
                        )
                    }
                },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = CleanMinPrimary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Privacy policy", fontWeight = FontWeight.Bold)
                    Text("What we collect, why, and how to delete your account", fontSize = 12.sp, color = CleanMinTextMuted)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = CleanMinTextMuted)
            }
        }
    }
}

const val PRIVACY_POLICY_URL = "https://github.com/Hamid-Iqbal-Khan/Quran-Salah/blob/main/docs/PRIVACY_POLICY.md"

@Composable
private fun SourcesPage(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        AboutTopBar(title = "Sources & Credits", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(SOURCES) { s ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(Modifier.padding(14.dp)) {
                        Icon(s.icon, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(s.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(s.details, fontSize = 12.sp, lineHeight = 17.sp, color = CleanMinTextSecondary)
                        }
                    }
                }
            }
            item {
                Text(
                    "May Allah reward everyone whose work made this app possible.",
                    fontSize = 12.sp,
                    color = CleanMinTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
