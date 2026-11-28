package com.bharat.browser.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val url: String,
    val favicon: String? = null,
    val folderId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val position: Int = 0
)
