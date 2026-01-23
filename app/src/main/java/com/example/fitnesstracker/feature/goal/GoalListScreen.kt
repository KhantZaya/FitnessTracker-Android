package com.example.fitnesstracker.feature.goal

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.core.ui.theme.FitTrackerColors
import com.example.fitnesstracker.domain.model.FitnessGoal
import com.example.fitnesstracker.domain.model.GoalStatus
import com.example.fitnesstracker.domain.model.GoalType
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalListScreen(
    modifier: Modifier = Modifier,
    viewModel: GoalViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToAddGoal: () -> Unit
) {
    val uiState by viewModel.listState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadGoals()
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("My Goals", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddGoal,
                containerColor = FitTrackerColors.Primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Goal", fontWeight = FontWeight.SemiBold)
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadGoals() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            uiState.goals.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No goals yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap + to set your first fitness goal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                val activeGoals = uiState.goals.filter { it.status == GoalStatus.IN_PROGRESS || it.status == GoalStatus.NOT_STARTED }
                val completedGoals = uiState.goals.filter { it.status == GoalStatus.COMPLETED || it.status == GoalStatus.EXPIRED }
                val overallProgress = if (uiState.goals.isNotEmpty()) {
                    uiState.goals.sumOf { it.progressPercent } / uiState.goals.size
                } else 0.0

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Overall Progress Card
                    item {
                        OverallProgressCard(
                            progress = overallProgress,
                            completedCount = completedGoals.size,
                            totalCount = uiState.goals.size
                        )
                    }

                    // Active Goals Section
                    if (activeGoals.isNotEmpty()) {
                        item {
                            Text(
                                "Active Goals",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        items(activeGoals) { goal ->
                            GoalCard(goal = goal)
                        }
                    }

                    // Completed Goals Section
                    if (completedGoals.isNotEmpty()) {
                        item {
                            Text(
                                "Completed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = FitTrackerColors.TextSecondary
                            )
                        }
                        items(completedGoals) { goal ->
                            GoalCard(goal = goal)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun OverallProgressCard(
    progress: Double,
    completedCount: Int,
    totalCount: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (progress / 100).toFloat(),
        animationSpec = tween(1000),
        label = "progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FitTrackerColors.ProgressBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Flag,
                            null,
                            tint = FitTrackerColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Overall Completion",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
                Text(
                    "${progress.toInt()}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = FitTrackerColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = FitTrackerColors.Primary,
                trackColor = FitTrackerColors.ProgressBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "You've completed $completedCount out of $totalCount goals this month. Keep it up!",
                fontSize = 13.sp,
                color = FitTrackerColors.TextSecondary
            )
        }
    }
}

@Composable
private fun GoalCard(
    modifier: Modifier = Modifier,
    goal: FitnessGoal
) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    val animatedProgress by animateFloatAsState(
        targetValue = (goal.progressPercent / 100).toFloat(),
        animationSpec = tween(800),
        label = "goalProgress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FitTrackerColors.ProgressBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            getGoalIcon(goal.goalType),
                            null,
                            tint = FitTrackerColors.Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = formatGoalType(goal.goalType),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CalendarToday,
                                null,
                                modifier = Modifier.size(12.dp),
                                tint = FitTrackerColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Target: ${goal.endDate.format(dateFormatter)}",
                                fontSize = 12.sp,
                                color = FitTrackerColors.TextSecondary
                            )
                        }
                    }
                }
                StatusBadge(status = goal.status)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${formatTargetValue(goal.goalType, goal.currentValue)} of ${formatTargetValue(goal.goalType, goal.targetValue)}",
                    fontSize = 13.sp,
                    color = FitTrackerColors.TextSecondary
                )
                Text(
                    "${goal.progressPercent.toInt()}%",
                    fontWeight = FontWeight.Bold,
                    color = FitTrackerColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = FitTrackerColors.Primary,
                trackColor = FitTrackerColors.ProgressBackground
            )
        }
    }
}

private fun getGoalIcon(type: GoalType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        GoalType.DISTANCE -> Icons.Default.Place
        GoalType.DURATION -> Icons.Default.Timer
        GoalType.WORKOUT_COUNT -> Icons.Default.FitnessCenter
    }
}

@Composable
private fun StatusBadge(
    modifier: Modifier = Modifier,
    status: GoalStatus
) {
    val (color, text) = when (status) {
        GoalStatus.NOT_STARTED -> FitTrackerColors.TextSecondary to "Not Started"
        GoalStatus.IN_PROGRESS -> FitTrackerColors.Primary to "Active"
        GoalStatus.COMPLETED -> FitTrackerColors.Primary to "Completed"
        GoalStatus.EXPIRED -> FitTrackerColors.Red to "Expired"
    }

    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

private fun formatGoalType(type: GoalType): String {
    return when (type) {
        GoalType.DISTANCE -> "Distance Goal"
        GoalType.DURATION -> "Duration Goal"
        GoalType.WORKOUT_COUNT -> "Workout Count Goal"
    }
}

private fun formatTargetValue(type: GoalType, value: Double): String {
    return when (type) {
        GoalType.DISTANCE -> String.format("%.1f km", value)
        GoalType.DURATION -> "${value.toInt()} min"
        GoalType.WORKOUT_COUNT -> "${value.toInt()} workouts"
    }
}
