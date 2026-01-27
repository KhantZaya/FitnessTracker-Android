package com.example.fitnesstracker.data.remote.dto

import com.example.fitnesstracker.domain.model.FitnessGoal
import com.example.fitnesstracker.domain.model.GoalStatus
import com.example.fitnesstracker.domain.model.GoalType
import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Data Transfer Object for FitnessGoal from API.
 */
data class FitnessGoalDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("activity_id") val activityId: Int?,
    @SerializedName("goal_type") val goalType: String,
    @SerializedName("target_value") val targetValue: Double,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("current_value") val currentValue: Double,
    @SerializedName("progress_percent") val progressPercent: Double,
    @SerializedName("status") val status: String
) {
    fun toDomain(): FitnessGoal = FitnessGoal(
        id = id,
        userId = userId,
        goalType = GoalType.valueOf(goalType),
        activity = null, // We'll need to fetch activity details separately if needed
        targetValue = targetValue,
        currentValue = currentValue,
        progressPercent = progressPercent,
        status = GoalStatus.valueOf(status),
        startDate = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE),
        endDate = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE)
    )
}

/**
 * Request body for adding a new fitness goal.
 */
data class AddGoalRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("activity_id") val activityId: Int?,
    @SerializedName("goal_type") val goalType: String,
    @SerializedName("target_value") val targetValue: Double,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String
)

/**
 * Response from add goal endpoint
 */
data class GoalResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("goal_id") val goalId: Int?
)
