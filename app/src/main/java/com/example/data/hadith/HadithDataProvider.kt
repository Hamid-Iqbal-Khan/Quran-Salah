package com.example.data.hadith

import com.example.data.model.HadithBookType
import com.example.data.model.HadithCategory
import com.example.data.model.HadithChapter
import com.example.data.model.HadithItem
import com.example.data.model.NarratorInfo

object HadithDataProvider {

    // Authentic Narrators of Kutub al-Sittah
    val NARRATORS = mapOf(
        "abu_hurayrah" to NarratorInfo(
            id = "abu_hurayrah",
            name = "Abu Hurayrah (Abd al-Rahman ibn Sakhr)",
            nameArabic = "أبو هريرة (عبد الرحمن بن صخر الدوسي)",
            honorific = "رضي الله عنه",
            title = "Companion of the Prophet ﷺ • Most Prolific Narrator",
            titleArabic = "راوية الإسلام وصاحب رسول الله ﷺ",
            biography = "Abu Hurayrah embraced Islam in the 7th year after Hijrah (Year of Khaybar). He devoted himself entirely to the companionship of the Prophet ﷺ as one of Ahl al-Suffah. Renowned for his extraordinary memory blessed by the Prophet's supplication, he preserved over 5,374 authentic traditions of Islam.",
            totalNarrationsApprox = 5374,
            deathYearHijri = 59,
            burialPlace = "Al-Baqi Cemetery, Madinah",
            keyVirtues = listOf(
                "Blessed with photographic memory through the Prophet's Dua",
                "Constantly attended the Prophet's gatherings day and night",
                "Fasting regularly and dividing his nights into thirds for prayer and revision"
            )
        ),
        "aisha" to NarratorInfo(
            id = "aisha",
            name = "Aisha bint Abi Bakr (Mother of the Believers)",
            nameArabic = "أم المؤمنين عائشة بنت أبي بكر الصديق",
            honorific = "رضي الله عنها",
            title = "Mother of the Believers • Eminent Jurist & Scholar",
            titleArabic = "أم المؤمنين والفقيهة المحدثة",
            biography = "The beloved wife of the Prophet Muhammad ﷺ and daughter of Abu Bakr as-Siddiq. She was one of the greatest jurists and teachers in early Islam, transmitting over 2,210 traditions, particularly clarifying domestic ethics, prayer in the home, and female jurisprudence.",
            totalNarrationsApprox = 2210,
            deathYearHijri = 58,
            burialPlace = "Al-Baqi Cemetery, Madinah",
            keyVirtues = listOf(
                "Senior Sahaba sought her legal rulings in complex matters of Fiqh",
                "Vast knowledge in Quranic interpretation, medicine, and Arabic poetry",
                "Renowned for extreme generosity and giving all charity away while fasting"
            )
        ),
        "umar" to NarratorInfo(
            id = "umar",
            name = "Umar ibn al-Khattab (Al-Faruq)",
            nameArabic = "أمير المؤمنين عمر بن الخطاب الفاروق",
            honorific = "رضي الله عنه",
            title = "The Second Caliph • Al-Faruq (The Distinguisher of Truth)",
            titleArabic = "الفاروق وثاني الخلفاء الراشدين",
            biography = "One of the greatest leaders in human history. Under his leadership, the Islamic realm expanded with justice, institutions of welfare were established, and several Quranic verses were revealed confirming his righteous opinions (Muwafaqat Umar).",
            totalNarrationsApprox = 537,
            deathYearHijri = 23,
            burialPlace = "Beside the Prophet ﷺ and Abu Bakr in the Sacred Chamber, Madinah",
            keyVirtues = listOf(
                "The Prophet ﷺ said: 'If there were to be a prophet after me, it would have been Umar'",
                "Known for unmatched justice, humility, and fear of Allah",
                "Established the Islamic Hijri calendar and public treasury (Bayt al-Mal)"
            )
        ),
        "anas" to NarratorInfo(
            id = "anas",
            name = "Anas ibn Malik",
            nameArabic = "أنس بن مالك الأنصاري الخزرجي",
            honorific = "رضي الله عنه",
            title = "Servant of the Prophet ﷺ • Khadim ar-Rasul",
            titleArabic = "خادم رسول الله ﷺ",
            biography = "Presented by his mother Umm Sulaym to serve the Prophet ﷺ at the age of ten in Madinah. He served the Prophet ﷺ for 10 full years without ever being reprimanded. He lived a long blessed life in Basra educating thousands of students.",
            totalNarrationsApprox = 2286,
            deathYearHijri = 93,
            burialPlace = "Basra, Iraq (the last surviving Companion in Basra)",
            keyVirtues = listOf(
                "Blessed with abundant offspring, wealth, and long life through the Prophet's Dua",
                "Mastered the exact details of the Prophet's daily habits and worship",
                "Taught legendary scholars of the Tabi'in including Hasan al-Basri and Qatadah"
            )
        ),
        "ibn_umar" to NarratorInfo(
            id = "ibn_umar",
            name = "Abdullah ibn Umar",
            nameArabic = "عبد الله بن عمر بن الخطاب",
            honorific = "رضي الله عنهما",
            title = "Eminent Scholar • Exemplar of Sunnah Emulation",
            titleArabic = "العابد الزاهد وفقيه المدينة",
            biography = "Son of Umar ibn al-Khattab. He was famously meticulous in copying every single physical and spiritual action of the Prophet ﷺ. He refused political turmoil and spent his life teaching in the Prophet's Mosque.",
            totalNarrationsApprox = 2630,
            deathYearHijri = 73,
            burialPlace = "Makkah Al-Mukarramah",
            keyVirtues = listOf(
                "Known for extraordinary devotion in Tahajjud and night prayers",
                "Emulated the Sunnah with strict precision and deep love",
                "One of the 'Four Abdallahs' who shaped early Islamic jurisprudence"
            )
        ),
        "abu_dharr" to NarratorInfo(
            id = "abu_dharr",
            name = "Abu Dharr al-Ghifari",
            nameArabic = "أبو ذر الغفاري (جندب بن جنادة)",
            honorific = "رضي الله عنه",
            title = "Champion of Asceticism & Truthfulness",
            titleArabic = "الزاهد الصادق اللهجة",
            biography = "Among the very earliest converts in Makkah (fourth or fifth). The Prophet ﷺ said of him: 'Neither has the sky shaded, nor has the earth carried, anyone more truthful in speech than Abu Dharr.'",
            totalNarrationsApprox = 281,
            deathYearHijri = 32,
            burialPlace = "Al-Rabadhah, near Madinah",
            keyVirtues = listOf(
                "Renowned for absolute detachment from worldly riches and luxuries",
                "Bold in counseling governors and defending the rights of the impoverished",
                "Known as the exemplar of pure asceticism (Zuhd)"
            )
        ),
        "ali" to NarratorInfo(
            id = "ali",
            name = "Ali ibn Abi Talib (Bab al-Ilm)",
            nameArabic = "أمير المؤمنين علي بن أبي طالب",
            honorific = "رضي الله عنه وكرم الله وجهه",
            title = "The Fourth Caliph • Gate of Knowledge",
            titleArabic = "رابع الخلفاء الراشدين وباب مدينة العلم",
            biography = "Cousin and son-in-law of the Prophet ﷺ, husband of Fatima az-Zahra, and father of al-Hasan and al-Husayn. The first youth to accept Islam. Renowned for unparalleled courage, profound eloquence, and deep judicial wisdom.",
            totalNarrationsApprox = 586,
            deathYearHijri = 40,
            burialPlace = "Najaf, Iraq",
            keyVirtues = listOf(
                "The Prophet ﷺ said: 'I am the city of knowledge and Ali is its gate'",
                "Standard-bearer at the battles of Badr, Uhud, and Khaybar",
                "Master of Arabic eloquence, legal decrees, and spiritual wisdom"
            )
        ),
        "ibn_abbas" to NarratorInfo(
            id = "ibn_abbas",
            name = "Abdullah ibn Abbas",
            nameArabic = "عبد الله بن عباس (حبر الأمة)",
            honorific = "رضي الله عنهما",
            title = "Scholar of the Ummah • Turjuman al-Quran",
            titleArabic = "حبر الأمة وترجمان القرآن",
            biography = "Cousin of the Prophet ﷺ. The Prophet prayed for him: 'O Allah, grant him deep understanding of the religion and teach him the interpretation of the Book.' He became the greatest Quranic commentator among the Sahaba.",
            totalNarrationsApprox = 1660,
            deathYearHijri = 68,
            burialPlace = "Ta'if, Saudi Arabia",
            keyVirtues = listOf(
                "Known as Habr al-Ummah (The Great Scholar of the Nation)",
                "Pioneered thematic and linguistic exegesis (Tafsir) of the Quran",
                "Consulted by Umar ibn al-Khattab alongside senior veterans of Badr"
            )
        )
    )

    val ALL_HADITHS: List<HadithItem> by lazy {
        val bukhariList = BukhariHadiths.getHadiths()
        val muslimList = MuslimHadiths.getHadiths()
        bukhariList + muslimList
    }

    val ALL_CHAPTERS: List<HadithChapter> by lazy {
        BukhariHadiths.BUKHARI_CHAPTERS + MuslimHadiths.MUSLIM_CHAPTERS
    }

    fun getDailyHadith(): HadithItem {
        val hadiths = ALL_HADITHS
        val dayIndex = ((System.currentTimeMillis() / (1000 * 60 * 60 * 24)).toInt() % hadiths.size).let {
            if (it < 0) 0 else it
        }
        return hadiths[dayIndex]
    }

    fun getHadithsByBook(bookType: HadithBookType): List<HadithItem> {
        return if (bookType == HadithBookType.ALL) ALL_HADITHS else ALL_HADITHS.filter { it.bookType == bookType }
    }

    fun getChaptersForBook(bookType: HadithBookType): List<HadithChapter> {
        return when (bookType) {
            HadithBookType.ALL -> ALL_CHAPTERS
            HadithBookType.SAHIH_BUKHARI -> BukhariHadiths.BUKHARI_CHAPTERS
            HadithBookType.SAHIH_MUSLIM -> MuslimHadiths.MUSLIM_CHAPTERS
        }
    }

    fun getHadithsByNarrator(narratorId: String): List<HadithItem> {
        return ALL_HADITHS.filter { it.narrator.id == narratorId }
    }
}
