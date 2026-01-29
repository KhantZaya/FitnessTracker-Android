package com.example.fitnesstracker.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnesstracker.core.analytics.FirebaseAnalyticsHelper
import com.example.fitnesstracker.core.ui.theme.FitTrackerColors
import com.example.fitnesstracker.domain.model.WorkoutMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutModeSelectionScreen(
    modifier: Modifier = Modifier,
    analyticsHelper: FirebaseAnalyticsHelper,
    onNavigateBack: () -> Unit,
    onModeSelected: (WorkoutMode) -> Unit
) {
    LaunchedEffect(Unit) {
        analyticsHelper.logScreenView("Workout Mode Selection", "WorkoutModeSelectionScreen")
    }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Choose Workout Mode", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "How would you like to log your workout?",
                fontSize = 16.sp,
                color = FitTrackerColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // Live Tracking Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        analyticsHelper.logWorkoutModeSelected(com.example.fitnesstracker.core.analytics.WorkoutMode.LIVE_TRACKING)
                        onModeSelected(WorkoutMode.LIVE_TRACKING)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(FitTrackerColors.Primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            null,
                            tint = FitTrackerColors.Primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Live Tracking",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = FitTrackerColors.Primary,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "NEW",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Track your route with GPS in real-time",
                            fontSize = 14.sp,
                            color = FitTrackerColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureChip("GPS Route")
                            FeatureChip("Live Stats")
                            FeatureChip("Auto-save")
                        }
                    }
                    
                    Icon(
                        Icons.Default.ChevronRight,
                        null,
                        tint = FitTrackerColors.TextSecondary
                    )
                }
            }

            // Manual Entry Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        analyticsHelper.logWorkoutModeSelected(com.example.fitnesstracker.core.analytics.WorkoutMode.MANUAL)
                        onModeSelected(WorkoutMode.MANUAL)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(FitTrackerColors.Blue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            null,
                            tint = FitTrackerColors.Blue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Manual Entry",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Log your workout details manually",
                            fontSize = 14.sp,
                            color = FitTrackerColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureChip("Quick")
                            FeatureChip("Simple")
                            FeatureChip("No GPS")
                        }
                    }
                    
                    Icon(
                        Icons.Default.ChevronRight,
                        null,
                        tint = FitTrackerColors.TextSecondary
                    )
                }
            }

            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = FitTrackerColors.ProgressBackground
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = FitTrackerColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Choose the best option for you",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = FitTrackerColors.PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "• Use Live Tracking for outdoor runs and walks\n" +
                            "• Use Manual Entry for gym workouts or when GPS is unavailable",
                            fontSize = 13.sp,
                            color = FitTrackerColors.PrimaryDark,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureChip(text: String) {
    Surface(
        color = FitTrackerColors.ProgressBackground,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = FitTrackerColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
