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
) : BaseRepository() {
    /**
     * Attempts to log in with the given credentials.
     */
    fun login(email: String, password: String): Flow<Result<User>> = 
        handleApiCall("AuthRepository") {
            val response = api.login(LoginRequest(email, password))
            
            // Check if login was successful and user data is returned
            if (response.success && response.user != null) {
                // Create user domain object with empty token since API doesn't return one
                User(
                    id = response.user.id,
                    name = response.user.name,
                    email = response.user.email,
                    weightKg = response.user.weightKg,
                    token = "" // API doesn't return token
                )
            } else {
                throw Exception("Login failed")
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
    ): Flow<Result<Int>> = handleApiCall("AuthRepository") {
        val response = api.register(RegisterRequest(name, email, password, weightKg))
        
        // Check if registration was successful
        if (response.success && response.userId != null) {
            response.userId
        } else {
            throw Exception("Registration failed")
        }
    }
}
