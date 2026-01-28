package com.example.fitnesstracker.feature.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.analytics.FirebaseAnalyticsHelper
import com.example.fitnesstracker.core.session.SessionManager
import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.repository.ActivityRepository
import com.example.fitnesstracker.data.repository.GoalRepository
import com.example.fitnesstracker.domain.model.Activity
import com.example.fitnesstracker.domain.model.FitnessGoal
import com.example.fitnesstracker.domain.model.GoalType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * UI State for goal list screen.
 */
data class GoalListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val goals: List<FitnessGoal> = emptyList()
)

/**
 * UI State for add goal screen.
 */
data class AddGoalUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val activities: List<Activity> = emptyList(),
    val selectedGoalType: GoalType? = null,
    val selectedActivity: Activity? = null,
    val targetValue: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now().plusDays(7)
)

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
    private val activityRepository: ActivityRepository,
    private val sessionManager: SessionManager,
    private val analyticsHelper: FirebaseAnalyticsHelper
) : ViewModel() {

    private val _listState = MutableStateFlow(GoalListUiState())
    val listState: StateFlow<GoalListUiState> = _listState.asStateFlow()

    private val _addState = MutableStateFlow(AddGoalUiState())
    val addState: StateFlow<AddGoalUiState> = _addState.asStateFlow()

    init {
        loadActivities()
    }

    fun loadGoals() {
        val userId = sessionManager.userId ?: return

        viewModelScope.launch {
            goalRepository.getGoals(userId).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _listState.update { it.copy(isLoading = true) }
                    }
                    is Result.Success -> {
                        _listState.update { it.copy(isLoading = false, goals = result.data) }
                    }
                    is Result.Error -> {
                        _listState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
            }
        }
    }

    private fun loadActivities() {
        viewModelScope.launch {
            activityRepository.getActivities().collect { result ->
                when (result) {
                    is Result.Loading -> { /* Handled by isLoading */ }
                    is Result.Success -> {
                        _addState.update { it.copy(activities = result.data) }
                    }
                    is Result.Error -> {
                        _addState.update { it.copy(errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun selectGoalType(goalType: GoalType) {
        _addState.update { it.copy(selectedGoalType = goalType, errorMessage = null) }
    }

    fun selectActivity(activity: Activity?) {
        _addState.update { it.copy(selectedActivity = activity, errorMessage = null) }
    }

    fun updateTargetValue(value: String) {
        _addState.update { it.copy(targetValue = value, errorMessage = null) }
    }

    fun updateStartDate(date: LocalDate) {
        _addState.update { it.copy(startDate = date, errorMessage = null) }
    }

    fun updateEndDate(date: LocalDate) {
        _addState.update { it.copy(endDate = date, errorMessage = null) }
    }

    fun addGoal() {
        val userId = sessionManager.userId ?: return
        val state = _addState.value

        if (state.selectedGoalType == null) {
            _addState.update { it.copy(errorMessage = "Please select a goal type") }
            return
        }

        val target = state.targetValue.toDoubleOrNull()
        if (target == null || target <= 0) {
            _addState.update { it.copy(errorMessage = "Please enter a valid target value") }
            return
        }

        if (state.endDate.isBefore(state.startDate)) {
            _addState.update { it.copy(errorMessage = "End date must be after start date") }
            return
        }

        viewModelScope.launch {
            goalRepository.addGoal(
                userId = userId,
                goalType = state.selectedGoalType,
                activityId = state.selectedActivity?.id,
                targetValue = target,
                startDate = state.startDate,
                endDate = state.endDate
            ).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _addState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Result.Success -> {
                        // Log goal creation to analytics
                        val goalTypeStr = when (state.selectedGoalType) {
                            GoalType.DAILY_STEPS -> "daily_steps"
                            GoalType.WEEKLY_WORKOUTS -> "weekly_workouts"
                            GoalType.MONTHLY_DISTANCE -> "monthly_distance"
                            GoalType.WEIGHT_LOSS -> "weight_loss"
                            else -> "unknown"
                        }
                        analyticsHelper.logGoalCreated(goalTypeStr, target)
                        
                        // Now returns goal ID instead of Goal object
                        _addState.update { it.copy(isLoading = false, isSuccess = true) }
                        // Refresh the goal list
                        loadGoals()
                    }
                    is Result.Error -> {
                        _addState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun resetAddState() {
        _addState.value = AddGoalUiState(activities = _addState.value.activities)
    }
}
