package com.example.fitnesstracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.compose.rememberNavController
import com.example.fitnesstracker.core.ui.theme.FitnessTrackerTheme
import com.example.fitnesstracker.core.util.FcmTokenManager
import com.example.fitnesstracker.navigation.FitnessNavGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point for the Fitness Tracker app.
 * Uses Jetpack Compose for UI.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Notification permission granted")
            retrieveFcmToken()
        } else {
            Log.d(TAG, "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // For older versions, retrieve token directly
            retrieveFcmToken()
        }
        
        setContent {
            FitnessTrackerTheme {
                val navController = rememberNavController()
                FitnessNavGraph(navController = navController)
            }
        }
    }
    
    private fun retrieveFcmToken() {
        FcmTokenManager.getFcmToken { token ->
            Log.d(TAG, "FCM Token for testing: $token")
        }
    }
    
    companion object {
        private const val TAG = "MainActivity"
    }
}