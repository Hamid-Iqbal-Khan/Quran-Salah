package com.hamidiqbal.quransalah.ui.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hamidiqbal.quransalah.data.hadith.HadithCollection
import com.hamidiqbal.quransalah.data.hadith.HadithEntry
import com.hamidiqbal.quransalah.data.hadith.HadithLibrary
import com.hamidiqbal.quransalah.data.hadith.HadithSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class BookDownloadState {
    object NotDownloaded : BookDownloadState()
    data class Downloading(val progress: Float) : BookDownloadState()
    data class Ready(val sizeMb: Int) : BookDownloadState()
    data class Failed(val message: String) : BookDownloadState()
}

/** Which page of the Hadith library is open. */
sealed class HadithLibraryPage {
    object Home : HadithLibraryPage()
    object Selected : HadithLibraryPage()
    data class Book(val collection: HadithCollection) : HadithLibraryPage()
    data class Chapter(val collection: HadithCollection, val section: HadithSection) : HadithLibraryPage()
    object Search : HadithLibraryPage()
}

/** Where the reader stopped in the Hadith books (saved on the phone, backed up to the user's Google Drive). */
data class HadithContinue(val collection: HadithCollection, val section: HadithSection)

class HadithLibraryViewModel(
    private val library: HadithLibrary,
    private val prefs: SharedPreferences? = null
) : ViewModel() {

    private val _downloadStates = MutableStateFlow(
        HadithCollection.values().associateWith { stateFromDisk(it) }
    )
    val downloadStates: StateFlow<Map<HadithCollection, BookDownloadState>> = _downloadStates.asStateFlow()

    private val _page = MutableStateFlow<HadithLibraryPage>(HadithLibraryPage.Home)
    val page: StateFlow<HadithLibraryPage> = _page.asStateFlow()

    private val _sections = MutableStateFlow<List<HadithSection>>(emptyList())
    val sections: StateFlow<List<HadithSection>> = _sections.asStateFlow()

    private val _chapterHadiths = MutableStateFlow<List<HadithEntry>>(emptyList())
    val chapterHadiths: StateFlow<List<HadithEntry>> = _chapterHadiths.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<HadithEntry>>(emptyList())
    val searchResults: StateFlow<List<HadithEntry>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Translation visibility (Arabic always shown)
    private val _showEnglish = MutableStateFlow(prefs?.getBoolean(KEY_SHOW_EN, true) ?: true)
    val showEnglish: StateFlow<Boolean> = _showEnglish.asStateFlow()

    private val _showUrdu = MutableStateFlow(prefs?.getBoolean(KEY_SHOW_UR, true) ?: true)
    val showUrdu: StateFlow<Boolean> = _showUrdu.asStateFlow()

    private var searchJob: Job? = null

    private fun stateFromDisk(c: HadithCollection): BookDownloadState =
        if (library.isDownloaded(c)) BookDownloadState.Ready(library.downloadedSizeMb(c))
        else BookDownloadState.NotDownloaded

    private fun setState(c: HadithCollection, s: BookDownloadState) {
        _downloadStates.update { it.toMutableMap().apply { put(c, s) } }
    }

    /** Tapping a book: open it if downloaded, otherwise start the download. */
    fun onBookClick(c: HadithCollection) {
        when (_downloadStates.value[c]) {
            is BookDownloadState.Ready -> openBook(c)
            is BookDownloadState.Downloading -> Unit
            else -> download(c)
        }
    }

    fun download(c: HadithCollection) {
        if (_downloadStates.value[c] is BookDownloadState.Downloading) return
        setState(c, BookDownloadState.Downloading(0f))
        viewModelScope.launch {
            try {
                library.download(c) { p -> setState(c, BookDownloadState.Downloading(p)) }
                setState(c, BookDownloadState.Ready(library.downloadedSizeMb(c)))
            } catch (e: Exception) {
                library.remove(c)
                setState(c, BookDownloadState.Failed("Download failed. Check your internet connection and try again."))
            }
        }
    }

    fun removeBook(c: HadithCollection) {
        library.remove(c)
        setState(c, BookDownloadState.NotDownloaded)
    }

    fun openBook(c: HadithCollection) {
        _page.value = HadithLibraryPage.Book(c)
        _sections.value = emptyList()
        viewModelScope.launch {
            _isLoading.value = true
            _sections.value = library.loadSections(c)
            _isLoading.value = false
        }
    }

    private val _continueReading = MutableStateFlow(loadContinue())
    val continueReading: StateFlow<HadithContinue?> = _continueReading.asStateFlow()

    private fun loadContinue(): HadithContinue? {
        val p = prefs ?: return null
        val c = HadithCollection.values().firstOrNull { it.key == p.getString(KEY_LAST_BOOK, null) } ?: return null
        val n = p.getInt(KEY_LAST_SECTION, -1).takeIf { it >= 0 } ?: return null
        return HadithContinue(
            c,
            HadithSection(
                number = n,
                name = p.getString(KEY_LAST_SECTION_NAME, "").orEmpty(),
                firstHadith = p.getInt(KEY_LAST_FIRST, 0),
                lastHadith = p.getInt(KEY_LAST_LAST, 0),
                count = p.getInt(KEY_LAST_COUNT, 0)
            )
        )
    }

    /** Opens the chapter the reader was on; downloads the book first if it isn't on this phone (e.g. after reinstall). */
    fun resumeReading() {
        val last = _continueReading.value ?: return
        if (_downloadStates.value[last.collection] is BookDownloadState.Ready) openChapter(last.collection, last.section)
        else download(last.collection)
    }

    fun openChapter(c: HadithCollection, section: HadithSection) {
        prefs?.edit()
            ?.putString(KEY_LAST_BOOK, c.key)
            ?.putInt(KEY_LAST_SECTION, section.number)
            ?.putString(KEY_LAST_SECTION_NAME, section.name)
            ?.putInt(KEY_LAST_FIRST, section.firstHadith)
            ?.putInt(KEY_LAST_LAST, section.lastHadith)
            ?.putInt(KEY_LAST_COUNT, section.count)
            ?.apply()
        _continueReading.value = HadithContinue(c, section)
        _page.value = HadithLibraryPage.Chapter(c, section)
        _chapterHadiths.value = emptyList()
        viewModelScope.launch {
            _isLoading.value = true
            _chapterHadiths.value = library.loadSection(c, section.number)
            _isLoading.value = false
        }
    }

    fun openSelectedHadiths() {
        _page.value = HadithLibraryPage.Selected
    }

    fun openSearch() {
        _page.value = HadithLibraryPage.Search
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(400) // wait for typing to pause
            _isSearching.value = true
            _searchResults.value = library.search(query)
            _isSearching.value = false
        }
    }

    /** In-screen back navigation. Returns false when already on the library home. */
    fun navigateBack(): Boolean {
        when (val p = _page.value) {
            is HadithLibraryPage.Chapter -> openBook(p.collection)
            is HadithLibraryPage.Book, HadithLibraryPage.Selected, HadithLibraryPage.Search ->
                _page.value = HadithLibraryPage.Home
            HadithLibraryPage.Home -> return false
        }
        return true
    }

    fun setShowEnglish(show: Boolean) {
        _showEnglish.value = show
        prefs?.edit()?.putBoolean(KEY_SHOW_EN, show)?.apply()
    }

    fun setShowUrdu(show: Boolean) {
        _showUrdu.value = show
        prefs?.edit()?.putBoolean(KEY_SHOW_UR, show)?.apply()
    }

    private companion object {
        const val KEY_SHOW_EN = "hadith_show_english"
        const val KEY_SHOW_UR = "hadith_show_urdu"
        const val KEY_LAST_BOOK = "last_book"
        const val KEY_LAST_SECTION = "last_section"
        const val KEY_LAST_SECTION_NAME = "last_section_name"
        const val KEY_LAST_FIRST = "last_first"
        const val KEY_LAST_LAST = "last_last"
        const val KEY_LAST_COUNT = "last_count"
    }
}
