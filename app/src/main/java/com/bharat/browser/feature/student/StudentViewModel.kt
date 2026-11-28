package com.bharat.browser.feature.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.database.dao.NoteDao
import com.bharat.browser.core.database.entity.NoteEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Student Mode managing study notes, subjects, and saved study pages via [NoteDao].
 */
@HiltViewModel
class StudentViewModel @Inject constructor(
    private val noteDao: NoteDao,
) : ViewModel() {

    private val _subjects = MutableStateFlow(DEFAULT_SUBJECTS)
    val subjects: StateFlow<List<String>> = _subjects.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject.asStateFlow()

    private val allNotesFlow = noteDao.getAll()

    val notes: StateFlow<List<NoteEntity>> = combine(
        allNotesFlow,
        _searchQuery,
        _selectedSubject,
    ) { allNotes, query, subject ->
        val trimmedQuery = query.trim().lowercase()
        allNotes.filter { note ->
            val matchesSubject = subject == null ||
                note.subject.equals(subject, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                note.title.lowercase().contains(trimmedQuery) ||
                note.content.lowercase().contains(trimmedQuery) ||
                (note.subject?.lowercase()?.contains(trimmedQuery) == true)
            matchesSubject && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val savedPages: StateFlow<List<NoteEntity>> = allNotesFlow
        .map { list -> list.filter { !it.pageUrl.isNullOrBlank() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun createNote(
        title: String,
        content: String,
        subject: String? = null,
        pageUrl: String? = null,
    ) {
        val now = System.currentTimeMillis()
        val note = NoteEntity(
            title = title.trim(),
            content = content.trim(),
            subject = subject?.takeIf { it.isNotBlank() },
            pageUrl = pageUrl?.takeIf { it.isNotBlank() },
            createdAt = now,
            updatedAt = now,
        )
        viewModelScope.launch {
            noteDao.insert(note)
        }
    }

    fun updateNote(note: NoteEntity) {
        val updated = note.copy(
            title = note.title.trim(),
            content = note.content.trim(),
            subject = note.subject?.takeIf { it.isNotBlank() },
            updatedAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            noteDao.update(updated)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.delete(note)
        }
    }

    fun searchNotes(query: String) {
        _searchQuery.value = query
    }

    fun selectSubject(subject: String?) {
        _selectedSubject.value = if (_selectedSubject.value == subject) null else subject
    }

    companion object {
        val DEFAULT_SUBJECTS: List<String> = listOf(
            "Math",
            "Science",
            "English",
            "Hindi",
            "Social Studies",
            "Computer",
            "GK",
        )
    }
}
