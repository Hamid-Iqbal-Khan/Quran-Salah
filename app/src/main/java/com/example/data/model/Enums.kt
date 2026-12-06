package com.example.data.model

enum class TranslationLanguage(val displayName: String, val code: String, val nativeName: String) {
    ENGLISH("English", "en", "English (Saheeh Intl)"),
    HINDI("Hindi", "hi", "हिंदी तर्जुमा"),
    URDU("Urdu", "ur", "اردو ترجمہ"),
    ALL_THREE("All (Trilingual)", "all", "Eng + हिंदी + اردو")
}

enum class UserRole(val displayName: String, val description: String) {
    NORMAL_USER("Normal User", "Browse Quran, Ayah audio, Salah times, nearby mosques"),
    MOSQUE_MANAGER("Mosque Manager", "Manage mosque profile, update daily Salah & Jumu'ah timings"),
    ADMIN("Administrator", "Approve/reject mosques, manage managers, view system stats")
}

enum class MosqueStatus {
    APPROVED,
    PENDING,
    REJECTED
}
