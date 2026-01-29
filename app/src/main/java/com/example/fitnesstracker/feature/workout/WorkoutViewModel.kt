package com.example.fitnesstracker.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.analytics.FirebaseAnalyticsHelper
import com.example.fitnesstracker.core.analytics.WorkoutMode
import com.example.fitnesstracker.core.session.SessionManager
import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.repository.ActivityRepository
import com.example.fitnesstracker.data.repository.WorkoutRepository
import com.example.fitnesstracker.domain.model.Activity
import com.example.fitnesstracker.domain.model.Workout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for workout list screen.
 */
data class WorkoutListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val workouts: List<Workout> = emptyList()
)

/**
 * UI State for add workout screen.
 */
data class AddWorkoutUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val activities: List<Activity> = emptyList(),
    val selectedActivity: Activity? = null,
    val durationMinutes: String = "",
    val distanceKm: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val workoutDate: String? = null
)

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val activityRepository: ActivityRepository,
    private val sessionManager: SessionManager,
    private val analyticsHelper: FirebaseAnalyticsHelper
) : ViewModel() {

    private val _listState = MutableStateFlow(WorkoutListUiState())
    val listState: StateFlow<WorkoutListUiState> = _listState.asStateFlow()

    private val _addState = MutableStateFlow(AddWorkoutUiState())
    val addState: StateFlow<AddWorkoutUiState> = _addState.asStateFlow()

    init {
        loadActivities()
    }

    fun loadWorkouts() {
        val userId = sessionManager.userId ?: return

        viewModelScope.launch {
            workoutRepository.getWorkouts(userId).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _listState.update { it.copy(isLoading = true) }
                    }
                    is Result.Success -> {
                        // Sort by date descending (most recent first)
                        val sorted = result.data.sortedByDescending { it.createdAt }
                        _listState.update { it.copy(isLoading = false, workouts = sorted) }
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

    fun selectActivity(activity: Activity) {
        _addState.update { it.copy(selectedActivity = activity, errorMessage = null) }
        analyticsHelper.logActivitySelected(activity.name, activity.id)
    }

    fun updateDuration(duration: String) {
        _addState.update { it.copy(durationMinutes = duration, errorMessage = null) }
    }

    fun updateDistance(distance: String) {
        _addState.update { it.copy(distanceKm = distance, errorMessage = null) }
    }

    fun updateLocation(latitude: Double?, longitude: Double?) {
        _addState.update { it.copy(latitude = latitude, longitude = longitude) }
    }
    
    fun updateWorkoutDate(date: String?) {
        _addState.update { it.copy(workoutDate = date) }
    }

    fun addWorkout() {
        val userId = sessionManager.userId ?: return
        val state = _addState.value

        if (state.selectedActivity == null) {
            _addState.update { it.copy(errorMessage = "Please select an activity") }
            return
        }

        val duration = state.durationMinutes.toIntOrNull()
        if (duration == null || duration <= 0) {
            _addState.update { it.copy(errorMessage = "Please enter a valid duration") }
            return
        }

        val distance = if (state.selectedActivity.requiresDistance) {
            val dist = state.distanceKm.toDoubleOrNull()
            if (dist == null || dist <= 0) {
                _addState.update { it.copy(errorMessage = "Please enter a valid distance") }
                return
            }
            dist
        } else null
        
        // Use current date/time if not provided
        val workoutDate = state.workoutDate ?: java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        viewModelScope.launch {
            workoutRepository.addWorkout(
                userId = userId,
                activityId = state.selectedActivity.id,
                durationMinutes = duration,
                distanceKm = distance,
                latitude = state.latitude,
                longitude = state.longitude,
                workoutDate = workoutDate
            ).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _addState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Result.Success -> {
                        // Log workout completion to analytics
                        analyticsHelper.logWorkoutCompleted(
                            activityName = state.selectedActivity.name,
                            mode = WorkoutMode.MANUAL,
                            durationMinutes = duration,
                            distanceKm = distance,
                            caloriesBurned = 0.0 // Calculated by backend
                        )
                        analyticsHelper.logWorkoutSaved(
                            activityName = state.selectedActivity.name,
                            mode = WorkoutMode.MANUAL
                        )
                        // Now returns workout ID instead of Workout object
                        _addState.update { it.copy(isLoading = false, isSuccess = true) }
                        // Refresh the workout list
                        loadWorkouts()
                    }
                    is Result.Error -> {
                        _addState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun resetAddState() {
        _addState.value = AddWorkoutUiState(activities = _addState.value.activities)
    }
}
