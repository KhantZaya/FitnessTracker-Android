package com.example.fitnesstracker.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Generic API response wrapper for list endpoints.
 */
data class ApiListResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<T>?
)

/**
 * Generic API response wrapper for single item endpoints.
 */
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T?
)
