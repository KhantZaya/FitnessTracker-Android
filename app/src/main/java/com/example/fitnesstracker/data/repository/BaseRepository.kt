package com.example.fitnesstracker.data.repository

import android.util.Log
import com.example.fitnesstracker.core.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException

/**
 * Base repository class that provides common error handling logic.
 * All repositories inherit from this class to ensure consistent error handling.
 */
open class BaseRepository {
    
    /**
     * Wraps a suspending function with common error handling and Result emission.
     * Repositories inherit this method to avoid code duplication.
     */
    protected fun <T> handleApiCall(
        tag: String,
        apiCall: suspend () -> T
    ): Flow<Result<T>> = flow {
        emit(Result.Loading)
        try {
            val result = apiCall()
            emit(Result.Success(result))
        } catch (e: Exception) {
            Log.e(tag, "API call error", e)
            when (e) {
                is HttpException -> {
                    val code = e.code()
                    val errorBody = e.response()?.errorBody()?.string()
                    emit(Result.Error("HTTP Error $code: $errorBody"))
                }
                else -> {
                    emit(Result.Error(e.message ?: "Network error", e))
                }
            }
        }
    }
}
