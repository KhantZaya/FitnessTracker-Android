package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.remote.api.FitnessApi
import com.example.fitnesstracker.data.remote.dto.AddWorkoutRequest
import com.example.fitnesstracker.domain.model.Workout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for workout operations.
 */
@Singleton
class WorkoutRepository @Inject constructor(
    private val api: FitnessApi
) {
    /**
     * Fetches all workouts for a user.
     */
    fun getWorkouts(userId: Int): Flow<Result<List<Workout>>> = flow {
        emit(Result.Loading)
        try {
            val response = api.getWorkouts(userId)
            if (response.success && response.data != null) {
                emit(Result.Success(response.data.map { it.toDomain() }))
            } else {
                emit(Result.Error(response.message ?: "Failed to fetch workouts"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }

    /**
     * Adds a new workout. Calories are calculated by the backend.
     */
    fun addWorkout(
        userId: Int,
        activityId: Int,
        durationMinutes: Int,
        distanceKm: Double?,
        gpsData: String?
    ): Flow<Result<Workout>> = flow {
        emit(Result.Loading)
        try {
            val request = AddWorkoutRequest(
                userId = userId,
                activityId = activityId,
                durationMinutes = durationMinutes,
                distanceKm = distanceKm,
                gpsData = gpsData
            )
            val response = api.addWorkout(request)
            if (response.success && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                emit(Result.Error(response.message ?: "Failed to add workout"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }
}
