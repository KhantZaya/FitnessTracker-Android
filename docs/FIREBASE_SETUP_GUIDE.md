# Firebase Push Notifications Setup Guide

## Overview

This guide explains how to set up and use Firebase Cloud Messaging (FCM) push notifications in the Fitness Tracker Android app. The implementation allows you to send notifications from the Firebase Console to all app users.

---

## Prerequisites

- Firebase project created at [Firebase Console](https://console.firebase.google.com/)
- Android app registered in Firebase project
- `google-services.json` file downloaded and placed in `app/` directory

---

## Implementation Summary

### ✅ What's Already Implemented

1. **Dependencies Added**
   - Firebase BOM (Bill of Materials) v32.7.0
   - Firebase Cloud Messaging
   - Firebase Analytics
   - Google Services plugin v4.4.0

2. **Files Created**
   - `FitnessTrackerMessagingService.kt` - Handles incoming notifications
   - `FcmTokenManager.kt` - Utility for token management and topic subscriptions

3. **Permissions Added**
   - `POST_NOTIFICATIONS` - Required for Android 13+
   - Service declaration in AndroidManifest.xml

4. **MainActivity Updated**
   - Runtime notification permission request (Android 13+)
   - FCM token retrieval on app launch

---

## Setup Steps

### Step 1: Add Firebase to Your Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select existing one
3. Click "Add app" → Select Android
4. Enter package name: `com.example.fitnesstracker`
5. (Optional) Add SHA-1 certificate fingerprint:
   ```bash
   cd android
   ./gradlew signingReport
   ```
6. Download `google-services.json`
7. Place it in `app/` directory (same level as `build.gradle.kts`)

### Step 2: Sync Project

Run Gradle sync to apply all Firebase dependencies:
```bash
./gradlew build
```

### Step 3: Test FCM Token Generation

1. Run the app on a device or emulator
2. Grant notification permission when prompted
3. Check Logcat for FCM token:
   ```
   Filter: "FCM Token for testing"
   ```
4. Copy the token for testing notifications

---

## Sending Notifications from Firebase Console

### Method 1: Send to All Devices

1. Go to Firebase Console → **Cloud Messaging**
2. Click **"Send your first message"** or **"New campaign"**
3. Fill in notification details:
   - **Notification title**: "Workout Reminder"
   - **Notification text**: "Time to log your workout!"
   - **Notification image** (optional): Add image URL
4. Click **"Next"**
5. **Target**: Select your app
6. **Scheduling**: Send now or schedule
7. Click **"Review"** → **"Publish"**

### Method 2: Send to Specific Device (Testing)

1. Go to Firebase Console → **Cloud Messaging**
2. Click **"Send test message"**
3. Paste the FCM token from Logcat
4. Click **"Test"**

### Method 3: Send with Custom Data

Use the **Composer** with additional options:

**Notification payload**:
```json
{
  "notification": {
    "title": "Goal Achieved!",
    "body": "You've completed your weekly distance goal!"
  },
  "data": {
    "type": "goal_achievement",
    "goal_id": "123",
    "screen": "goals"
  }
}
```

**Custom data types supported**:
- `workout_reminder` - Workout reminder notifications
- `goal_achievement` - Goal completion notifications
- `weekly_summary` - Weekly stats summary

---

## Topic-Based Notifications

Subscribe users to topics for targeted notifications:

```kotlin
// In your ViewModel or Activity
FcmTokenManager.subscribeToTopic("workout_reminders") { success ->
    if (success) {
        Log.d("FCM", "Subscribed to workout reminders")
    }
}
```

**Available topics**:
- `workout_reminders` - Daily workout reminders
- `goal_updates` - Goal achievement notifications
- `weekly_summaries` - Weekly progress reports

Send to topic from Firebase Console:
1. Select **"Topic"** as target
2. Enter topic name (e.g., `workout_reminders`)
3. Send notification

---

## Notification Handling

### Foreground Notifications

When app is open, notifications are handled by `FitnessTrackerMessagingService`:

```kotlin
override fun onMessageReceived(remoteMessage: RemoteMessage) {
    // Display notification
    sendNotification(title, body, data)
    
    // Handle custom data
    handleDataMessage(remoteMessage.data)
}
```

### Background Notifications

When app is in background, Firebase automatically displays the notification. Tapping it opens the app.

### Notification Channel

Notifications use the channel:
- **ID**: `fitness_tracker_notifications`
- **Name**: "Fitness Tracker Notifications"
- **Importance**: HIGH (shows as heads-up notification)

---

## Backend Integration (Optional)

To send notifications from your PHP backend:

### Get Server Key

1. Go to Firebase Console → **Project Settings**
2. Click **"Cloud Messaging"** tab
3. Copy **"Server key"**

### PHP Example

```php
<?php
$serverKey = "YOUR_SERVER_KEY_HERE";
$deviceToken = "USER_FCM_TOKEN";

$notification = [
    "to" => $deviceToken,
    "notification" => [
        "title" => "Workout Reminder",
        "body" => "Don't forget to log your workout today!",
        "icon" => "ic_launcher"
    ],
    "data" => [
        "type" => "workout_reminder",
        "screen" => "dashboard"
    ]
];

$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, "https://fcm.googleapis.com/fcm/send");
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    "Content-Type: application/json",
    "Authorization: key=" . $serverKey
]);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($notification));

$result = curl_exec($ch);
curl_close($ch);

echo $result;
?>
```

### Store FCM Tokens

Update `FitnessTrackerMessagingService.kt` to send tokens to your backend:

```kotlin
private fun sendTokenToBackend(token: String) {
    // TODO: Implement API call to your backend
    // Example:
    // api.updateFcmToken(userId, token)
}
```

---

## Testing Checklist

- [ ] `google-services.json` file added to `app/` directory
- [ ] App builds successfully without errors
- [ ] Notification permission granted on Android 13+
- [ ] FCM token appears in Logcat
- [ ] Test notification received from Firebase Console
- [ ] Notification displays correctly
- [ ] Tapping notification opens the app
- [ ] Custom data payload handled correctly

---

## Troubleshooting

### Issue: No FCM Token Generated

**Solution**:
- Ensure `google-services.json` is in correct location
- Check internet connection
- Verify Firebase project is active
- Check Logcat for errors

### Issue: Notifications Not Received

**Solution**:
- Verify notification permission granted
- Check device has internet connection
- Ensure app is not in battery optimization mode
- Test with "Send test message" using device token

### Issue: Build Errors

**Solution**:
- Run `./gradlew clean build`
- Verify all Firebase dependencies are synced
- Check `google-services.json` is valid

### Issue: Token Changes Frequently

**Solution**:
- This is normal behavior
- Implement token refresh in `onNewToken()`
- Always send latest token to backend

---

## Notification Examples

### Daily Workout Reminder
```json
{
  "notification": {
    "title": "Time to Move! 🏃",
    "body": "Log your workout and stay on track with your fitness goals."
  },
  "data": {
    "type": "workout_reminder",
    "screen": "workout_mode_selection"
  }
}
```

### Goal Achievement
```json
{
  "notification": {
    "title": "Goal Completed! 🎉",
    "body": "Congratulations! You've reached your weekly distance goal of 50km."
  },
  "data": {
    "type": "goal_achievement",
    "goal_id": "123",
    "screen": "goals"
  }
}
```

### Weekly Summary
```json
{
  "notification": {
    "title": "Your Weekly Summary 📊",
    "body": "You completed 5 workouts and burned 2,500 calories this week!"
  },
  "data": {
    "type": "weekly_summary",
    "screen": "dashboard"
  }
}
```

---

## Best Practices

1. **Request Permission Appropriately**
   - Request notification permission after user sees value
   - Explain why notifications are beneficial

2. **Use Topics for Segmentation**
   - Subscribe users to relevant topics only
   - Allow users to manage topic subscriptions

3. **Keep Notifications Relevant**
   - Send timely, personalized notifications
   - Avoid notification spam

4. **Handle Token Refresh**
   - Always update backend with latest token
   - Implement retry logic for failed updates

5. **Test Thoroughly**
   - Test on different Android versions
   - Test foreground and background scenarios
   - Test with different notification types

---

## Next Steps

1. **Add google-services.json** to your project
2. **Test notifications** from Firebase Console
3. **Implement backend integration** to send tokens to server
4. **Add topic subscriptions** for user preferences
5. **Create notification scheduling** for workout reminders

---

## Resources

- [Firebase Cloud Messaging Documentation](https://firebase.google.com/docs/cloud-messaging)
- [Android Notification Guide](https://developer.android.com/develop/ui/views/notifications)
- [Firebase Console](https://console.firebase.google.com/)

---

## Support

For issues or questions:
1. Check Firebase Console logs
2. Review Logcat for error messages
3. Verify all setup steps completed
4. Test with Firebase Console test message feature
