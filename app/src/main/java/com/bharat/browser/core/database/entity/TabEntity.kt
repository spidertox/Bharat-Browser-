package com.bharat.browser.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey
    val id: String,
    val title: String = "",
    val url: String = "about:blank",
    val favicon: String? = null,
    val position: Int = 0,
    val isIncognito: Boolean = false,
    val lastAccessed: Long = System.currentTimeMillis(),
    val parentTabId: String? = null
)
