package com.bharat.browser.domain.model

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    val isRtl: Boolean = false
)
