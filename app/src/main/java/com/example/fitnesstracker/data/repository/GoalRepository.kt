package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.remote.api.FitnessApi
import com.example.fitnesstracker.data.remote.dto.AddGoalRequest
import com.example.fitnesstracker.domain.model.FitnessGoal
import com.example.fitnesstracker.domain.model.GoalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for fitness goal operations.
 */
@Singleton
class GoalRepository @Inject constructor(
    private val api: FitnessApi
) : BaseRepository() {
    /**
     * Fetches all goals for a user.
     */
    fun getGoals(userId: Int): Flow<Result<List<FitnessGoal>>> = 
        handleApiCall("GoalRepository") {
            api.getGoals(userId).map { it.toDomain() }
        }

    /**
     * Adds a new fitness goal.
     */
    fun addGoal(
        userId: Int,
        goalType: GoalType,
        activityId: Int?,
        targetValue: Double,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Result<Int>> = handleApiCall("GoalRepository") {
        val request = AddGoalRequest(
            userId = userId,
            goalType = goalType.name,
            activityId = activityId,
            targetValue = targetValue,
            startDate = startDate.format(DateTimeFormatter.ISO_DATE),
            endDate = endDate.format(DateTimeFormatter.ISO_DATE)
        )
        val response = api.addGoal(request)
        if (response.success && response.goalId != null) {
            response.goalId
        } else {
            throw Exception("Failed to add goal")
        }
    }
}
