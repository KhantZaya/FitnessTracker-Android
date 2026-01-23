package com.example.fitnesstracker.feature.goal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.core.ui.components.ProgressBarWithLabel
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
        topBar = {
            TopAppBar(
                title = { Text("Fitness Goals") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddGoal,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) }

                    items(uiState.goals) { goal ->
                        GoalCard(goal = goal)
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun GoalCard(
    modifier: Modifier = Modifier,
    goal: FitnessGoal
) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd")

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Column {
                    Text(
                        text = formatGoalType(goal.goalType),
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (goal.activity != null) {
                        Text(
                            text = goal.activity.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(status = goal.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Target info
            Text(
                text = "Target: ${formatTargetValue(goal.goalType, goal.targetValue)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            ProgressBarWithLabel(
                progress = (goal.progressPercent / 100).toFloat(),
                label = "${formatTargetValue(goal.goalType, goal.currentValue)} / ${formatTargetValue(goal.goalType, goal.targetValue)}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Date range
            Text(
                text = "${goal.startDate.format(dateFormatter)} - ${goal.endDate.format(dateFormatter)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusBadge(
    modifier: Modifier = Modifier,
    status: GoalStatus
) {
    val (color, text) = when (status) {
        GoalStatus.NOT_STARTED -> MaterialTheme.colorScheme.outline to "Not Started"
        GoalStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary to "In Progress"
        GoalStatus.COMPLETED -> MaterialTheme.colorScheme.tertiary to "Completed"
        GoalStatus.EXPIRED -> MaterialTheme.colorScheme.error to "Expired"
    }

    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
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
