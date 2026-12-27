package com.hamidiqbal.quransalah.data.quran

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hamidiqbal.quransalah.data.model.Ayah
import com.hamidiqbal.quransalah.data.model.QuranArabicFont

/**
 * Indo-Pak (South Asian Naskh) Quran text, one line per ayah in Mushaf order (6,236 lines).
 *
 * Source: "Naskh Nastaleeq IndoPak" text v9.6.1 (Madinah version) and the matching
 * "AlQuran IndoPak by QuranWBW" font, made by Ayman Siddiqui & R. Siddiqua for
 * QuranWBW.com / Quran.com (https://github.com/marwan/indopak-quran-text).
 * Used unmodified with credits, for Sadaqa-e-Jaria — not to be sold.
 *
 * The text uses private-use characters for the round ayah markers, so it only renders
 * correctly with font_indopak.ttf. Copy/share keeps using the standard Unicode text.
 */
object IndoPakQuranText {

    private const val ASSET_FILE = "quran_indopak.txt"
    private const val TOTAL_AYAHS = 6236

    /** Snapshot state so the reader recomposes once the text has loaded. */
    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    @Volatile
    private var loading = false

    fun load(context: Context) {
        if (lines.isNotEmpty() || loading) return
        loading = true
        val appContext = context.applicationContext
        Thread {
            val loaded = try {
                appContext.assets.open(ASSET_FILE)
                    .bufferedReader(Charsets.UTF_8)
                    .readLines()
                    .take(TOTAL_AYAHS)
            } catch (e: Exception) {
                emptyList()
            }
            Handler(Looper.getMainLooper()).post {
                if (loaded.size == TOTAL_AYAHS) lines = loaded
                loading = false
            }
        }.start()
    }

    /** Indo-Pak text for a global ayah number (1..6236), or null if not available. */
    fun ayah(globalNumber: Int): String? =
        lines.getOrNull(globalNumber - 1)?.takeIf { it.isNotBlank() }

    /** Bismillah in Indo-Pak script (Al-Fatihah 1:1 without its ayah marker). */
    val bismillah: String?
        get() = lines.firstOrNull()?.let { stripAyahMarker(it) }

    /** True when the text already ends with the font's own round ayah-number marker. */
    fun hasBuiltInAyahMarker(text: String): Boolean =
        text.trimEnd().lastOrNull()?.code in 0xF500..0xF8FF

    fun stripAyahMarker(text: String): String =
        text.filter { it.code !in 0xF500..0xF8FF && it != '۟' }.trim()
}

/** Arabic text to show in the reader for the selected script. */
fun Ayah.displayArabic(font: QuranArabicFont): String =
    if (font == QuranArabicFont.INDO_PAK) IndoPakQuranText.ayah(globalNumber) ?: arabicText
    else arabicText

/** Bismillah text matching the selected script. */
fun bismillahFor(font: QuranArabicFont): String =
    if (font == QuranArabicFont.INDO_PAK) IndoPakQuranText.bismillah ?: DEFAULT_BISMILLAH
    else DEFAULT_BISMILLAH

const val DEFAULT_BISMILLAH = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
