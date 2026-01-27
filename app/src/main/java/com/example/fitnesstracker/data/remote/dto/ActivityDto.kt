package com.example.fitnesstracker.data.remote.dto

import com.example.fitnesstracker.domain.model.Activity
import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for Activity from API.
 */
data class ActivityDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("met_value") val metValue: Double,
    @SerializedName("requires_distance") val requiresDistance: Boolean
) {
    fun toDomain(): Activity = Activity(
        id = id,
        name = name,
        metValue = metValue,
        requiresDistance = requiresDistance
    )
}
