package com.bharat.browser.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ad_block_exceptions")
data class AdBlockExceptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val domain: String,
    val isAllowed: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)
