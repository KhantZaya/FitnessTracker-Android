package com.example.fitnesstracker.feature.workout

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.core.ui.components.FitnessButton
import com.example.fitnesstracker.core.ui.components.FitnessTextField
import com.example.fitnesstracker.domain.model.Activity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreen(
    modifier: Modifier = Modifier,
    viewModel: WorkoutViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onWorkoutAdded: () -> Unit
) {
    val uiState by viewModel.addState.collectAsStateWithLifecycle()
    var activityDropdownExpanded by remember { mutableStateOf(false) }

    // Navigate on success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onWorkoutAdded()
            viewModel.resetAddState()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Add Workout") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Activity Selector
            Text(
                text = "Activity Type",
                style = MaterialTheme.typography.labelLarge
            )

            ExposedDropdownMenuBox(
                expanded = activityDropdownExpanded,
                onExpandedChange = { activityDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.selectedActivity?.name ?: "Select Activity",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = activityDropdownExpanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = activityDropdownExpanded,
                    onDismissRequest = { activityDropdownExpanded = false }
                ) {
                    uiState.activities.forEach { activity ->
                        DropdownMenuItem(
                            text = { Text(activity.name) },
                            onClick = {
                                viewModel.selectActivity(activity)
                                activityDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Duration Input
            FitnessTextField(
                value = uiState.durationMinutes,
                onValueChange = viewModel::updateDuration,
                label = "Duration (minutes)",
                keyboardType = KeyboardType.Number,
                enabled = !uiState.isLoading
            )

            // Distance Input (only for activities that require it)
            if (uiState.selectedActivity?.requiresDistance == true) {
                FitnessTextField(
                    value = uiState.distanceKm,
                    onValueChange = viewModel::updateDistance,
                    label = "Distance (km)",
                    keyboardType = KeyboardType.Decimal,
                    enabled = !uiState.isLoading
                )
            }

            // GPS Data (optional - placeholder for future implementation)
            Text(
                text = "GPS tracking is optional and can be enabled in future updates.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Error message
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Info about calories
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "Calories will be calculated automatically based on your activity, duration, and weight.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FitnessButton(
                text = "Add Workout",
                onClick = viewModel::addWorkout,
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
