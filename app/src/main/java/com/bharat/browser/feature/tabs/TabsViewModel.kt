package com.bharat.browser.feature.tabs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.database.dao.TabDao
import com.bharat.browser.core.database.entity.TabEntity
import com.bharat.browser.core.security.UrlValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TabsViewModel @Inject constructor(
    private val tabDao: TabDao
) : ViewModel() {

    val tabs: StateFlow<List<TabEntity>> = tabDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    init {
        viewModelScope.launch {
            tabs.collect { currentTabs ->
                val currentActive = _activeTabId.value
                if (currentTabs.isEmpty()) {
                    _activeTabId.value = null
                } else if (currentActive == null || currentTabs.none { it.id == currentActive }) {
                    _activeTabId.value = currentTabs.maxByOrNull { it.lastAccessed }?.id
                }
            }
        }
    }

    fun createTab(
        url: String = Constants.HOMEPAGE_URL,
        isIncognito: Boolean = false
    ) {
        val safeUrl = when {
            url.isBlank() -> Constants.HOMEPAGE_URL
            UrlValidator.isSafeUrl(url) -> UrlValidator.sanitizeUrl(url)
            else -> Constants.HOMEPAGE_URL
        }
        val title = when {
            isIncognito -> "Incognito Tab"
            safeUrl == Constants.HOMEPAGE_URL -> "New Tab"
            else -> UrlValidator.extractDomain(safeUrl) ?: "New Tab"
        }

        val newTab = TabEntity(
            id = UUID.randomUUID().toString(),
            title = title,
            url = safeUrl,
            position = tabs.value.size,
            isIncognito = isIncognito,
            lastAccessed = System.currentTimeMillis()
        )

        _activeTabId.value = newTab.id
        viewModelScope.launch {
            tabDao.insert(newTab)
        }
    }

    fun closeTab(id: String) {
        viewModelScope.launch {
            val currentTabs = tabs.value
            val index = currentTabs.indexOfFirst { it.id == id }
            val target = if (index != -1) currentTabs[index] else tabDao.getById(id)
            if (target != null) {
                tabDao.delete(target)
            }

            if (_activeTabId.value == id) {
                val remaining = currentTabs.filterNot { it.id == id }
                _activeTabId.value = when {
                    remaining.isEmpty() -> null
                    index in remaining.indices -> remaining[index].id
                    else -> remaining.last().id
                }
            }
        }
    }

    fun switchTab(id: String) {
        _activeTabId.value = id
        viewModelScope.launch {
            val tab = tabs.value.firstOrNull { it.id == id } ?: tabDao.getById(id)
            if (tab != null) {
                tabDao.update(tab.copy(lastAccessed = System.currentTimeMillis()))
            }
        }
    }

    fun closeAll() {
        _activeTabId.value = null
        viewModelScope.launch {
            tabDao.deleteAll()
        }
    }

    fun closeIncognito() {
        viewModelScope.launch {
            val currentTabs = tabs.value
            val activeWasIncognito = currentTabs.firstOrNull { it.id == _activeTabId.value }?.isIncognito == true
            tabDao.deleteIncognito()
            if (activeWasIncognito) {
                _activeTabId.value = currentTabs.firstOrNull { !it.isIncognito }?.id
            }
        }
    }
}
