package com.bharat.browser.feature.history

import com.bharat.browser.core.database.dao.HistoryDao
import com.bharat.browser.core.database.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository managing browsing history persistence via [HistoryDao].
 */
@Singleton
class HistoryRepository @Inject constructor(
    private val historyDao: HistoryDao
) {

    fun getAll(): Flow<List<HistoryEntity>> = historyDao.getAll()

    fun getByDate(startTime: Long, endTime: Long): Flow<List<HistoryEntity>> =
        historyDao.getByDate(startTime, endTime)

    fun search(query: String): Flow<List<HistoryEntity>> = historyDao.search(query)

    fun getRecent(limit: Int): Flow<List<HistoryEntity>> = historyDao.getRecent(limit)

    suspend fun insert(history: HistoryEntity): Long = historyDao.insert(history)

    suspend fun add(title: String, url: String, favicon: String? = null): Long {
        val entity = HistoryEntity(
            title = title.trim().ifBlank { url.trim() },
            url = url.trim(),
            favicon = favicon?.takeIf { it.isNotBlank() }
        )
        return historyDao.insert(entity)
    }

    suspend fun delete(history: HistoryEntity) {
        historyDao.delete(history)
    }

    suspend fun delete(id: Long) {
        historyDao.delete(
            HistoryEntity(
                id = id,
                title = "",
                url = ""
            )
        )
    }

    suspend fun clearAll() {
        historyDao.deleteAll()
    }
}
