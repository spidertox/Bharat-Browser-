package com.bharat.browser.core.common

/**
 * Represents the result state of an asynchronous or data-layer operation.
 */
sealed class BharatResult<out T> {
    data class Success<out T>(val data: T) : BharatResult<T>()

    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : BharatResult<Nothing>()

    object Loading : BharatResult<Nothing>()

    val isSuccess: Boolean
        get() = this is Success

    val isError: Boolean
        get() = this is Error

    val isLoading: Boolean
        get() = this is Loading

    fun getOrNull(): T? = (this as? Success)?.data

    inline fun <R> map(transform: (T) -> R): BharatResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is Loading -> Loading
    }
}
