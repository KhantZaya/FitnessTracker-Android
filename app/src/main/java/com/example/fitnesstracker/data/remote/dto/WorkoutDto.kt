package com.example.fitnesstracker.data.remote.dto

import com.example.fitnesstracker.domain.model.Activity
import com.example.fitnesstracker.domain.model.Workout
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Data Transfer Object for Workout from API.
 */
data class WorkoutDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("activity_id") val activityId: Int,
    @SerializedName("activity_name") val activityName: String,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    @SerializedName("distance_km") val distanceKm: Double?,
    @SerializedName("calories_burned") val caloriesBurned: Double,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("workout_date") val workoutDate: String
) {
    fun toDomain(): Workout = Workout(
        id = id,
        userId = userId,
        activity = Activity(activityId, activityName, 0.0, distanceKm != null),
        durationMinutes = durationMinutes,
        distanceKm = distanceKm,
        caloriesBurned = caloriesBurned,
        gpsData = if (latitude != null && longitude != null) "$latitude,$longitude" else null,
        createdAt = LocalDateTime.parse(workoutDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    )
}

/**
 * Request body for adding a new workout.
 */
data class AddWorkoutRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("activity_id") val activityId: Int,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    @SerializedName("distance_km") val distanceKm: Double?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("workout_date") val workoutDate: String?
)

/**
 * Response from add workout endpoint
 */
data class WorkoutResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("workout_id") val workoutId: Int?
)
