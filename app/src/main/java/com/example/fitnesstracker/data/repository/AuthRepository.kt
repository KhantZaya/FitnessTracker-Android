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
            
            // If we get a response with user and token, consider it successful
            // even if the success flag might be false
            if (response.user != null && response.token != null) {
                emit(Result.Success(response.user.toDomain(response.token)))
            } else {
                emit(Result.Error(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            // Log the exception for debugging
            android.util.Log.e("AuthRepository", "Login error", e)
            
            // Check if it's a HTTP exception and handle accordingly
            if (e is retrofit2.HttpException) {
                val code = e.code()
                if (code == 401) {
                    // For 401 responses, extract any message from the error body
                    val errorBody = e.response()?.errorBody()?.string()
                    emit(Result.Error("Authentication failed: $errorBody"))
                } else {
                    emit(Result.Error("HTTP Error $code: ${e.message()}"))
                }
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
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
            
            // If we get a response with user and token, consider it successful
            // even if the success flag might be false
            if (response.user != null && response.token != null) {
                emit(Result.Success(response.user.toDomain(response.token)))
            } else {
                emit(Result.Error(response.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            // Log the exception for debugging
            android.util.Log.e("AuthRepository", "Registration error", e)
            
            // Check if it's a HTTP exception and handle accordingly
            if (e is retrofit2.HttpException) {
                val code = e.code()
                if (code == 401) {
                    // For 401 responses, the user might have been created but auth failed
                    // Try to extract any message from the error body
                    val errorBody = e.response()?.errorBody()?.string()
                    emit(Result.Error("Authentication error: $errorBody"))
                } else {
                    emit(Result.Error("HTTP Error $code: ${e.message()}"))
                }
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
        }
    }
}
