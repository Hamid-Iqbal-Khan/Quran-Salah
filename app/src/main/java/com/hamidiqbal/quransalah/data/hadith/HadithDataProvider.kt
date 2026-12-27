package com.hamidiqbal.quransalah.data.hadith

import com.hamidiqbal.quransalah.data.model.HadithBookType
import com.hamidiqbal.quransalah.data.model.HadithCategory
import com.hamidiqbal.quransalah.data.model.HadithChapter
import com.hamidiqbal.quransalah.data.model.HadithItem
import com.hamidiqbal.quransalah.data.model.NarratorInfo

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
            name = "Ali ibn Abi Talib",
            nameArabic = "أمير المؤمنين علي بن أبي طالب",
            honorific = "رضي الله عنه وكرم الله وجهه",
            title = "The Fourth Caliph • Amir al-Mu'minin",
            titleArabic = "رابع الخلفاء الراشدين",
            biography = "Cousin and son-in-law of the Prophet ﷺ, husband of Fatima az-Zahra, and father of al-Hasan and al-Husayn. The first youth to accept Islam. Renowned for unparalleled courage, profound eloquence, and deep judicial wisdom.",
            totalNarrationsApprox = 586,
            deathYearHijri = 40,
            burialPlace = "Najaf, Iraq",
            keyVirtues = listOf(
                "The Prophet ﷺ said to him: 'You are to me as Harun was to Musa, except that there is no prophet after me' (Bukhari 3706, Muslim 2404)",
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
        ),
        "muawiya" to NarratorInfo(
            id = "muawiya",
            name = "Mu'awiya ibn Abi Sufyan",
            nameArabic = "معاوية بن أبي سفيان",
            honorific = "رضي الله عنهما",
            title = "Companion & Scribe of the Prophet ﷺ",
            titleArabic = "صاحب رسول الله ﷺ وكاتبه",
            biography = "Mu'awiya ibn Abi Sufyan accepted Islam around the Conquest of Makkah and was among those who wrote for the Prophet ﷺ. He governed Ash-Sham for about twenty years under Umar and Uthman, and became caliph in 41 AH after al-Hasan ibn Ali reconciled with him — the year known as 'Am al-Jama'ah (the Year of Unity).",
            totalNarrationsApprox = 163,
            deathYearHijri = 60,
            burialPlace = "Damascus, Syria",
            keyVirtues = listOf(
                "Among the scribes who wrote for the Prophet ﷺ (Sahih Muslim 2501)",
                "Governed Ash-Sham for about two decades",
                "Narrator of 'If Allah wants good for a person, He gives him understanding of the religion' (Bukhari 71)"
            )
        ),
        "adi_ibn_hatim" to NarratorInfo(
            id = "adi_ibn_hatim",
            name = "Adi ibn Hatim at-Ta'i",
            nameArabic = "عدي بن حاتم الطائي",
            honorific = "رضي الله عنه",
            title = "Companion • Chief of the Tribe of Tayy",
            titleArabic = "صاحب رسول الله ﷺ وسيد طيئ",
            biography = "Son of Hatim at-Ta'i, the Arab proverbially famous for generosity. He was a chief of the tribe of Tayy, accepted Islam in the later years of the Prophet's ﷺ life, and remained firm when many tribes apostatised, bringing his people's Zakat to Abu Bakr. He later settled in Kufa and lived to a great age.",
            totalNarrationsApprox = 66,
            deathYearHijri = 68,
            burialPlace = "Kufa, Iraq",
            keyVirtues = listOf(
                "Remained steadfast during the wars of apostasy (Riddah)",
                "Brought the Zakat of his tribe to Abu Bakr as-Siddiq",
                "Narrator of 'Save yourselves from the Fire even with half a date' (Bukhari 1417)"
            )
        ),
        "shaddad_ibn_aws" to NarratorInfo(
            id = "shaddad_ibn_aws",
            name = "Shaddad ibn Aws al-Ansari",
            nameArabic = "شداد بن أوس الأنصاري",
            honorific = "رضي الله عنه",
            title = "Companion • Known for Knowledge and Forbearance",
            titleArabic = "صاحب رسول الله ﷺ",
            biography = "An Ansari Companion from Madinah and nephew of the poet Hassan ibn Thabit. He was known for his knowledge and forbearance, settled in Ash-Sham (Palestine) and taught there until his death.",
            totalNarrationsApprox = 50,
            deathYearHijri = 58,
            burialPlace = "Bayt al-Maqdis (Jerusalem)",
            keyVirtues = listOf(
                "Narrator of Sayyid al-Istighfar (Bukhari 6306)",
                "Narrator of 'Allah has prescribed excellence (Ihsan) in all things' (Muslim 1955)",
                "Known among the Companions for knowledge and forbearance"
            )
        ),
        "tamim_al_dari" to NarratorInfo(
            id = "tamim_al_dari",
            name = "Tamim ibn Aws ad-Dari",
            nameArabic = "تميم بن أوس الداري",
            honorific = "رضي الله عنه",
            title = "Companion • Devoted Worshipper",
            titleArabic = "صاحب رسول الله ﷺ",
            biography = "A Christian from Palestine who came to Madinah in 9 AH and accepted Islam. He was known for long night prayers, and the Prophet ﷺ himself narrated from him the account of al-Jassasah (Sahih Muslim 2942). He later settled in Palestine.",
            totalNarrationsApprox = 0,
            deathYearHijri = 40,
            burialPlace = "Bayt Jibrin, Palestine",
            keyVirtues = listOf(
                "The Prophet ﷺ narrated from him the hadith of al-Jassasah (Muslim 2942)",
                "Renowned for long night prayers and recitation",
                "Narrator of 'The religion is sincerity (Nasihah)' (Muslim 55)"
            )
        ),
        "abu_malik_al_ashari" to NarratorInfo(
            id = "abu_malik_al_ashari",
            name = "Abu Malik al-Ash'ari",
            nameArabic = "أبو مالك الأشعري",
            honorific = "رضي الله عنه",
            title = "Companion from the Ash'ari Tribe of Yemen",
            titleArabic = "صاحب رسول الله ﷺ",
            biography = "A Companion who came to the Prophet ﷺ with the Ash'ari people of Yemen. Scholars differ over his personal name (Ka'b, Ubayd, Amr or al-Harith are mentioned). He settled in Ash-Sham and taught his people the prayer of the Prophet ﷺ; he died in the plague of Amwas.",
            totalNarrationsApprox = 0,
            deathYearHijri = 18,
            burialPlace = "Ash-Sham (died in the plague of Amwas)",
            keyVirtues = listOf(
                "Taught his tribe the prayer of the Prophet ﷺ",
                "Narrator of 'Purity is half of faith' (Muslim 223)",
                "Among the Ash'aris whom the Prophet ﷺ praised"
            )
        ),
        "abu_ayyub_al_ansari" to NarratorInfo(
            id = "abu_ayyub_al_ansari",
            name = "Abu Ayyub al-Ansari (Khalid ibn Zayd)",
            nameArabic = "أبو أيوب الأنصاري (خالد بن زيد)",
            honorific = "رضي الله عنه",
            title = "Host of the Prophet ﷺ in Madinah",
            titleArabic = "مضيف رسول الله ﷺ في المدينة",
            biography = "The Prophet ﷺ stayed in his house when he first arrived in Madinah after the Hijrah. He took part in Badr and the battles that followed, and kept striving in the path of Allah into old age; he died during the expedition to Constantinople.",
            totalNarrationsApprox = 155,
            deathYearHijri = 52,
            burialPlace = "Near the walls of Constantinople (Istanbul)",
            keyVirtues = listOf(
                "Hosted the Prophet ﷺ in his home upon the Hijrah",
                "Present at Badr and the battles after it",
                "Narrator of the six fasts of Shawwal (Muslim 1164)"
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
