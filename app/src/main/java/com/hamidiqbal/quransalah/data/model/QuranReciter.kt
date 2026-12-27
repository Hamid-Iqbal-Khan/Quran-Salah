package com.hamidiqbal.quransalah.data.model

data class QuranReciter(
    val id: String,
    val name: String,
    val arabicName: String,
    val style: String,
    val country: String,
    val identifier: String,
    val description: String,
    val isDefault: Boolean = false
) {
    fun getAudioUrl(globalAyahNumber: Int): String {
        return "https://cdn.islamic.network/quran/audio/128/$identifier/$globalAyahNumber.mp3"
    }

    companion object {
        val ALL_RECITERS = listOf(
            QuranReciter(
                id = "alafasy",
                name = "Mishary Rashid Alafasy",
                arabicName = "مشاري بن راشد العفاسي",
                style = "Murattal • Melodic & Clear",
                country = "Kuwait",
                identifier = "ar.alafasy",
                description = "Renowned Kuwaiti Qari and Imam of the Grand Mosque of Kuwait. Renowned for crystal clarity and melodious rhythm.",
                isDefault = true
            ),
            QuranReciter(
                id = "abdulbasit_murattal",
                name = "AbdulBaset AbdulSamad (Murattal)",
                arabicName = "عبد الباسط عبد الصمد (مرتل)",
                style = "Murattal • Classic Egyptian",
                country = "Egypt",
                identifier = "ar.abdulbasitmurattal",
                description = "Legendary Egyptian reciter, widely recognized as one of the greatest Quran reciters in history."
            ),
            QuranReciter(
                id = "abdulbasit_mujawwad",
                name = "AbdulBaset AbdulSamad (Mujawwad)",
                arabicName = "عبد الباسط عبد الصمد (مجود)",
                style = "Mujawwad • Expressive & Slow",
                country = "Egypt",
                identifier = "ar.abdulbasitmujawwad",
                description = "Majestic slow Mujawwad recitation emphasizing the grandeur and intricate Tajweed rules of each verse."
            ),
            QuranReciter(
                id = "husary",
                name = "Mahmoud Khalil Al-Husary",
                arabicName = "محمود خليل الحصري",
                style = "Murattal • Golden Standard Tajweed",
                country = "Egypt",
                identifier = "ar.husary",
                description = "The gold standard of Tajweed articulation and pacing, ideal for study, reflection, and memorization."
            ),
            QuranReciter(
                id = "minshawi",
                name = "Mohamed Siddiq Al-Minshawi",
                arabicName = "محمد صديق المنشاوي",
                style = "Murattal • Deeply Emotional & Reverent",
                country = "Egypt",
                identifier = "ar.minshawi",
                description = "Known for profound spiritual emotion and sorrowful reverence ('Al-Sawt Al-Baki' - The Weeping Voice)."
            ),
            QuranReciter(
                id = "maher_muaiqly",
                name = "Maher Al-Muaiqly",
                arabicName = "ماهر المعيقلي",
                style = "Murattal • Imam of Masjid al-Haram",
                country = "Saudi Arabia",
                identifier = "ar.mahermuaiqly",
                description = "Prominent Imam of the Grand Mosque in Makkah, celebrated for soulful recitation during Taraweeh and daily prayers."
            ),
            QuranReciter(
                id = "shatri",
                name = "Abu Bakr Ash-Shatri",
                arabicName = "أبو بكر الشاطري",
                style = "Murattal • Warm & Heartfelt",
                country = "Saudi Arabia",
                identifier = "ar.shaatree",
                description = "Jeddah-based Imam with a distinctive warm tone and moving intonation beloved worldwide."
            )
        )

        val DEFAULT = ALL_RECITERS.first()

        fun getById(id: String): QuranReciter {
            return ALL_RECITERS.find { it.id == id || it.name.equals(id, ignoreCase = true) || it.identifier == id } ?: DEFAULT
        }
    }
}
