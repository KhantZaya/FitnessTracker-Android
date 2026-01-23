package com.example.fitnesstracker.feature.auth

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate on success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onRegisterSuccess()
            viewModel.resetState()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Create Account") },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FitnessTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                label = "Full Name",
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            FitnessTextField(
                value = uiState.registerEmail,
                onValueChange = viewModel::updateRegisterEmail,
                label = "Email",
                keyboardType = KeyboardType.Email,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            FitnessTextField(
                value = uiState.registerPassword,
                onValueChange = viewModel::updateRegisterPassword,
                label = "Password",
                isPassword = true,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            FitnessTextField(
                value = uiState.weightKg,
                onValueChange = viewModel::updateWeight,
                label = "Weight (kg)",
                keyboardType = KeyboardType.Decimal,
                enabled = !uiState.isLoading
            )

            // Error message
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            FitnessButton(
                text = "Register",
                onClick = viewModel::register,
                isLoading = uiState.isLoading
            )
        }
    }
}
