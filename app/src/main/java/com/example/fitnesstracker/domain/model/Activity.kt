package com.example.fitnesstracker.domain.model

/**
 * Represents a fitness activity type (e.g., Running, Cycling, Weightlifting).
 * Contains MET value used by backend to calculate calories.
 */
data class Activity(
    val id: Int,
    val name: String,
    val metValue: Double,
    val requiresDistance: Boolean
)
