# Firebase Analytics Integration Guide

## Overview
Firebase Analytics has been integrated into the Fitness Tracker app to track user interactions and behavior across key features. This document provides setup instructions and details about tracked events.

---

## Setup Instructions

### 1. Add google-services.json

You need to add your Firebase configuration file to enable Analytics:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project (or create a new one)
3. Click on **Project Settings** (gear icon)
4. Under **Your apps**, add an Android app if you haven't already:
   - Package name: `com.example.fitnesstracker`
   - App nickname: `Fitness Tracker` (optional)
   - Debug signing certificate SHA-1: (optional for now)
5. Download the `google-services.json` file
6. Place it in: `app/google-services.json`

### 2. Sync Gradle

After adding `google-services.json`, sync your project:
```bash
./gradlew clean build
```

### 3. Enable Analytics in Firebase Console

1. In Firebase Console, go to **Analytics** → **Dashboard**
2. Analytics should be automatically enabled for your project
3. Wait 24 hours for initial data to appear

---

## Tracked Events

### 🎯 Goal Events

#### `goal_created`
Triggered when a user creates a new fitness goal.

**Parameters:**
- `goal_type` (string): Type of goal (daily_steps, weekly_workouts, monthly_distance, weight_loss)
- `target_value` (double): Target value for the goal

**Example:**
```kotlin
analyticsHelper.logGoalCreated("daily_steps", 10000.0)
```

#### `goal_updated`
Triggered when a user updates an existing goal.

**Parameters:**
- `goal_type` (string): Type of goal
- `target_value` (double): New target value

#### `goal_deleted`
Triggered when a user deletes a goal.

**Parameters:**
- `goal_type` (string): Type of goal deleted

---

### 🏃 Activity Selection Events

#### `activity_selected`
Triggered when a user selects an activity type for their workout.

**Parameters:**
- `activity_name` (string): Name of the activity (e.g., "Running", "Cycling")
- `activity_id` (int): ID of the activity

**Example:**
```kotlin
analyticsHelper.logActivitySelected("Running", 1)
```

---

### 📝 Workout Mode Events

#### `workout_mode_selected`
Triggered when a user chooses between manual entry or live tracking.

**Parameters:**
- `workout_mode` (string): "manual" or "live_tracking"

**Example:**
```kotlin
analyticsHelper.logWorkoutModeSelected(WorkoutMode.LIVE_TRACKING)
```

---

### 💪 Workout Events

#### `workout_started`
Triggered when a user starts a workout (manual or live tracking).

**Parameters:**
- `activity_name` (string): Activity type
- `workout_mode` (string): "manual" or "live_tracking"

#### `workout_completed`
Triggered when a workout is finished.

**Parameters:**
- `activity_name` (string): Activity type
- `workout_mode` (string): "manual" or "live_tracking"
- `duration_minutes` (int): Duration in minutes
- `distance_km` (double, optional): Distance covered
- `calories_burned` (double): Calories burned

**Example:**
```kotlin
analyticsHelper.logWorkoutCompleted(
    activityName = "Running",
    mode = WorkoutMode.LIVE_TRACKING,
    durationMinutes = 30,
    distanceKm = 5.2,
    caloriesBurned = 320.0
)
```

#### `workout_saved`
Triggered when a workout is successfully saved to the backend.

**Parameters:**
- `activity_name` (string): Activity type
- `workout_mode` (string): "manual" or "live_tracking"

---

### 📍 Live Tracking Events

#### `live_tracking_started`
Triggered when GPS tracking begins.

**Parameters:** None

#### `live_tracking_paused`
Triggered when user pauses live tracking.

**Parameters:**
- `duration_minutes` (int): Duration before pause
- `distance_km` (double): Distance covered before pause

#### `live_tracking_resumed`
Triggered when user resumes tracking after pause.

**Parameters:** None

#### `live_tracking_stopped`
Triggered when user stops live tracking.

**Parameters:**
- `duration_minutes` (int): Total duration
- `distance_km` (double): Total distance
- `calories_burned` (double): Total calories

---

### 📱 Screen View Events

#### `screen_view`
Automatically tracked for key screens.

**Parameters:**
- `screen_name` (string): Name of the screen
- `screen_class` (string): Class name of the screen

**Tracked Screens:**
- Workout Mode Selection
- Add Workout
- Live Tracking
- Goal List
- Add Goal

---

## Implementation Details

### FirebaseAnalyticsHelper

The `FirebaseAnalyticsHelper` class is a singleton injected via Hilt that provides convenient methods for logging events.

**Location:** `app/src/main/java/com/example/fitnesstracker/core/analytics/FirebaseAnalyticsHelper.kt`

**Usage in ViewModels:**
```kotlin
@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val analyticsHelper: FirebaseAnalyticsHelper,
    // ... other dependencies
) : ViewModel() {
    
    fun selectActivity(activity: Activity) {
        analyticsHelper.logActivitySelected(activity.name, activity.id)
        // ... rest of logic
    }
}
```

**Usage in Composables:**
```kotlin
@Composable
fun WorkoutModeSelectionScreen(
    analyticsHelper: FirebaseAnalyticsHelper,
    // ... other parameters
) {
    LaunchedEffect(Unit) {
        analyticsHelper.logScreenView("Workout Mode Selection", "WorkoutModeSelectionScreen")
    }
}
```

---

## Viewing Analytics Data

### Firebase Console

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Navigate to **Analytics** → **Events**
4. View real-time and historical event data

### Key Metrics to Monitor

1. **User Engagement**
   - Most selected activities
   - Preferred workout mode (manual vs live tracking)
   - Average workout duration

2. **Goal Tracking**
   - Most created goal types
   - Goal completion rates
   - Average target values

3. **Feature Usage**
   - Live tracking adoption rate
   - Pause/resume frequency
   - Workout save success rate

4. **User Journey**
   - Screen flow analysis
   - Drop-off points
   - Feature discovery

---

## Custom Dashboards

Create custom dashboards in Firebase Console:

1. Go to **Analytics** → **Custom Dashboards**
2. Click **Create Dashboard**
3. Add cards for specific metrics:
   - Event count by type
   - User engagement over time
   - Conversion funnels

---

## Event Parameters Reference

### Common Parameters

| Parameter | Type | Description |
|-----------|------|-------------|
| `goal_type` | string | Type of fitness goal |
| `target_value` | double | Numeric target for goals |
| `activity_name` | string | Name of workout activity |
| `activity_id` | int | ID of workout activity |
| `workout_mode` | string | "manual" or "live_tracking" |
| `duration_minutes` | int | Workout duration in minutes |
| `distance_km` | double | Distance in kilometers |
| `calories_burned` | double | Calories burned |

---

## Best Practices

### 1. Event Naming
- Use snake_case for event names
- Keep names descriptive but concise
- Group related events with common prefixes

### 2. Parameter Naming
- Use snake_case for parameter names
- Keep parameter names consistent across events
- Limit to 25 parameters per event

### 3. Data Privacy
- Never log personally identifiable information (PII)
- Avoid logging sensitive health data beyond aggregates
- Follow GDPR and privacy regulations

### 4. Testing
- Use Firebase DebugView for real-time testing
- Enable debug mode on your device:
```bash
adb shell setprop debug.firebase.analytics.app com.example.fitnesstracker
```

- Disable debug mode:
```bash
adb shell setprop debug.firebase.analytics.app .none.
```

---

## Troubleshooting

### Events Not Showing Up

1. **Check google-services.json**
   - Ensure file is in `app/` directory
   - Verify package name matches

2. **Wait for Data**
   - Analytics data can take 24 hours to appear
   - Use DebugView for real-time testing

3. **Check Internet Connection**
   - Events are batched and sent periodically
   - Requires active internet connection

4. **Verify Firebase SDK**
   - Check that Firebase BOM is properly imported
   - Ensure Google Services plugin is applied

### Debug Mode

Enable debug logging in Logcat:
```bash
adb shell setprop log.tag.FA VERBOSE
adb shell setprop log.tag.FA-SVC VERBOSE
adb logcat -v time -s FA FA-SVC
```

---

## Analytics Events Summary

| Event Name | Trigger | Key Parameters |
|------------|---------|----------------|
| `goal_created` | User creates goal | goal_type, target_value |
| `activity_selected` | User selects activity | activity_name, activity_id |
| `workout_mode_selected` | User chooses mode | workout_mode |
| `workout_started` | Workout begins | activity_name, workout_mode |
| `workout_completed` | Workout finishes | duration, distance, calories |
| `workout_saved` | Workout saved | activity_name, workout_mode |
| `live_tracking_started` | GPS tracking starts | - |
| `live_tracking_paused` | Tracking paused | duration, distance |
| `live_tracking_resumed` | Tracking resumed | - |
| `live_tracking_stopped` | Tracking stopped | duration, distance, calories |
| `screen_view` | Screen displayed | screen_name, screen_class |

---

## Future Enhancements

Potential analytics to add:

1. **User Retention**
   - Daily active users
   - Weekly active users
   - Churn prediction

2. **Performance Metrics**
   - App load time
   - Screen load time
   - API response time

3. **Feature Adoption**
   - New feature usage
   - Feature abandonment
   - A/B testing results

4. **Social Features**
   - Share events
   - Achievement unlocks
   - Challenge participation

---

## Support

For issues or questions:
- Firebase Documentation: https://firebase.google.com/docs/analytics
- Firebase Support: https://firebase.google.com/support
- Stack Overflow: Tag with `firebase-analytics` and `android`

---

## Summary

✅ **Firebase Analytics is now integrated** and tracking:
- Goal creation and management
- Activity selection
- Workout mode selection (manual vs live tracking)
- Workout completion and saving
- Live tracking events (start, pause, resume, stop)
- Screen views

All events are automatically sent to Firebase and will be available in the Analytics dashboard within 24 hours.
