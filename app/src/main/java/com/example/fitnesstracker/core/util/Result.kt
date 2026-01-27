package com.example.fitnesstracker.core.util

/**
 * A sealed class to represent the result of an operation.
 * Used to propagate success/error states from data layer to presentation.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val exception: Throwable? = null) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}
