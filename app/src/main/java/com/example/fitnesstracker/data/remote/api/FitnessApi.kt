package com.example.fitnesstracker.data.remote.api

import com.example.fitnesstracker.data.remote.dto.*
import retrofit2.http.*

/**
 * Retrofit API interface for the Fitness Tracker backend.
 */
interface FitnessApi {

    // Authentication
    @POST("api/login.php")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/register.php")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    // Activities
    @GET("activities")
    suspend fun getActivities(): ApiListResponse<ActivityDto>

    // Workouts
    @POST("workouts/add")
    suspend fun addWorkout(@Body request: AddWorkoutRequest): ApiResponse<WorkoutDto>

    @GET("workouts/list")
    suspend fun getWorkouts(@Query("user_id") userId: Int): ApiListResponse<WorkoutDto>

    // Goals
    @POST("goals/add")
    suspend fun addGoal(@Body request: AddGoalRequest): ApiResponse<FitnessGoalDto>

    @GET("goals/list")
    suspend fun getGoals(@Query("user_id") userId: Int): ApiListResponse<FitnessGoalDto>
}
