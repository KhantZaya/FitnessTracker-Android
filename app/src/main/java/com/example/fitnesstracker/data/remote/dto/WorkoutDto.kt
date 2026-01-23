package com.example.fitnesstracker.data.remote.dto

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
    @SerializedName("activity") val activity: ActivityDto,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    @SerializedName("distance_km") val distanceKm: Double?,
    @SerializedName("calories_burned") val caloriesBurned: Double,
    @SerializedName("gps_data") val gpsData: String?,
    @SerializedName("created_at") val createdAt: String
) {
    fun toDomain(): Workout = Workout(
        id = id,
        userId = userId,
        activity = activity.toDomain(),
        durationMinutes = durationMinutes,
        distanceKm = distanceKm,
        caloriesBurned = caloriesBurned,
        gpsData = gpsData,
        createdAt = LocalDateTime.parse(createdAt, DateTimeFormatter.ISO_DATE_TIME)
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
    @SerializedName("gps_data") val gpsData: String?
)
