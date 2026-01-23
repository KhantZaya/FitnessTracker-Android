package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.remote.api.FitnessApi
import com.example.fitnesstracker.domain.model.Activity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for fetching activity types.
 */
@Singleton
class ActivityRepository @Inject constructor(
    private val api: FitnessApi
) {
    /**
     * Fetches all available activity types from the backend.
     */
    fun getActivities(): Flow<Result<List<Activity>>> = flow {
        emit(Result.Loading)
        try {
            val response = api.getActivities()
            if (response.success && response.data != null) {
                emit(Result.Success(response.data.map { it.toDomain() }))
            } else {
                emit(Result.Error(response.message ?: "Failed to fetch activities"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }
}
