package com.example.fitnesstracker.domain.model

import java.time.LocalDateTime

/**
 * Represents a single GPS location point during workout tracking
 */
data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double? = null,
    val accuracy: Float,
    val speed: Float? = null, // m/s
    val timestamp: LocalDateTime
)

/**
 * Represents real-time tracking data for a workout session
 */
data class TrackingData(
    val sessionId: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime? = null,
    val routePoints: List<LocationPoint> = emptyList(),
    val totalDistance: Double = 0.0, // in kilometers
    val currentSpeed: Float = 0f, // in km/h
    val averageSpeed: Float = 0f, // in km/h
    val maxSpeed: Float = 0f, // in km/h
    val duration: Long = 0L, // in seconds
    val caloriesBurned: Double = 0.0,
    val steps: Int? = null,
    val isPaused: Boolean = false,
    val pausedDuration: Long = 0L // in seconds
)

/**
 * Represents the current state of workout tracking
 */
enum class TrackingState {
    IDLE,
    TRACKING,
    PAUSED,
    STOPPED
}

/**
 * Workout tracking mode selection
 */
enum class WorkoutMode {
    MANUAL,      // Traditional manual input mode
    LIVE_TRACKING // GPS-based live tracking mode
}

/**
 * GPS signal quality indicator
 */
enum class GpsSignalQuality {
    NO_SIGNAL,
    POOR,
    FAIR,
    GOOD,
    EXCELLENT
}
