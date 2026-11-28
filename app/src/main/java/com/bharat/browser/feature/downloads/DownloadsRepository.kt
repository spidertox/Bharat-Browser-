package com.bharat.browser.feature.downloads

import com.bharat.browser.core.database.dao.DownloadDao
import com.bharat.browser.core.database.entity.DownloadEntity
import com.bharat.browser.core.database.entity.DownloadStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository managing download records via [DownloadDao].
 */
@Singleton
class DownloadsRepository @Inject constructor(
    private val downloadDao: DownloadDao
) {

    fun getAll(): Flow<List<DownloadEntity>> = downloadDao.getAll()

    fun getByStatus(status: DownloadStatus): Flow<List<DownloadEntity>> =
        downloadDao.getByStatus(status)

    suspend fun getById(id: Long): DownloadEntity? = downloadDao.getById(id)

    suspend fun insert(download: DownloadEntity): Long = downloadDao.insert(download)

    suspend fun update(download: DownloadEntity) {
        downloadDao.update(download)
    }

    suspend fun delete(download: DownloadEntity) {
        downloadDao.delete(download)
    }
}
