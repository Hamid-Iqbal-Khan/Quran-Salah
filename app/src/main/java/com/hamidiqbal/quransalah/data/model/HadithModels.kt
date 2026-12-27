package com.hamidiqbal.quransalah.data.model

enum class HadithCategory(
    val title: String,
    val titleArabic: String,
    val description: String,
    val iconName: String
) {
    FAITH(
        title = "Faith & Imaan",
        titleArabic = "عقيدة وإيمان",
        description = "Foundations of belief in Allah, intention, destiny, and sincerity",
        iconName = "Favorite"
    ),
    SALAH_WORSHIP(
        title = "Salah & Worship",
        titleArabic = "الصلاة والطهور",
        description = "Rules, virtues, and spiritual devotion in prayer and purification",
        iconName = "Mosque"
    ),
    CHARACTER_MANNERS(
        title = "Good Character & Akhlaq",
        titleArabic = "حسن الخلق والأدب",
        description = "Truthfulness, humility, mercy, controlling anger, and noble conduct",
        iconName = "SentimentSatisfied"
    ),
    CHARITY_SADAQAH(
        title = "Charity & Kindness",
        titleArabic = "الصدقة والإحسان",
        description = "Generosity, helping the needy, feeding the hungry, and smiling as charity",
        iconName = "VolunteerActivism"
    ),
    KNOWLEDGE(
        title = "Seeking Knowledge",
        titleArabic = "طلب العلم والحكمة",
        description = "Virtues of scholars, teaching, wisdom, and pursuing Islamic learning",
        iconName = "School"
    ),
    DHIKR_DUA(
        title = "Dhikr & Supplication",
        titleArabic = "الذكر والدعاء",
        description = "Remembrance of Allah, seeking forgiveness, and daily supplications",
        iconName = "AutoAwesome"
    ),
    FAMILY_SOCIETY(
        title = "Family & Social Ties",
        titleArabic = "صلة الرحم والمعاملات",
        description = "Kindness to parents, spouses, children, neighbors, and the community",
        iconName = "People"
    ),
    FASTING_RAMADAN(
        title = "Fasting & Patience",
        titleArabic = "الصيام والصبر",
        description = "Spiritual rewards of Ramadan, voluntary fasting, and perseverance",
        iconName = "NightsStay"
    )
}

data class NarratorInfo(
    val id: String,
    val name: String,
    val nameArabic: String,
    val honorific: String = "رضي الله عنه",
    val title: String,
    val titleArabic: String,
    val biography: String,
    val totalNarrationsApprox: Int,
    val deathYearHijri: Int,
    val burialPlace: String,
    val keyVirtues: List<String>
)

enum class HadithBookType(
    val id: String,
    val titleEnglish: String,
    val titleArabic: String,
    val titleUrdu: String,
    val authorEnglish: String,
    val authorArabic: String,
    val authorUrdu: String,
    val totalHadithsCount: Int,
    val descriptionEnglish: String,
    val descriptionUrdu: String
) {
    ALL(
        id = "all",
        titleEnglish = "All Books",
        titleArabic = "جميع الكتب",
        titleUrdu = "تمام کتب احادیث",
        authorEnglish = "Kutub al-Sittah & Authentic Compilations",
        authorArabic = "أئمة الحديث النبوي الشريف",
        authorUrdu = "کتب صحاح ستہ و مستند کتب احادیث",
        totalHadithsCount = 15000,
        descriptionEnglish = "Explore authentic traditions from Sahih al-Bukhari and Sahih Muslim with Urdu and English translations.",
        descriptionUrdu = "صحیح بخاری اور صحیح مسلم کے مستند ترین مجموعہ ہائے احادیث کا مکمل اردو ترجمے کے ساتھ مطالعہ فرمائیں۔"
    ),
    SAHIH_BUKHARI(
        id = "bukhari",
        titleEnglish = "Sahih al-Bukhari",
        titleArabic = "صحيح البخاري",
        titleUrdu = "صحیح بخاری",
        authorEnglish = "Imam Muhammad al-Bukhari (194–256 AH)",
        authorArabic = "الإمام محمد بن إسماعيل البخاري",
        authorUrdu = "امام محمد بن اسماعیل بخاری رحمہ اللہ",
        totalHadithsCount = 7563,
        descriptionEnglish = "The most authentic book after the Holy Quran. Celebrated worldwide for its supreme level of transmission rigor and jurisprudential headings.",
        descriptionUrdu = "قرآن کریم کے بعد روئے زمین پر سب سے صحیح ترین کتاب۔ امام بخاری نے سولہ سال کی کڑی محنت و تحقیق سے اسے مرتب فرمایا۔"
    ),
    SAHIH_MUSLIM(
        id = "muslim",
        titleEnglish = "Sahih Muslim",
        titleArabic = "صحيح مسلم",
        titleUrdu = "صحیح مسلم",
        authorEnglish = "Imam Muslim ibn al-Hajjaj (204–261 AH)",
        authorArabic = "الإمام مسلم بن الحجاج القشيري النيسابوري",
        authorUrdu = "امام مسلم بن حجاج نیشاپوری رحمہ اللہ",
        totalHadithsCount = 7500,
        descriptionEnglish = "The second pillar of the Sahihayn. Renowned for its thematic purity, unified chains of transmission, and rigorous verification.",
        descriptionUrdu = "کتب حدیث میں صحیح بخاری کے بعد دوسرا سب سے مستند اور معتبر مجموعہ، بہترین ابواب اور مسلسل اسناد کی ترتیب کے ساتھ۔"
    )
}

data class HadithChapter(
    val id: String,
    val bookType: HadithBookType,
    val chapterNumber: Int,
    val titleEnglish: String,
    val titleArabic: String,
    val titleUrdu: String,
    val hadithCountApprox: Int = 0
)

data class HadithItem(
    val id: Int,
    val hadithNumber: Int,
    val bookName: String,
    val bookNameArabic: String,
    val bookNameUrdu: String = if (bookName.contains("Bukhari", ignoreCase = true)) "صحیح بخاری" else "صحیح مسلم",
    val bookType: HadithBookType = if (bookName.contains("Bukhari", ignoreCase = true)) HadithBookType.SAHIH_BUKHARI else if (bookName.contains("Muslim", ignoreCase = true)) HadithBookType.SAHIH_MUSLIM else HadithBookType.ALL,
    val chapter: String,
    val chapterArabic: String,
    val chapterUrdu: String = "",
    val category: HadithCategory,
    val narrator: NarratorInfo,
    val matnArabic: String,
    val translationEnglish: String,
    val translationUrdu: String,
    val translationHindi: String = "",
    val grade: String = "Sahih (Authentic)",
    val reference: String,
    val explanation: String,
    val isBookmarked: Boolean = false
)
