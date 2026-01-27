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
            // API returns a direct list of workouts
            emit(Result.Success(response.map { it.toDomain() }))
        } catch (e: Exception) {
            android.util.Log.e("WorkoutRepository", "Error fetching workouts", e)
            if (e is retrofit2.HttpException) {
                val code = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                emit(Result.Error("HTTP Error $code: $errorBody"))
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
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
        latitude: Double?,
        longitude: Double?,
        workoutDate: String?
    ): Flow<Result<Int>> = flow {
        emit(Result.Loading)
        try {
            val request = AddWorkoutRequest(
                userId = userId,
                activityId = activityId,
                durationMinutes = durationMinutes,
                distanceKm = distanceKm,
                latitude = latitude,
                longitude = longitude,
                workoutDate = workoutDate
            )
            val response = api.addWorkout(request)
            if (response.success && response.workoutId != null) {
                emit(Result.Success(response.workoutId))
            } else {
                emit(Result.Error("Failed to add workout"))
            }
        } catch (e: Exception) {
            android.util.Log.e("WorkoutRepository", "Error adding workout", e)
            if (e is retrofit2.HttpException) {
                val code = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                emit(Result.Error("HTTP Error $code: $errorBody"))
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
        }
    }
}
