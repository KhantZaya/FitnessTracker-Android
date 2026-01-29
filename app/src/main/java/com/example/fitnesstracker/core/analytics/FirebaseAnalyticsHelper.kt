package com.example.fitnesstracker.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAnalyticsHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val firebaseAnalytics: FirebaseAnalytics by lazy {
        Firebase.analytics
    }

    // Goal Events
    fun logGoalCreated(goalType: String, targetValue: Double) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.GOAL_TYPE, goalType)
            putDouble(AnalyticsParams.TARGET_VALUE, targetValue)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.GOAL_CREATED, bundle)
    }

    fun logGoalUpdated(goalType: String, targetValue: Double) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.GOAL_TYPE, goalType)
            putDouble(AnalyticsParams.TARGET_VALUE, targetValue)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.GOAL_UPDATED, bundle)
    }

    fun logGoalDeleted(goalType: String) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.GOAL_TYPE, goalType)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.GOAL_DELETED, bundle)
    }

    // Activity Selection Events
    fun logActivitySelected(activityName: String, activityId: Int) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.ACTIVITY_NAME, activityName)
            putInt(AnalyticsParams.ACTIVITY_ID, activityId)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.ACTIVITY_SELECTED, bundle)
    }

    // Workout Mode Events
    fun logWorkoutModeSelected(mode: String) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.WORKOUT_MODE, mode)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.WORKOUT_MODE_SELECTED, bundle)
    }

    // Workout Events
    fun logWorkoutStarted(activityName: String, mode: String) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.ACTIVITY_NAME, activityName)
            putString(AnalyticsParams.WORKOUT_MODE, mode)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.WORKOUT_STARTED, bundle)
    }

    fun logWorkoutCompleted(
        activityName: String,
        mode: String,
        durationMinutes: Int,
        distanceKm: Double?,
        caloriesBurned: Double
    ) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.ACTIVITY_NAME, activityName)
            putString(AnalyticsParams.WORKOUT_MODE, mode)
            putInt(AnalyticsParams.DURATION_MINUTES, durationMinutes)
            distanceKm?.let { putDouble(AnalyticsParams.DISTANCE_KM, it) }
            putDouble(AnalyticsParams.CALORIES_BURNED, caloriesBurned)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.WORKOUT_COMPLETED, bundle)
    }

    fun logWorkoutSaved(activityName: String, mode: String) {
        val bundle = Bundle().apply {
            putString(AnalyticsParams.ACTIVITY_NAME, activityName)
            putString(AnalyticsParams.WORKOUT_MODE, mode)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.WORKOUT_SAVED, bundle)
    }

    // Live Tracking Events
    fun logLiveTrackingStarted() {
        firebaseAnalytics.logEvent(AnalyticsEvents.LIVE_TRACKING_STARTED, null)
    }

    fun logLiveTrackingPaused(durationMinutes: Int, distanceKm: Double) {
        val bundle = Bundle().apply {
            putInt(AnalyticsParams.DURATION_MINUTES, durationMinutes)
            putDouble(AnalyticsParams.DISTANCE_KM, distanceKm)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.LIVE_TRACKING_PAUSED, bundle)
    }

    fun logLiveTrackingResumed() {
        firebaseAnalytics.logEvent(AnalyticsEvents.LIVE_TRACKING_RESUMED, null)
    }

    fun logLiveTrackingStopped(
        durationMinutes: Int,
        distanceKm: Double,
        caloriesBurned: Double
    ) {
        val bundle = Bundle().apply {
            putInt(AnalyticsParams.DURATION_MINUTES, durationMinutes)
            putDouble(AnalyticsParams.DISTANCE_KM, distanceKm)
            putDouble(AnalyticsParams.CALORIES_BURNED, caloriesBurned)
        }
        firebaseAnalytics.logEvent(AnalyticsEvents.LIVE_TRACKING_STOPPED, bundle)
    }

    // Screen View Events
    fun logScreenView(screenName: String, screenClass: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    // User Properties
    fun setUserProperty(propertyName: String, propertyValue: String) {
        firebaseAnalytics.setUserProperty(propertyName, propertyValue)
    }
}

object AnalyticsEvents {
    // Goal Events
    const val GOAL_CREATED = "goal_created"
    const val GOAL_UPDATED = "goal_updated"
    const val GOAL_DELETED = "goal_deleted"

    // Activity Events
    const val ACTIVITY_SELECTED = "activity_selected"

    // Workout Mode Events
    const val WORKOUT_MODE_SELECTED = "workout_mode_selected"

    // Workout Events
    const val WORKOUT_STARTED = "workout_started"
    const val WORKOUT_COMPLETED = "workout_completed"
    const val WORKOUT_SAVED = "workout_saved"

    // Live Tracking Events
    const val LIVE_TRACKING_STARTED = "live_tracking_started"
    const val LIVE_TRACKING_PAUSED = "live_tracking_paused"
    const val LIVE_TRACKING_RESUMED = "live_tracking_resumed"
    const val LIVE_TRACKING_STOPPED = "live_tracking_stopped"
}

object AnalyticsParams {
    // Goal Parameters
    const val GOAL_TYPE = "goal_type"
    const val TARGET_VALUE = "target_value"

    // Activity Parameters
    const val ACTIVITY_NAME = "activity_name"
    const val ACTIVITY_ID = "activity_id"

    // Workout Parameters
    const val WORKOUT_MODE = "workout_mode"
    const val DURATION_MINUTES = "duration_minutes"
    const val DISTANCE_KM = "distance_km"
    const val CALORIES_BURNED = "calories_burned"
}

object WorkoutMode {
    const val MANUAL = "manual"
    const val LIVE_TRACKING = "live_tracking"
}
