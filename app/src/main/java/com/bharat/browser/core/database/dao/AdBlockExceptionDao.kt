package com.bharat.browser.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bharat.browser.core.database.entity.AdBlockExceptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdBlockExceptionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exception: AdBlockExceptionEntity): Long

    @Delete
    suspend fun delete(exception: AdBlockExceptionEntity)

    @Query("SELECT * FROM ad_block_exceptions ORDER BY addedAt DESC")
    fun getAll(): Flow<List<AdBlockExceptionEntity>>

    @Query("SELECT * FROM ad_block_exceptions WHERE domain = :domain LIMIT 1")
    suspend fun getByDomain(domain: String): AdBlockExceptionEntity?

    @Query("SELECT isAllowed FROM ad_block_exceptions WHERE domain = :domain LIMIT 1")
    suspend fun isAllowed(domain: String): Boolean?
}
