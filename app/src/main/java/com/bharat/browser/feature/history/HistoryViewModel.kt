package com.bharat.browser.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.database.entity.HistoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel for browsing history with date-grouped sections and search filtering.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: HistoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val groupedHistory: StateFlow<Map<String, List<HistoryEntity>>> = _searchQuery
        .flatMapLatest { query ->
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                repository.getAll()
            } else {
                repository.search(trimmed)
            }
        }
        .map { items -> groupHistoryByDate(items) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyMap()
        )

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun deleteItem(item: HistoryEntity) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    private fun groupHistoryByDate(items: List<HistoryEntity>): Map<String, List<HistoryEntity>> {
        if (items.isEmpty()) return emptyMap()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStart = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_YEAR, -5)
        val thisWeekStart = calendar.timeInMillis

        val todayList = mutableListOf<HistoryEntity>()
        val yesterdayList = mutableListOf<HistoryEntity>()
        val thisWeekList = mutableListOf<HistoryEntity>()
        val olderList = mutableListOf<HistoryEntity>()

        for (item in items) {
            when {
                item.visitedAt >= todayStart -> todayList.add(item)
                item.visitedAt >= yesterdayStart -> yesterdayList.add(item)
                item.visitedAt >= thisWeekStart -> thisWeekList.add(item)
                else -> olderList.add(item)
            }
        }

        return linkedMapOf<String, List<HistoryEntity>>().apply {
            if (todayList.isNotEmpty()) put(GROUP_TODAY, todayList)
            if (yesterdayList.isNotEmpty()) put(GROUP_YESTERDAY, yesterdayList)
            if (thisWeekList.isNotEmpty()) put(GROUP_THIS_WEEK, thisWeekList)
            if (olderList.isNotEmpty()) put(GROUP_OLDER, olderList)
        }
    }

    companion object {
        const val GROUP_TODAY = "Today"
        const val GROUP_YESTERDAY = "Yesterday"
        const val GROUP_THIS_WEEK = "This Week"
        const val GROUP_OLDER = "Older"
    }
}
