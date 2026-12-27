package com.hamidiqbal.quransalah.data.model

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val nameTranslation: String,
    val versesCount: Int,
    val revelationType: String, // "Meccan" or "Medinan"
    val startingJuz: Int,
    val bismillahPre: Boolean = true
)

data class JuzInfo(
    val number: Int,
    val nameArabic: String,
    val nameTransliteration: String,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val endSurahNumber: Int,
    val endSurahName: String,
    val endAyah: Int
) {
    val juzNumber: Int get() = number
    val nameEnglish: String get() = nameTransliteration
}

data class Ayah(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val transliteration: String,
    val translationEnglish: String,
    val translationHindi: String,
    val translationUrdu: String,
    val surahNumber: Int,
    val juzNumber: Int,
    val isSajdah: Boolean = false,
    val audioUrl: String = ""
)
