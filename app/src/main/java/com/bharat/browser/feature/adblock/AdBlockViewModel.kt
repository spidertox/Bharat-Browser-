package com.bharat.browser.feature.adblock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.database.dao.AdBlockExceptionDao
import com.bharat.browser.core.database.entity.AdBlockExceptionEntity
import com.bharat.browser.core.datastore.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel managing ad blocker state, blocked request stats, and domain exceptions.
 */
@HiltViewModel
class AdBlockViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val adBlockExceptionDao: AdBlockExceptionDao,
    private val adBlockEngine: AdBlockEngine
) : ViewModel() {

    val isEnabled: StateFlow<Boolean> = preferencesManager.isAdBlockEnabled
        .onEach { enabled -> adBlockEngine.isEnabled = enabled }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = true
        )

    val blockedCount: StateFlow<Int> = adBlockEngine.blockedCountFlow

    val exceptions: StateFlow<List<String>> = adBlockExceptionDao.getAll()
        .map { list -> list.filter { it.isAllowed }.map { it.domain } }
        .onEach { domains -> adBlockEngine.updateExceptions(domains) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun refreshBlockedCount() {
        // StateFlow stays synchronized automatically; kept for UI lifecycle compatibility
    }

    fun resetBlockedCount() {
        adBlockEngine.resetBlockedCount()
    }

    fun toggleAdBlock() {
        toggleAdBlock(!isEnabled.value)
    }

    fun toggleAdBlock(enabled: Boolean) {
        viewModelScope.launch {
            adBlockEngine.isEnabled = enabled
            preferencesManager.setAdBlockEnabled(enabled)
        }
    }

    fun addException(domain: String) {
        val normalized = normalizeDomain(domain)
        if (normalized.isEmpty() || !normalized.contains('.')) return

        viewModelScope.launch {
            val existing = adBlockExceptionDao.getByDomain(normalized)
            if (existing == null) {
                adBlockExceptionDao.insert(AdBlockExceptionEntity(domain = normalized, isAllowed = true))
            } else if (!existing.isAllowed) {
                adBlockExceptionDao.insert(existing.copy(isAllowed = true))
            }
        }
    }

    fun removeException(domain: String) {
        val normalized = normalizeDomain(domain)
        if (normalized.isEmpty()) return

        viewModelScope.launch {
            adBlockExceptionDao.getByDomain(normalized)?.let { entity ->
                adBlockExceptionDao.delete(entity)
            }
        }
    }

    private fun normalizeDomain(raw: String): String {
        return raw.trim()
            .lowercase()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .removePrefix("www.")
            .trimEnd('.')
    }
}
