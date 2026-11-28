package com.bharat.browser.domain.model

data class Tab(
    val id: String,
    val title: String,
    val url: String,
    val favicon: String? = null,
    val isIncognito: Boolean = false,
    val isActive: Boolean = false
)
