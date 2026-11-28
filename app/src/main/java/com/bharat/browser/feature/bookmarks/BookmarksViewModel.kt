package com.bharat.browser.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.database.entity.BookmarkEntity
import com.bharat.browser.core.security.UrlValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for managing bookmarks, search filtering, and add/edit dialog state.
 */
@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val repository: BookmarksRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _editingBookmark = MutableStateFlow<BookmarkEntity?>(null)
    val editingBookmark: StateFlow<BookmarkEntity?> = _editingBookmark.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val bookmarks: StateFlow<List<BookmarkEntity>> = _searchQuery
        .flatMapLatest { query ->
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                repository.getAll()
            } else {
                repository.search(trimmed)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun toggleAddDialog(show: Boolean = !_showAddDialog.value) {
        _showAddDialog.value = show
        if (!show) {
            _editingBookmark.value = null
        }
    }

    fun startEditing(bookmark: BookmarkEntity) {
        _editingBookmark.value = bookmark
        _showAddDialog.value = true
    }

    fun addBookmark(title: String, url: String, favicon: String? = null) {
        val sanitizedUrl = UrlValidator.sanitizeUrl(url)
        if (sanitizedUrl == "about:blank" && !url.trim().equals("about:blank", ignoreCase = true)) {
            return
        }
        val resolvedTitle = title.trim().ifBlank {
            UrlValidator.extractDomain(sanitizedUrl) ?: sanitizedUrl
        }
        viewModelScope.launch {
            repository.add(
                title = resolvedTitle,
                url = sanitizedUrl,
                favicon = favicon
            )
            _showAddDialog.value = false
            _editingBookmark.value = null
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun editBookmark(bookmark: BookmarkEntity) {
        val sanitizedUrl = UrlValidator.sanitizeUrl(bookmark.url)
        if (sanitizedUrl == "about:blank" && !bookmark.url.trim().equals("about:blank", ignoreCase = true)) {
            return
        }
        val resolvedTitle = bookmark.title.trim().ifBlank {
            UrlValidator.extractDomain(sanitizedUrl) ?: sanitizedUrl
        }
        viewModelScope.launch {
            repository.update(
                bookmark.copy(
                    title = resolvedTitle,
                    url = sanitizedUrl
                )
            )
            _showAddDialog.value = false
            _editingBookmark.value = null
        }
    }
}
