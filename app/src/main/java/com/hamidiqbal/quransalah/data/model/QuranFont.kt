package com.hamidiqbal.quransalah.data.model

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.hamidiqbal.quransalah.R

enum class QuranArabicFont(
    val id: String,
    val displayName: String,
    val subTitle: String,
    val sampleWord: String
) {
    INDO_PAK(
        id = "indopak",
        displayName = "Indo-Pak Script",
        subTitle = "South Asian Naskh • Pakistani / Indian Mushaf style",
        sampleWord = "ذٰلِكَ الْكِتٰبُ لَا رَيْبَ ۖۚۛ فِیْهِ"
    ),
    UTHMANI(
        id = "uthmani",
        displayName = "Uthmani (Madinah)",
        subTitle = "King Fahd Complex Medina Hafs Standard",
        sampleWord = "الٓمٓ ۝١ ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ"
    ),
    AMIRI(
        id = "amiri",
        displayName = "Amiri Classical Naskh",
        subTitle = "High Royal Quranic Typography & Traditional Ligatures",
        sampleWord = "الٓمٓ ۝١ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ"
    ),
    SCHEHERAZADE(
        id = "scheherazade",
        displayName = "Scheherazade New",
        subTitle = "Clear, High Legibility Modern Quran Font",
        sampleWord = "الٓمٓ ۝١ ذٰلِكَ الْكِتَابُ لَا رَيْبَ"
    );

    fun getFontFamily(): FontFamily {
        return when (this) {
            INDO_PAK -> FontFamily(Font(R.font.font_indopak, weight = FontWeight.Normal))
            UTHMANI -> FontFamily(Font(R.font.font_uthmani, weight = FontWeight.Normal))
            AMIRI -> FontFamily(Font(R.font.font_amiri, weight = FontWeight.Normal))
            SCHEHERAZADE -> FontFamily(Font(R.font.font_scheherazade, weight = FontWeight.Normal))
        }
    }
}
