package com.example.fitnesstracker.domain.model

/**
 * Represents an authenticated user.
 */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val weightKg: Double,
    val token: String
)
