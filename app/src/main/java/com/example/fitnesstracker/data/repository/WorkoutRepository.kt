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
) : BaseRepository() {
    /**
     * Fetches all workouts for a user.
     */
    fun getWorkouts(userId: Int): Flow<Result<List<Workout>>> = 
        handleApiCall("WorkoutRepository") {
            api.getWorkouts(userId).map { it.toDomain() }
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
    ): Flow<Result<Int>> = handleApiCall("WorkoutRepository") {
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
            response.workoutId
        } else {
            throw Exception("Failed to add workout")
        }
    }
}
