package com.bharat.browser.feature.bookmarks

import com.bharat.browser.core.database.dao.BookmarkDao
import com.bharat.browser.core.database.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository managing bookmark persistence via [BookmarkDao].
 */
@Singleton
class BookmarksRepository @Inject constructor(
    private val bookmarkDao: BookmarkDao
) {

    fun getAll(): Flow<List<BookmarkEntity>> = bookmarkDao.getAll()

    fun getByFolder(folderId: Long?): Flow<List<BookmarkEntity>> = bookmarkDao.getByFolder(folderId)

    fun search(query: String): Flow<List<BookmarkEntity>> = bookmarkDao.search(query)

    fun count(): Flow<Int> = bookmarkDao.count()

    suspend fun add(title: String, url: String, favicon: String? = null): Long {
        val entity = BookmarkEntity(
            title = title.trim(),
            url = url.trim(),
            favicon = favicon?.takeIf { it.isNotBlank() }
        )
        return bookmarkDao.insert(entity)
    }

    suspend fun delete(id: Long) {
        bookmarkDao.delete(
            BookmarkEntity(
                id = id,
                title = "",
                url = ""
            )
        )
    }

    suspend fun delete(bookmark: BookmarkEntity) {
        bookmarkDao.delete(bookmark)
    }

    suspend fun update(bookmark: BookmarkEntity) {
        bookmarkDao.update(bookmark)
    }
}
