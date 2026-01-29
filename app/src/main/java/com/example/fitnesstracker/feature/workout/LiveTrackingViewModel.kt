package com.example.fitnesstracker.feature.workout

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.analytics.FirebaseAnalyticsHelper
import com.example.fitnesstracker.core.analytics.WorkoutMode
import com.example.fitnesstracker.core.session.SessionManager
import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.repository.WorkoutRepository
import com.example.fitnesstracker.domain.model.*
import com.google.android.gms.location.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject
import kotlin.math.*

@HiltViewModel
class LiveTrackingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val workoutRepository: WorkoutRepository,
    private val sessionManager: SessionManager,
    private val fusedLocationClient: FusedLocationProviderClient,
    private val analyticsHelper: FirebaseAnalyticsHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveTrackingUiState())
    val uiState: StateFlow<LiveTrackingUiState> = _uiState.asStateFlow()
    
    private val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        2000L // Update every 2 seconds
    ).apply {
        setMinUpdateIntervalMillis(1000L) // Fastest update every 1 second
        setWaitForAccurateLocation(false)
    }.build()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                processLocationUpdate(location)
            }
        }
    }

    private var lastLocation: Location? = null
    private var totalDistance = 0.0
    private val routePoints = mutableListOf<LocationPoint>()

    fun onPermissionGranted() {
        // Permission granted, get current location and center map
        _uiState.update { it.copy(
            gpsSignalQuality = GpsSignalQuality.FAIR
        ) }
        getCurrentLocation()
    }

    private fun getCurrentLocation() {
        if (!checkLocationPermission()) return

        try {
            // First try to get last known location
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val currentPoint = LocationPoint(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        altitude = it.altitude,
                        accuracy = it.accuracy,
                        speed = it.speed,
                        timestamp = LocalDateTime.now()
                    )
                    _uiState.update { state ->
                        state.copy(
                            currentLocation = currentPoint
                        )
                    }
                }
            }
            
            // Also request a fresh location update for better accuracy
            val freshLocationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                0L
            ).apply {
                setMaxUpdates(1)
            }.build()
            
            val freshLocationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val currentPoint = LocationPoint(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            altitude = location.altitude,
                            accuracy = location.accuracy,
                            speed = location.speed,
                            timestamp = LocalDateTime.now()
                        )
                        _uiState.update { state ->
                            state.copy(
                                currentLocation = currentPoint
                            )
                        }
                    }
                    fusedLocationClient.removeLocationUpdates(this)
                }
            }
            
            fusedLocationClient.requestLocationUpdates(
                freshLocationRequest,
                freshLocationCallback,
                mainLooper
            )
        } catch (e: SecurityException) {
            _uiState.update { it.copy(
                errorMessage = "Unable to get current location"
            ) }
        }
    }

    fun startTracking() {
        if (!checkLocationPermission()) {
            _uiState.update { it.copy(
                errorMessage = "Location permission required for tracking"
            ) }
            return
        }

        analyticsHelper.logLiveTrackingStarted()
        analyticsHelper.logWorkoutStarted("Running", WorkoutMode.LIVE_TRACKING)

        _uiState.update { it.copy(
            trackingState = TrackingState.TRACKING,
            sessionId = UUID.randomUUID().toString(),
            startTime = System.currentTimeMillis(),
            totalDistance = 0.0,
            caloriesBurned = 0.0,
            routePoints = emptyList()
        ) }

        routePoints.clear()
        lastLocation = null
        totalDistance = 0.0

        startLocationUpdates()
    }

    fun pauseTracking() {
        val state = _uiState.value
        val durationMinutes = ((System.currentTimeMillis() - state.startTime - state.totalPausedDuration) / 1000 / 60).toInt()
        
        analyticsHelper.logLiveTrackingPaused(durationMinutes, state.totalDistance)
        
        _uiState.update { it.copy(
            trackingState = TrackingState.PAUSED,
            pauseStartTime = System.currentTimeMillis()
        ) }
        stopLocationUpdates()
    }

    fun resumeTracking() {
        analyticsHelper.logLiveTrackingResumed()
        
        val pauseDuration = System.currentTimeMillis() - _uiState.value.pauseStartTime
        _uiState.update { it.copy(
            trackingState = TrackingState.TRACKING,
            totalPausedDuration = it.totalPausedDuration + pauseDuration
        ) }
        startLocationUpdates()
    }

    fun stopTracking() {
        val state = _uiState.value
        val durationMinutes = ((System.currentTimeMillis() - state.startTime - state.totalPausedDuration) / 1000 / 60).toInt()
        
        analyticsHelper.logLiveTrackingStopped(
            durationMinutes = durationMinutes,
            distanceKm = state.totalDistance,
            caloriesBurned = state.caloriesBurned
        )
        
        _uiState.update { it.copy(
            trackingState = TrackingState.STOPPED
        ) }
        stopLocationUpdates()
    }

    fun saveWorkout() {
        viewModelScope.launch {
            val state = _uiState.value
            val userId = sessionManager.userId ?: return@launch
            
            val duration = ((System.currentTimeMillis() - state.startTime - state.totalPausedDuration) / 1000 / 60).toInt()
            
            // Save workout with tracked data
            workoutRepository.addWorkout(
                userId = userId,
                activityId = 1, // Running
                durationMinutes = duration,
                distanceKm = state.totalDistance,
                latitude = routePoints.firstOrNull()?.latitude,
                longitude = routePoints.firstOrNull()?.longitude,
                workoutDate = LocalDateTime.now().toString()
            ).collect { result ->
                when (result) {
                    is Result.Success -> {
                        analyticsHelper.logWorkoutCompleted(
                            activityName = "Running",
                            mode = WorkoutMode.LIVE_TRACKING,
                            durationMinutes = duration,
                            distanceKm = state.totalDistance,
                            caloriesBurned = state.caloriesBurned
                        )
                        analyticsHelper.logWorkoutSaved("Running", WorkoutMode.LIVE_TRACKING)
                        
                        _uiState.update { it.copy(
                            isSaved = true,
                            successMessage = "Workout saved successfully!"
                        ) }
                    }
                    is Result.Error -> {
                        _uiState.update { it.copy(
                            errorMessage = result.message
                        ) }
                    }
                    else -> {}
                }
            }
        }
    }

    private fun startLocationUpdates() {
        if (checkLocationPermission()) {
            try {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    mainLooper
                )
            } catch (e: SecurityException) {
                _uiState.update { it.copy(
                    errorMessage = "Location permission denied"
                ) }
            }
        }
    }

    private val mainLooper: android.os.Looper
        get() = android.os.Looper.getMainLooper()

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun processLocationUpdate(location: Location) {
        val locationPoint = LocationPoint(
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = location.altitude,
            accuracy = location.accuracy,
            speed = location.speed,
            timestamp = LocalDateTime.now()
        )

        routePoints.add(locationPoint)

        // Calculate distance
        lastLocation?.let { last ->
            val distance = calculateDistance(
                last.latitude, last.longitude,
                location.latitude, location.longitude
            )
            totalDistance += distance
        }

        lastLocation = location

        // Calculate pace (min/km)
        val pace = if (location.speed > 0) {
            (1000 / (location.speed * 60)).toFloat()
        } else 0f

        // Calculate calories (rough estimate)
        val weightKg = sessionManager.currentUser.value?.weightKg ?: 70.0
        val calories = calculateCalories(totalDistance, weightKg)

        // Determine GPS signal quality
        val gpsQuality = when {
            location.accuracy <= 5 -> GpsSignalQuality.EXCELLENT
            location.accuracy <= 10 -> GpsSignalQuality.GOOD
            location.accuracy <= 20 -> GpsSignalQuality.FAIR
            location.accuracy <= 50 -> GpsSignalQuality.POOR
            else -> GpsSignalQuality.NO_SIGNAL
        }

        _uiState.update { it.copy(
            routePoints = routePoints.toList(),
            totalDistance = totalDistance,
            currentPace = pace,
            caloriesBurned = calories,
            gpsSignalQuality = gpsQuality
        ) }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    private fun calculateCalories(distanceKm: Double, weightKg: Double): Double {
        // Rough estimate: calories = distance * weight * 1.036
        return distanceKm * weightKg * 1.036
    }

    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }
}

data class LiveTrackingUiState(
    val trackingState: TrackingState = TrackingState.IDLE,
    val sessionId: String = "",
    val startTime: Long = 0L,
    val pauseStartTime: Long = 0L,
    val totalPausedDuration: Long = 0L,
    val currentLocation: LocationPoint? = null,
    val routePoints: List<LocationPoint> = emptyList(),
    val totalDistance: Double = 0.0,
    val currentPace: Float = 0f,
    val caloriesBurned: Double = 0.0,
    val gpsSignalQuality: GpsSignalQuality = GpsSignalQuality.NO_SIGNAL,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSaved: Boolean = false
)
