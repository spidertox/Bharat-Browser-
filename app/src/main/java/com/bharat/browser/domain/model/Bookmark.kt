package com.bharat.browser.domain.model

data class Bookmark(
    val id: Long = 0,
    val title: String,
    val url: String,
    val favicon: String? = null,
    val folder: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
