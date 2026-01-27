package com.example.fitnesstracker.core.util

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Utility object for managing Firebase Cloud Messaging tokens.
 * Use this to retrieve the FCM token for testing or sending to backend.
 */
object FcmTokenManager {
    
    private const val TAG = "FcmTokenManager"
    
    /**
     * Retrieves the current FCM token.
     * @param onTokenReceived Callback invoked with the token when retrieved successfully.
     */
    fun getFcmToken(onTokenReceived: (String) -> Unit) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d(TAG, "FCM Token retrieved: $token")
                onTokenReceived(token)
            } else {
                Log.e(TAG, "Failed to retrieve FCM token", task.exception)
            }
        }
    }
    
    /**
     * Subscribes to a topic for receiving targeted notifications.
     * @param topic The topic name to subscribe to (e.g., "workout_reminders").
     */
    fun subscribeToTopic(topic: String, onComplete: (Boolean) -> Unit = {}) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Successfully subscribed to topic: $topic")
                    onComplete(true)
                } else {
                    Log.e(TAG, "Failed to subscribe to topic: $topic", task.exception)
                    onComplete(false)
                }
            }
    }
    
    /**
     * Unsubscribes from a topic.
     * @param topic The topic name to unsubscribe from.
     */
    fun unsubscribeFromTopic(topic: String, onComplete: (Boolean) -> Unit = {}) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Successfully unsubscribed from topic: $topic")
                    onComplete(true)
                } else {
                    Log.e(TAG, "Failed to unsubscribe from topic: $topic", task.exception)
                    onComplete(false)
                }
            }
    }
}
