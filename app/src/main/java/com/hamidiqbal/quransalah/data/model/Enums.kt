package com.hamidiqbal.quransalah.data.model

enum class TranslationLanguage(val displayName: String, val code: String, val nativeName: String) {
    ENGLISH("English", "en", "English (Saheeh Intl)"),
    HINDI("Hindi", "hi", "हिंदी तर्जुमा"),
    URDU("Urdu", "ur", "اردو ترجمہ"),
    ALL_THREE("All (Trilingual)", "all", "Eng + हिंदी + اردو")
}

enum class UserRole(val displayName: String, val description: String) {
    NORMAL_USER("Member", "Browse Quran, Ayah audio, Salah times, nearby mosques"),
    ADMIN("Admin", "Approve or reject mosques and prayer times added by users")
}

enum class MosqueStatus {
    APPROVED,
    PENDING,
    REJECTED
}
