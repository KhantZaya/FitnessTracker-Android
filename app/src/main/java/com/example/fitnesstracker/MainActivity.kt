package com.example.fitnesstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.fitnesstracker.core.ui.theme.FitnessTrackerTheme
import com.example.fitnesstracker.navigation.FitnessNavGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point for the Fitness Tracker app.
 * Uses Jetpack Compose for UI.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            FitnessTrackerTheme {
                val navController = rememberNavController()
                FitnessNavGraph(navController = navController)
            }
        }
    }
}