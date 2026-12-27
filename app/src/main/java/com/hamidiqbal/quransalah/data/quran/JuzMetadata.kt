package com.hamidiqbal.quransalah.data.quran

import com.hamidiqbal.quransalah.data.model.JuzInfo

object JuzMetadata {
    val juzList: List<JuzInfo> = listOf(
        JuzInfo(1, "الم", "Alif Lam Meem", 1, "Al-Fatihah", 1, 2, "Al-Baqarah", 141),
        JuzInfo(2, "سَيَقُولُ", "Sayaqool", 2, "Al-Baqarah", 142, 2, "Al-Baqarah", 252),
        JuzInfo(3, "تِلْكَ الرُّسُلُ", "Tilka-r-Rusul", 2, "Al-Baqarah", 253, 3, "Ali 'Imran", 92),
        JuzInfo(4, "لَنْ تَنَالُوا", "Lan Tanaalu", 3, "Ali 'Imran", 93, 4, "An-Nisa", 23),
        JuzInfo(5, "وَالْمُحْصَنَاتُ", "Wal-Muhsanat", 4, "An-Nisa", 24, 4, "An-Nisa", 147),
        JuzInfo(6, "لَا يُحِبُّ اللَّهُ", "La Yuhibbullah", 4, "An-Nisa", 148, 5, "Al-Ma'idah", 81),
        JuzInfo(7, "وَإِذَا سَمِعُوا", "Wa Iza Sami'u", 5, "Al-Ma'idah", 82, 6, "Al-An'am", 110),
        JuzInfo(8, "وَلَوْ أَنَّنَا", "Wa Law Annana", 6, "Al-An'am", 111, 7, "Al-A'raf", 87),
        JuzInfo(9, "قَالَ الْمَلَأُ", "Qalal-Mala'u", 7, "Al-A'raf", 88, 8, "Al-Anfal", 40),
        JuzInfo(10, "وَاعْلَمُوا", "Wa'lamu", 8, "Al-Anfal", 41, 9, "At-Tawbah", 92),
        JuzInfo(11, "يَعْتَذِرُونَ", "Ya'tazirun", 9, "At-Tawbah", 93, 11, "Hud", 5),
        JuzInfo(12, "وَمَا مِنْ دَابَّةٍ", "Wa Ma Min Dabbah", 11, "Hud", 6, 12, "Yusuf", 52),
        JuzInfo(13, "وَمَا أُبَرِّئُ", "Wa Ma Ubarri'u", 12, "Yusuf", 53, 14, "Ibrahim", 52),
        JuzInfo(14, "رُبَمَا", "Rubama", 15, "Al-Hijr", 1, 16, "An-Nahl", 128),
        JuzInfo(15, "سُبْحَانَ الَّذِي", "Subhanallazi", 17, "Al-Isra", 1, 18, "Al-Kahf", 74),
        JuzInfo(16, "قَالَ أَلَمْ", "Qala Alam", 18, "Al-Kahf", 75, 20, "Taha", 135),
        JuzInfo(17, "اقْتَرَبَ", "Iqtaraba", 21, "Al-Anbiya", 1, 22, "Al-Hajj", 78),
        JuzInfo(18, "قَدْ أَفْلَحَ", "Qad Aflaha", 23, "Al-Mu'minun", 1, 25, "Al-Furqan", 20),
        JuzInfo(19, "وَقَالَ الَّذِينَ", "Wa Qalallazina", 25, "Al-Furqan", 21, 27, "An-Naml", 55),
        JuzInfo(20, "أَمَّنْ خَلَقَ", "Amman Khalaq", 27, "An-Naml", 56, 29, "Al-'Ankabut", 45),
        JuzInfo(21, "اتْلُ مَا أُوحِيَ", "Utlu Ma Oohiya", 29, "Al-'Ankabut", 46, 33, "Al-Ahzab", 30),
        JuzInfo(22, "وَمَنْ يَقْنُتْ", "Wa Man Yaqnut", 33, "Al-Ahzab", 31, 36, "Yasin", 27),
        JuzInfo(23, "وَمَا لِيَ", "Wa Maliya", 36, "Yasin", 28, 39, "Az-Zumar", 31),
        JuzInfo(24, "فَمَنْ أَظْلَمُ", "Faman Azlamu", 39, "Az-Zumar", 32, 41, "Fussilat", 46),
        JuzInfo(25, "إِلَيْهِ يُرَدُّ", "Ilayhi Yuraddu", 41, "Fussilat", 47, 45, "Al-Jathiyah", 37),
        JuzInfo(26, "حم", "Ha-Meem", 46, "Al-Ahqaf", 1, 51, "Adh-Dhariyat", 30),
        JuzInfo(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", 51, "Adh-Dhariyat", 31, 57, "Al-Hadid", 29),
        JuzInfo(28, "قَدْ سَمِعَ اللَّهُ", "Qad Sami'allah", 58, "Al-Mujadila", 1, 66, "At-Tahrim", 12),
        JuzInfo(29, "تَبَارَكَ الَّذِي", "Tabarakallazi", 67, "Al-Mulk", 1, 77, "Al-Mursalat", 50),
        JuzInfo(30, "عَمَّ", "'Amma Yatasa'alun", 78, "An-Naba", 1, 114, "An-Nas", 6)
    )

    fun getJuz(number: Int): JuzInfo {
        return juzList.find { it.number == number } ?: juzList.first()
    }
}
