package com.bharat.browser.feature.government

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.data.local.GovLink
import com.bharat.browser.data.local.GovernmentLinksData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel for the Government Hub screen, managing category filtering and search over official portals.
 */
@HiltViewModel
class GovernmentViewModel @Inject constructor() : ViewModel() {

    private val _selectedCategory = MutableStateFlow(CATEGORY_ALL)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredLinks: StateFlow<List<GovLink>> = combine(
        _selectedCategory,
        _searchQuery,
    ) { category, query ->
        val normalizedQuery = query.trim().lowercase()
        GovernmentLinksData.links.filter { link ->
            val matchesCategory = category == CATEGORY_ALL ||
                link.category.equals(category, ignoreCase = true)
            val matchesQuery = normalizedQuery.isEmpty() ||
                link.name.lowercase().contains(normalizedQuery) ||
                link.nameHindi.lowercase().contains(normalizedQuery) ||
                link.description.lowercase().contains(normalizedQuery) ||
                link.category.lowercase().contains(normalizedQuery) ||
                link.url.lowercase().contains(normalizedQuery)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GovernmentLinksData.links,
    )

    fun filterByCategory(cat: String) {
        _selectedCategory.value = if (cat.isBlank()) CATEGORY_ALL else cat
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun getAllCategories(): List<String> {
        return listOf(CATEGORY_ALL) + GovernmentLinksData.categories
    }

    companion object {
        const val CATEGORY_ALL = "All"
    }
}
