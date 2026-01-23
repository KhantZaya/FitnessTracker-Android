package com.example.fitnesstracker.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.session.SessionManager
import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.repository.GoalRepository
import com.example.fitnesstracker.data.repository.WorkoutRepository
import com.example.fitnesstracker.domain.model.FitnessGoal
import com.example.fitnesstracker.domain.model.Workout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject

/**
 * UI State for the dashboard screen.
 */
data class DashboardUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val workoutsThisWeek: Int = 0,
    val caloriesThisWeek: Double = 0.0,
    val distanceThisWeek: Double = 0.0,
    val activeGoals: List<FitnessGoal> = emptyList(),
    val userName: String = ""
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val goalRepository: GoalRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        val userId = sessionManager.userId ?: return
        val userName = sessionManager.currentUser.value?.name ?: ""
        
        _uiState.update { it.copy(isLoading = true, userName = userName) }

        viewModelScope.launch {
            // Load workouts
            workoutRepository.getWorkouts(userId).collect { result ->
                when (result) {
                    is Result.Loading -> { /* Already set loading */ }
                    is Result.Success -> {
                        val weekStats = calculateWeekStats(result.data)
                        _uiState.update { 
                            it.copy(
                                workoutsThisWeek = weekStats.first,
                                caloriesThisWeek = weekStats.second,
                                distanceThisWeek = weekStats.third
                            ) 
                        }
                    }
                    is Result.Error -> {
                        _uiState.update { it.copy(errorMessage = result.message) }
                    }
                }
            }
        }

        viewModelScope.launch {
            // Load goals
            goalRepository.getGoals(userId).collect { result ->
                when (result) {
                    is Result.Loading -> { /* Already set loading */ }
                    is Result.Success -> {
                        // Filter to show only active goals (IN_PROGRESS or NOT_STARTED)
                        val activeGoals = result.data.filter { goal ->
                            goal.status.name in listOf("IN_PROGRESS", "NOT_STARTED")
                        }.take(3) // Show top 3 active goals
                        _uiState.update { 
                            it.copy(isLoading = false, activeGoals = activeGoals) 
                        }
                    }
                    is Result.Error -> {
                        _uiState.update { 
                            it.copy(isLoading = false, errorMessage = result.message) 
                        }
                    }
                }
            }
        }
    }

    /**
     * Calculates workouts count and total calories for the current week.
     */
    private fun calculateWeekStats(workouts: List<Workout>): Triple<Int, Double, Double> {
        val now = LocalDateTime.now()
        val weekFields = WeekFields.of(Locale.getDefault())
        val currentWeek = now.get(weekFields.weekOfWeekBasedYear())
        val currentYear = now.year

        val thisWeekWorkouts = workouts.filter { workout ->
            val workoutWeek = workout.createdAt.get(weekFields.weekOfWeekBasedYear())
            val workoutYear = workout.createdAt.year
            workoutWeek == currentWeek && workoutYear == currentYear
        }

        val count = thisWeekWorkouts.size
        val calories = thisWeekWorkouts.sumOf { it.caloriesBurned }
        val distance = thisWeekWorkouts.sumOf { it.distanceKm ?: 0.0 }
        return Triple(count, calories, distance)
    }

    fun logout() {
        sessionManager.clearSession()
    }
}
