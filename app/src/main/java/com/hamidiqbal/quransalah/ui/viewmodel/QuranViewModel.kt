package com.hamidiqbal.quransalah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.audio.AudioPlaybackState
import com.hamidiqbal.quransalah.data.audio.AyahAudioPlayer
import com.hamidiqbal.quransalah.data.local.BookmarkEntity
import com.hamidiqbal.quransalah.data.local.LastReadEntity
import com.hamidiqbal.quransalah.data.local.ReadingHistoryEntity
import com.hamidiqbal.quransalah.data.model.Ayah
import com.hamidiqbal.quransalah.data.model.JuzInfo
import com.hamidiqbal.quransalah.data.model.QuranReciter
import com.hamidiqbal.quransalah.data.model.SurahInfo
import com.hamidiqbal.quransalah.data.model.TranslationLanguage
import com.hamidiqbal.quransalah.data.repository.QuranRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class QuranReadingMode(val title: String, val description: String) {
    VERSE_BY_VERSE("Ayah View", "Card-by-card layout with audio and bookmark actions"),
    MUSHAF_PAGE("Mushaf Page", "Continuous full-page Arabic Quran recitation")
}

sealed class QuranReaderTarget {
    data class SurahTarget(val surah: SurahInfo) : QuranReaderTarget()
    data class JuzTarget(val juz: JuzInfo) : QuranReaderTarget()
}

class QuranViewModel(
    private val quranRepository: QuranRepository,
    val audioPlayer: AyahAudioPlayer,
    private val favoritesPrefs: android.content.SharedPreferences? = null
) : ViewModel() {

    val surahs: List<SurahInfo> = quranRepository.getAllSurahs()
    val juzList: List<JuzInfo> = quranRepository.getAllJuz()

    // ---- Favourite Surahs / Paras (stored in SharedPreferences so the Room DB is untouched) ----
    private val _favoriteSurahs = MutableStateFlow(loadFavorites(KEY_FAV_SURAHS))
    val favoriteSurahs: StateFlow<Set<Int>> = _favoriteSurahs.asStateFlow()

    private val _favoriteJuz = MutableStateFlow(loadFavorites(KEY_FAV_JUZ))
    val favoriteJuz: StateFlow<Set<Int>> = _favoriteJuz.asStateFlow()

    // ---- Ayah to scroll to after opening the reader (e.g. from a bookmark) ----
    private val _pendingScrollTarget = MutableStateFlow<Pair<Int, Int>?>(null)
    val pendingScrollTarget: StateFlow<Pair<Int, Int>?> = _pendingScrollTarget.asStateFlow()

    fun consumePendingScroll() {
        _pendingScrollTarget.value = null
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        val updated = _favoriteSurahs.value.toMutableSet().apply {
            if (!add(surahNumber)) remove(surahNumber)
        }
        _favoriteSurahs.value = updated
        saveFavorites(KEY_FAV_SURAHS, updated)
    }

    fun toggleFavoriteJuz(juzNumber: Int) {
        val updated = _favoriteJuz.value.toMutableSet().apply {
            if (!add(juzNumber)) remove(juzNumber)
        }
        _favoriteJuz.value = updated
        saveFavorites(KEY_FAV_JUZ, updated)
    }

    /** Real surah name for a surah number (bookmarks made while reading a Para stored the Para title). */
    fun surahDisplayName(surahNumber: Int, fallback: String): String =
        surahs.find { it.number == surahNumber }?.nameEnglish ?: fallback

    private fun loadFavorites(key: String): Set<Int> =
        favoritesPrefs?.getStringSet(key, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()

    private fun saveFavorites(key: String, values: Set<Int>) {
        favoritesPrefs?.edit()?.putStringSet(key, values.map { it.toString() }.toSet())?.apply()
    }
    val availableReciters: List<QuranReciter> = QuranReciter.ALL_RECITERS

    val allBookmarks: StateFlow<List<BookmarkEntity>> = quranRepository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastRead: StateFlow<LastReadEntity?> = quranRepository.lastRead
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** The single "Last Seen" ayah (newest saved marker). Replaces the old multi-bookmark list. */
    val lastSeen: StateFlow<BookmarkEntity?> = quranRepository.allBookmarks
        .map { it.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Ayah to highlight in the reader after jumping to it (Continue Reading / Last Seen). */
    private val _highlightedAyah = MutableStateFlow<Pair<Int, Int>?>(null)
    val highlightedAyah: StateFlow<Pair<Int, Int>?> = _highlightedAyah.asStateFlow()

    val readingHistory: StateFlow<List<ReadingHistoryEntity>> = quranRepository.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active reading state
    private val _currentTarget = MutableStateFlow<QuranReaderTarget?>(null)
    val currentTarget: StateFlow<QuranReaderTarget?> = _currentTarget.asStateFlow()

    private val _currentAyahs = MutableStateFlow<List<Ayah>>(emptyList())
    val currentAyahs: StateFlow<List<Ayah>> = _currentAyahs.asStateFlow()

    private val _isLoadingAyahs = MutableStateFlow(false)
    val isLoadingAyahs: StateFlow<Boolean> = _isLoadingAyahs.asStateFlow()

    // Reciter Selection
    private val _selectedReciter = MutableStateFlow(QuranReciter.DEFAULT)
    val selectedReciter: StateFlow<QuranReciter> = _selectedReciter.asStateFlow()

    // Settings
    private val _showTranslation = MutableStateFlow(true)
    val showTranslation: StateFlow<Boolean> = _showTranslation.asStateFlow()

    // Open the Quran without translation by default; the book icon toggles meanings on/off
    private val _readingMode = MutableStateFlow(QuranReadingMode.MUSHAF_PAGE)
    val readingMode: StateFlow<QuranReadingMode> = _readingMode.asStateFlow()

    private val _selectedArabicFont = MutableStateFlow(com.hamidiqbal.quransalah.data.model.QuranArabicFont.INDO_PAK)
    val selectedArabicFont: StateFlow<com.hamidiqbal.quransalah.data.model.QuranArabicFont> = _selectedArabicFont.asStateFlow()

    private val _arabicFontSize = MutableStateFlow(28f)
    val arabicFontSize: StateFlow<Float> = _arabicFontSize.asStateFlow()

    private val _translationFontSize = MutableStateFlow(16f)
    val translationFontSize: StateFlow<Float> = _translationFontSize.asStateFlow()

    private val _showTransliteration = MutableStateFlow(false)
    val showTransliteration: StateFlow<Boolean> = _showTransliteration.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(TranslationLanguage.ENGLISH)
    val selectedLanguage: StateFlow<TranslationLanguage> = _selectedLanguage.asStateFlow()

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Ayah>>(emptyList())
    val searchResults: StateFlow<List<Ayah>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Audio Playback state
    val playbackState: StateFlow<AudioPlaybackState> = audioPlayer.playbackState

    // Active logged-in user id for Firestore sync
    private val _currentUserId = MutableStateFlow<String?>(null)

    fun setCurrentUserId(uid: String?) {
        _currentUserId.value = uid
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                quranRepository.syncFromCloud(uid)
            }
        }
    }

    fun openSurah(surahNumber: Int, initialAyahNumber: Int = 1) {
        val surah = surahs.find { it.number == surahNumber } ?: return
        _currentTarget.value = QuranReaderTarget.SurahTarget(surah)
        _pendingScrollTarget.value = if (initialAyahNumber > 1) surahNumber to initialAyahNumber else null
        _highlightedAyah.value = if (initialAyahNumber > 1) surahNumber to initialAyahNumber else null
        loadAyahsForSurah(surahNumber)
    }

    fun openJuz(juzNumber: Int) {
        val juz = juzList.find { it.juzNumber == juzNumber } ?: return
        _currentTarget.value = QuranReaderTarget.JuzTarget(juz)
        _pendingScrollTarget.value = null
        _highlightedAyah.value = null
        loadAyahsForJuz(juzNumber)
    }

    fun closeReader() {
        _highlightedAyah.value = null
        _currentTarget.value = null
        _currentAyahs.value = emptyList()
        audioPlayer.stop()
    }

    private fun loadAyahsForSurah(surahNumber: Int) {
        viewModelScope.launch {
            _isLoadingAyahs.value = true
            val ayahs = quranRepository.getAyahsForSurah(surahNumber)
            _currentAyahs.value = ayahs
            _isLoadingAyahs.value = false
        }
    }

    private fun loadAyahsForJuz(juzNumber: Int) {
        viewModelScope.launch {
            _isLoadingAyahs.value = true
            val ayahs = quranRepository.getAyahsForJuz(juzNumber)
            _currentAyahs.value = ayahs
            _isLoadingAyahs.value = false
        }
    }

    fun setReciter(reciter: QuranReciter) {
        _selectedReciter.value = reciter
        val currentPlay = playbackState.value
        if (currentPlay is AudioPlaybackState.Playing) {
            val playingAyah = _currentAyahs.value.find {
                it.surahNumber == currentPlay.surahNumber && it.numberInSurah == currentPlay.ayahNumber
            }
            if (playingAyah != null) {
                playAyahAudio(playingAyah)
            }
        }
    }

    fun playAyahAudio(ayah: Ayah) {
        val reciter = _selectedReciter.value
        val url = reciter.getAudioUrl(ayah.globalNumber)
        audioPlayer.playAyah(
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah,
            audioUrl = url
        ) {
            // Callback when next ayah requested
            val nextAyah = _currentAyahs.value.find {
                it.surahNumber == ayah.surahNumber && it.numberInSurah == ayah.numberInSurah + 1
            }
            if (nextAyah != null) {
                playAyahAudio(nextAyah)
            }
        }
    }

    /**
     * Marks this ayah as the single "Last Seen" position. Any previous marker is replaced;
     * tapping the current Last Seen ayah again keeps it.
     */
    fun toggleBookmark(ayah: Ayah, surahName: String) {
        viewModelScope.launch {
            val existing = quranRepository.allBookmarks.first()
            val alreadyLastSeen = existing.firstOrNull()?.let {
                it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
            } ?: false
            if (alreadyLastSeen && existing.size == 1) return@launch

            existing.forEach { quranRepository.removeBookmark(it, currentUserId = _currentUserId.value) }
            quranRepository.toggleBookmark(
                ayah,
                surahDisplayName(ayah.surahNumber, surahName),
                currentUserId = _currentUserId.value
            )
            _highlightedAyah.value = ayah.surahNumber to ayah.numberInSurah
        }
    }

    fun removeBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            quranRepository.removeBookmark(bookmark, currentUserId = _currentUserId.value)
        }
    }

    fun isAyahBookmarked(surahNumber: Int, ayahNumber: Int): Boolean {
        return allBookmarks.value.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
    }

    fun updateReadingPosition(ayah: Ayah, surahName: String, surahArabicName: String) {
        viewModelScope.launch {
            quranRepository.saveLastRead(
                surahNumber = ayah.surahNumber,
                surahName = surahName,
                surahArabicName = surahArabicName,
                ayahNumber = ayah.numberInSurah,
                juzNumber = ayah.juzNumber,
                previewText = ayah.arabicText,
                currentUserId = _currentUserId.value
            )
        }
    }

    fun setLanguage(language: TranslationLanguage) {
        _selectedLanguage.value = language
    }

    fun setShowTranslation(show: Boolean) {
        _showTranslation.value = show
    }

    fun toggleTranslation() {
        _showTranslation.value = !_showTranslation.value
    }

    fun setReadingMode(mode: QuranReadingMode) {
        _readingMode.value = mode
    }

    fun toggleReadingMode() {
        _readingMode.value = if (_readingMode.value == QuranReadingMode.VERSE_BY_VERSE) {
            QuranReadingMode.MUSHAF_PAGE
        } else {
            QuranReadingMode.VERSE_BY_VERSE
        }
    }

    fun setArabicFont(font: com.hamidiqbal.quransalah.data.model.QuranArabicFont) {
        _selectedArabicFont.value = font
    }

    fun setArabicFontSize(size: Float) {
        _arabicFontSize.value = size.coerceIn(20f, 44f)
    }

    fun setTranslationFontSize(size: Float) {
        _translationFontSize.value = size.coerceIn(12f, 26f)
    }

    fun toggleTransliteration() {
        _showTransliteration.value = !_showTransliteration.value
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.trim().length >= 2) {
            viewModelScope.launch {
                _isSearching.value = true
                val res = quranRepository.searchQuran(query)
                _searchResults.value = res
                _isSearching.value = false
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }

    private companion object {
        const val KEY_FAV_SURAHS = "favorite_surahs"
        const val KEY_FAV_JUZ = "favorite_juz"
    }
}
