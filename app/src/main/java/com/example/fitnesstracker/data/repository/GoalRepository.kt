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
) {
    /**
     * Fetches all goals for a user.
     */
    fun getGoals(userId: Int): Flow<Result<List<FitnessGoal>>> = flow {
        emit(Result.Loading)
        try {
            val response = api.getGoals(userId)
            if (response.success && response.data != null) {
                emit(Result.Success(response.data.map { it.toDomain() }))
            } else {
                emit(Result.Error(response.message ?: "Failed to fetch goals"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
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
    ): Flow<Result<FitnessGoal>> = flow {
        emit(Result.Loading)
        try {
            val request = AddGoalRequest(
                userId = userId,
                goalType = goalType.name,
                activityId = activityId,
                targetValue = targetValue,
                startDate = startDate.format(DateTimeFormatter.ISO_DATE),
                endDate = endDate.format(DateTimeFormatter.ISO_DATE)
            )
            val response = api.addGoal(request)
            if (response.success && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                emit(Result.Error(response.message ?: "Failed to add goal"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }
}
