package com.example.fitnesstracker.domain.model

import java.time.LocalDateTime

/**
 * Represents a single workout session performed by the user.
 * Calories are calculated by the backend based on activity MET value.
 */
data class Workout(
    val id: Int,
    val userId: Int,
    val activity: Activity,
    val durationMinutes: Int,
    val distanceKm: Double?,
    val caloriesBurned: Double,
    val gpsData: String?,
    val createdAt: LocalDateTime
)
