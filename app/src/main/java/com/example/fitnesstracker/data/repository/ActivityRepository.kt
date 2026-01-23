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
    // Note: The API doesn't have an activities endpoint in the documentation
    // This is a placeholder implementation
    fun getActivities(): Flow<Result<List<Activity>>> = flow {
        emit(Result.Loading)
        try {
            // Since there's no activities endpoint in the API doc, we'll return a hardcoded list
            // of common activities as a fallback
            val activities = listOf(
                Activity(1, "RUNNING", 9.8, true),
                Activity(2, "WALKING", 3.5, true),
                Activity(3, "CYCLING", 8.0, true),
                Activity(4, "SWIMMING", 7.0, true),
                Activity(5, "WEIGHT TRAINING", 5.0, false)
            )
            emit(Result.Success(activities))
        } catch (e: Exception) {
            android.util.Log.e("ActivityRepository", "Error with activities", e)
            emit(Result.Error(e.message ?: "Error loading activities", e))
        }
    }
}
