package com.bharat.browser.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bharat.browser.core.database.entity.TabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TabDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tab: TabEntity)

    @Update
    suspend fun update(tab: TabEntity)

    @Delete
    suspend fun delete(tab: TabEntity)

    @Query("DELETE FROM tabs")
    suspend fun deleteAll()

    @Query("SELECT * FROM tabs ORDER BY position ASC, lastAccessed DESC")
    fun getAll(): Flow<List<TabEntity>>

    @Query("SELECT * FROM tabs WHERE id = :tabId LIMIT 1")
    suspend fun getById(tabId: String): TabEntity?

    @Query("SELECT * FROM tabs WHERE isIncognito = 0 ORDER BY position ASC, lastAccessed DESC")
    fun getNonIncognito(): Flow<List<TabEntity>>

    @Query("DELETE FROM tabs WHERE isIncognito = 1")
    suspend fun deleteIncognito()
}
