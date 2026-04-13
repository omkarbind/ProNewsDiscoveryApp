package com.pronews.app.domain.model

/**
 * Generic result wrapper used throughout the domain and UI layers.
 *
 * [Loading] – async operation in progress (may carry stale [data])
 * [Success] – operation completed successfully
 * [Error]   – operation failed (may carry stale [data] for offline display)
 */
sealed class Resource<out T> {
    data class Loading<T>(val data: T? = null) : Resource<T>()
    data class Success<T>(val data: T)        : Resource<T>()
    data class Error<T>(
        val message: String,
        val data: T? = null
    ) : Resource<T>()
}
