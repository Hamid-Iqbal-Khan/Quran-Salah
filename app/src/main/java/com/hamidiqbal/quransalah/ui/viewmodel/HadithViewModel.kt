package com.hamidiqbal.quransalah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.hadith.HadithFullBookService
import com.hamidiqbal.quransalah.data.model.HadithBookType
import com.hamidiqbal.quransalah.data.model.HadithCategory
import com.hamidiqbal.quransalah.data.model.HadithChapter
import com.hamidiqbal.quransalah.data.model.HadithItem
import com.hamidiqbal.quransalah.data.model.NarratorInfo
import com.hamidiqbal.quransalah.data.model.TranslationLanguage
import com.hamidiqbal.quransalah.data.repository.HadithRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class HadithScreenViewMode {
    HADITHS,    // احادیث کا مطالعہ (Reading Hadiths)
    CHAPTERS    // کتب و ابواب کی فہرست (Books & Chapters Index)
}

class HadithViewModel(
    private val hadithRepository: HadithRepository = HadithRepository()
) : ViewModel() {

    val allHadiths: List<HadithItem> = hadithRepository.getAllHadiths()
    val dailyHadith: HadithItem = hadithRepository.getDailyHadith()
    val allNarrators: List<NarratorInfo> = hadithRepository.getAllNarrators()

    private val _dynamicHadiths = MutableStateFlow<List<HadithItem>>(emptyList())

    private val _viewMode = MutableStateFlow(HadithScreenViewMode.HADITHS)
    val viewMode: StateFlow<HadithScreenViewMode> = _viewMode.asStateFlow()

    private val _selectedBook = MutableStateFlow(HadithBookType.ALL)
    val selectedBook: StateFlow<HadithBookType> = _selectedBook.asStateFlow()

    private val _selectedChapter = MutableStateFlow<HadithChapter?>(null)
    val selectedChapter: StateFlow<HadithChapter?> = _selectedChapter.asStateFlow()

    private val _selectedCategory = MutableStateFlow<HadithCategory?>(null)
    val selectedCategory: StateFlow<HadithCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(TranslationLanguage.URDU)
    val selectedLanguage: StateFlow<TranslationLanguage> = _selectedLanguage.asStateFlow()

    private val _selectedNarratorForDetail = MutableStateFlow<NarratorInfo?>(null)
    val selectedNarratorForDetail: StateFlow<NarratorInfo?> = _selectedNarratorForDetail.asStateFlow()

    private val _isLoadingHadith = MutableStateFlow(false)
    val isLoadingHadith: StateFlow<Boolean> = _isLoadingHadith.asStateFlow()

    val bookmarkedHadithIds: StateFlow<Set<Int>> = hadithRepository.bookmarkedIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val availableChapters: StateFlow<List<HadithChapter>> = _selectedBook.map { book ->
        hadithRepository.getChaptersForBook(book)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), hadithRepository.getChaptersForBook(HadithBookType.ALL))

    val filteredChapters: StateFlow<List<HadithChapter>> = combine(
        availableChapters,
        _searchQuery
    ) { chapters, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            chapters
        } else {
            chapters.filter { ch ->
                ch.chapterNumber.toString() == q ||
                        ch.titleEnglish.contains(q, ignoreCase = true) ||
                        ch.titleArabic.contains(q, ignoreCase = true) ||
                        ch.titleUrdu.contains(q, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCombinedHadiths: StateFlow<List<HadithItem>> = _dynamicHadiths.map { dynamicList ->
        (dynamicList + allHadiths).distinctBy { "${it.bookType.id}_${it.hadithNumber}" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allHadiths)

    val filteredHadiths: StateFlow<List<HadithItem>> = combine(
        _selectedBook,
        _selectedChapter,
        _selectedCategory,
        _searchQuery,
        combine(bookmarkedHadithIds, allCombinedHadiths) { b, h -> b to h }
    ) { book, chapter, category, query, (bookmarks, hadithList) ->
        val q = query.trim().lowercase()

        hadithList.filter { hadith ->
            val matchesBook = book == HadithBookType.ALL || hadith.bookType == book
            val matchesChapter = chapter == null ||
                    hadith.chapter.equals(chapter.titleEnglish, ignoreCase = true) ||
                    hadith.chapterArabic.contains(chapter.titleArabic, ignoreCase = true) ||
                    (chapter.titleUrdu.isNotBlank() && hadith.chapterUrdu.contains(chapter.titleUrdu, ignoreCase = true))
            val matchesCat = category == null || hadith.category == category
            val matchesQuery = q.isEmpty() ||
                    hadith.hadithNumber.toString() == q ||
                    hadith.matnArabic.contains(q, ignoreCase = true) ||
                    hadith.translationEnglish.contains(q, ignoreCase = true) ||
                    hadith.translationUrdu.contains(q, ignoreCase = true) ||
                    hadith.translationHindi.contains(q, ignoreCase = true) ||
                    hadith.narrator.name.contains(q, ignoreCase = true) ||
                    hadith.narrator.nameArabic.contains(q, ignoreCase = true) ||
                    hadith.bookName.contains(q, ignoreCase = true) ||
                    hadith.bookNameUrdu.contains(q, ignoreCase = true) ||
                    hadith.chapter.contains(q, ignoreCase = true) ||
                    hadith.chapterUrdu.contains(q, ignoreCase = true) ||
                    hadith.reference.contains(q, ignoreCase = true) ||
                    hadith.explanation.contains(q, ignoreCase = true)

            matchesBook && matchesChapter && matchesCat && matchesQuery
        }.map { hadith ->
            hadith.copy(isBookmarked = bookmarks.contains(hadith.id))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allHadiths)

    fun setViewMode(mode: HadithScreenViewMode) {
        _viewMode.value = mode
    }

    fun selectBook(book: HadithBookType) {
        _selectedBook.value = book
        _selectedChapter.value = null // reset chapter filter when switching books
    }

    fun selectChapter(chapter: HadithChapter?) {
        _selectedChapter.value = chapter
        if (chapter != null) {
            _selectedBook.value = chapter.bookType
            _viewMode.value = HadithScreenViewMode.HADITHS
        }
    }

    fun selectCategory(category: HadithCategory?) {
        _selectedCategory.value = category
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun setLanguage(language: TranslationLanguage) {
        _selectedLanguage.value = language
    }

    fun showNarratorDetails(narrator: NarratorInfo?) {
        _selectedNarratorForDetail.value = narrator
    }

    fun toggleBookmark(hadithId: Int) {
        hadithRepository.toggleBookmark(hadithId)
    }

    fun jumpToHadith(book: HadithBookType, number: Int, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoadingHadith.value = true
            try {
                val targetBook = if (book == HadithBookType.ALL) HadithBookType.SAHIH_BUKHARI else book
                val item = HadithFullBookService.getHadithByNumber(targetBook, number)
                _dynamicHadiths.value = listOf(item) + _dynamicHadiths.value
                _selectedBook.value = targetBook
                _selectedChapter.value = null
                _selectedCategory.value = null
                _searchQuery.value = number.toString()
                _viewMode.value = HadithScreenViewMode.HADITHS
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            } finally {
                _isLoadingHadith.value = false
            }
        }
    }

    fun getHadithsForNarrator(narratorId: String): List<HadithItem> {
        val bookmarks = bookmarkedHadithIds.value
        return hadithRepository.getHadithsByNarrator(narratorId).map {
            it.copy(isBookmarked = bookmarks.contains(it.id))
        }
    }
}

