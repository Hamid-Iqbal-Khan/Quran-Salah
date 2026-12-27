package com.hamidiqbal.quransalah.data.repository

import com.hamidiqbal.quransalah.data.hadith.HadithDataProvider
import com.hamidiqbal.quransalah.data.model.HadithCategory
import com.hamidiqbal.quransalah.data.model.HadithItem
import com.hamidiqbal.quransalah.data.model.NarratorInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class HadithRepository {

    private val bookmarkedHadithIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedIds: Flow<Set<Int>> = bookmarkedHadithIds.asStateFlow()

    fun getAllHadiths(): List<HadithItem> = HadithDataProvider.ALL_HADITHS

    fun getDailyHadith(): HadithItem = HadithDataProvider.getDailyHadith()

    fun getHadithsByBook(bookType: com.hamidiqbal.quransalah.data.model.HadithBookType): List<HadithItem> =
        HadithDataProvider.getHadithsByBook(bookType)

    fun getChaptersForBook(bookType: com.hamidiqbal.quransalah.data.model.HadithBookType): List<com.hamidiqbal.quransalah.data.model.HadithChapter> =
        HadithDataProvider.getChaptersForBook(bookType)

    fun getNarrator(narratorId: String): NarratorInfo? = HadithDataProvider.NARRATORS[narratorId]

    fun getAllNarrators(): List<NarratorInfo> = HadithDataProvider.NARRATORS.values.toList()

    fun getHadithsByNarrator(narratorId: String): List<HadithItem> = HadithDataProvider.getHadithsByNarrator(narratorId)

    suspend fun searchHadiths(
        query: String,
        category: HadithCategory? = null
    ): List<HadithItem> = withContext(Dispatchers.Default) {
        val q = query.trim().lowercase()
        HadithDataProvider.ALL_HADITHS.filter { hadith ->
            val matchesCategory = category == null || hadith.category == category
            val matchesQuery = q.isEmpty() ||
                    hadith.matnArabic.contains(q, ignoreCase = true) ||
                    hadith.translationEnglish.contains(q, ignoreCase = true) ||
                    hadith.translationUrdu.contains(q, ignoreCase = true) ||
                    hadith.translationHindi.contains(q, ignoreCase = true) ||
                    hadith.narrator.name.contains(q, ignoreCase = true) ||
                    hadith.narrator.nameArabic.contains(q, ignoreCase = true) ||
                    hadith.bookName.contains(q, ignoreCase = true) ||
                    hadith.reference.contains(q, ignoreCase = true) ||
                    hadith.explanation.contains(q, ignoreCase = true)

            matchesCategory && matchesQuery
        }
    }

    fun toggleBookmark(hadithId: Int): Boolean {
        val current = bookmarkedHadithIds.value.toMutableSet()
        val isNowBookmarked = if (current.contains(hadithId)) {
            current.remove(hadithId)
            false
        } else {
            current.add(hadithId)
            true
        }
        bookmarkedHadithIds.value = current
        return isNowBookmarked
    }

    fun isBookmarked(hadithId: Int): Boolean {
        return bookmarkedHadithIds.value.contains(hadithId)
    }
}
