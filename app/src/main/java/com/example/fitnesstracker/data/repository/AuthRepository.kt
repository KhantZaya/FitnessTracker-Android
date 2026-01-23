package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.util.Result
import com.example.fitnesstracker.data.remote.api.FitnessApi
import com.example.fitnesstracker.data.remote.dto.LoginRequest
import com.example.fitnesstracker.data.remote.dto.RegisterRequest
import com.example.fitnesstracker.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for authentication operations.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val api: FitnessApi
) {
    /**
     * Attempts to log in with the given credentials.
     */
    fun login(email: String, password: String): Flow<Result<User>> = flow {
        emit(Result.Loading)
        try {
            val response = api.login(LoginRequest(email, password))
            if (response.success && response.user != null && response.token != null) {
                emit(Result.Success(response.user.toDomain(response.token)))
            } else {
                emit(Result.Error(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }

    /**
     * Registers a new user.
     */
    fun register(
        name: String,
        email: String,
        password: String,
        weightKg: Double
    ): Flow<Result<User>> = flow {
        emit(Result.Loading)
        try {
            val response = api.register(RegisterRequest(name, email, password, weightKg))
            if (response.success && response.user != null && response.token != null) {
                emit(Result.Success(response.user.toDomain(response.token)))
            } else {
                emit(Result.Error(response.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Network error", e))
        }
    }
}
