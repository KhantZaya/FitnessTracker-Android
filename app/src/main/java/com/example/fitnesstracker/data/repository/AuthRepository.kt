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
            
            // Check if login was successful and user data is returned
            if (response.success && response.user != null) {
                // Create user domain object with empty token since API doesn't return one
                val user = User(
                    id = response.user.id,
                    name = response.user.name,
                    email = response.user.email,
                    weightKg = response.user.weightKg,
                    token = "" // API doesn't return token
                )
                emit(Result.Success(user))
            } else {
                emit(Result.Error("Login failed"))
            }
        } catch (e: Exception) {
            // Log the exception for debugging
            android.util.Log.e("AuthRepository", "Login error", e)
            
            // Check if it's a HTTP exception and handle accordingly
            if (e is retrofit2.HttpException) {
                val code = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                emit(Result.Error("HTTP Error $code: $errorBody"))
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
        }
    }

    /**
     * Registers a new user.
     * Note: After successful registration, user needs to login separately.
     */
    fun register(
        name: String,
        email: String,
        password: String,
        weightKg: Double
    ): Flow<Result<Int>> = flow { // Return user ID instead of User object
        emit(Result.Loading)
        try {
            val response = api.register(RegisterRequest(name, email, password, weightKg))
            
            // Check if registration was successful
            if (response.success && response.userId != null) {
                emit(Result.Success(response.userId))
            } else {
                emit(Result.Error("Registration failed"))
            }
        } catch (e: Exception) {
            // Log the exception for debugging
            android.util.Log.e("AuthRepository", "Registration error", e)
            
            // Check if it's a HTTP exception and handle accordingly
            if (e is retrofit2.HttpException) {
                val code = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                emit(Result.Error("HTTP Error $code: $errorBody"))
            } else {
                emit(Result.Error(e.message ?: "Network error", e))
            }
        }
    }
}
