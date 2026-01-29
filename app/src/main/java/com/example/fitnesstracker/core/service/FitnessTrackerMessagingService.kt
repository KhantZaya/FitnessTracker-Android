package com.example.fitnesstracker.core.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.fitnesstracker.MainActivity
import com.example.fitnesstracker.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Firebase Cloud Messaging service for handling push notifications.
 * Receives notifications from Firebase Console and displays them to the user.
 */
class FitnessTrackerMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "Message received from: ${remoteMessage.from}")

        remoteMessage.notification?.let {
            Log.d(TAG, "Notification title: ${it.title}")
            Log.d(TAG, "Notification body: ${it.body}")
            sendNotification(
                title = it.title ?: "Fitness Tracker",
                body = it.body ?: "",
                data = remoteMessage.data
            )
        }

        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "New FCM token generated: $token")
        sendTokenToBackend(token)
    }

    private fun sendNotification(title: String, body: String, data: Map<String, String>) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Fitness Tracker Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for workouts, goals, and achievements"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun handleDataMessage(data: Map<String, String>) {
        val notificationType = data["type"] ?: return
        
        when (notificationType) {
            "workout_reminder" -> {
                Log.d(TAG, "Workout reminder received: ${data["message"]}")
            }
            "goal_achievement" -> {
                Log.d(TAG, "Goal achievement notification: ${data["goal_name"]}")
            }
            "weekly_summary" -> {
                Log.d(TAG, "Weekly summary notification received")
            }
            else -> {
                Log.d(TAG, "Unknown notification type: $notificationType")
            }
        }
    }

    private fun sendTokenToBackend(token: String) {
        Log.d(TAG, "TODO: Send FCM token to backend API: $token")
    }

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID = "fitness_tracker_notifications"
        private const val NOTIFICATION_ID = 1
    }
}
