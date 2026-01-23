package com.example.fitnesstracker.data.remote.dto

import com.example.fitnesstracker.domain.model.User
import com.google.gson.annotations.SerializedName

/**
 * Request body for login.
 */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Request body for registration.
 */
data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("weight_kg") val weightKg: Double
)

/**
 * Response from login/register endpoints.
 */
data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("user") val user: UserDto?,
    @SerializedName("token") val token: String?
)

/**
 * Data Transfer Object for User from API.
 */
data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("weight_kg") val weightKg: Double
) {
    fun toDomain(token: String): User = User(
        id = id,
        name = name,
        email = email,
        weightKg = weightKg,
        token = token
    )
}
