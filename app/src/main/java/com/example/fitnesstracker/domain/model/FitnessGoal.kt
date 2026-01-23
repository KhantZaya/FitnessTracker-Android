package com.example.fitnesstracker.domain.model

import java.time.LocalDate

/**
 * Represents a fitness goal set by the user.
 * Progress is calculated on the backend.
 */
data class FitnessGoal(
    val id: Int,
    val userId: Int,
    val goalType: GoalType,
    val activity: Activity?,
    val targetValue: Double,
    val currentValue: Double,
    val progressPercent: Double,
    val status: GoalStatus,
    val startDate: LocalDate,
    val endDate: LocalDate
)

enum class GoalType {
    DISTANCE,
    DURATION,
    WORKOUT_COUNT
}

enum class GoalStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    EXPIRED
}
