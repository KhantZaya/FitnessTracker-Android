package com.example.fitnesstracker.feature.goal

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.core.ui.components.FitnessButton
import com.example.fitnesstracker.core.ui.components.FitnessTextField
import com.example.fitnesstracker.domain.model.GoalType
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalScreen(
    modifier: Modifier = Modifier,
    viewModel: GoalViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onGoalAdded: () -> Unit
) {
    val uiState by viewModel.addState.collectAsStateWithLifecycle()
    var goalTypeDropdownExpanded by remember { mutableStateOf(false) }
    var activityDropdownExpanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")

    // Navigate on success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onGoalAdded()
            viewModel.resetAddState()
        }
    }

    // Date pickers
    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.startDate.toEpochDay() * 86400000
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.updateStartDate(
                            java.time.Instant.ofEpochMilli(millis)
                                .atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate()
                        )
                    }
                    showStartDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.endDate.toEpochDay() * 86400000
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.updateEndDate(
                            java.time.Instant.ofEpochMilli(millis)
                                .atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate()
                        )
                    }
                    showEndDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Add Goal") },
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

            // Goal Type Selector
            Text(
                text = "Goal Type",
                style = MaterialTheme.typography.labelLarge
            )

            ExposedDropdownMenuBox(
                expanded = goalTypeDropdownExpanded,
                onExpandedChange = { goalTypeDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.selectedGoalType?.name?.replace("_", " ") ?: "Select Goal Type",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalTypeDropdownExpanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = goalTypeDropdownExpanded,
                    onDismissRequest = { goalTypeDropdownExpanded = false }
                ) {
                    GoalType.entries.forEach { goalType ->
                        DropdownMenuItem(
                            text = { Text(goalType.name.replace("_", " ")) },
                            onClick = {
                                viewModel.selectGoalType(goalType)
                                goalTypeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Activity Selector (Optional)
            Text(
                text = "Activity (Optional)",
                style = MaterialTheme.typography.labelLarge
            )

            ExposedDropdownMenuBox(
                expanded = activityDropdownExpanded,
                onExpandedChange = { activityDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.selectedActivity?.name ?: "Any Activity",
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
                    DropdownMenuItem(
                        text = { Text("Any Activity") },
                        onClick = {
                            viewModel.selectActivity(null)
                            activityDropdownExpanded = false
                        }
                    )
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

            // Target Value
            FitnessTextField(
                value = uiState.targetValue,
                onValueChange = viewModel::updateTargetValue,
                label = getTargetLabel(uiState.selectedGoalType),
                keyboardType = KeyboardType.Decimal,
                enabled = !uiState.isLoading
            )

            // Date Range
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Start Date",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showStartDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(uiState.startDate.format(dateFormatter))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "End Date",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showEndDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(uiState.endDate.format(dateFormatter))
                    }
                }
            }

            // Error message
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            FitnessButton(
                text = "Create Goal",
                onClick = viewModel::addGoal,
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun getTargetLabel(goalType: GoalType?): String {
    return when (goalType) {
        GoalType.DISTANCE -> "Target Distance (km)"
        GoalType.DURATION -> "Target Duration (minutes)"
        GoalType.WORKOUT_COUNT -> "Target Workout Count"
        null -> "Target Value"
    }
}
