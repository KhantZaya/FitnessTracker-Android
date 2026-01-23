package com.example.fitnesstracker.data.remote.api

import com.example.fitnesstracker.data.remote.dto.*
import retrofit2.http.*

/**
 * Retrofit API interface for the Fitness Tracker backend.
 */
interface FitnessApi {

    // Authentication
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("register.php")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    // Activities
    @GET("activities.php")
    suspend fun getActivities(): ApiListResponse<ActivityDto>

    // Workouts
    @POST("workouts/add.php")
    suspend fun addWorkout(@Body request: AddWorkoutRequest): ApiResponse<WorkoutDto>

    @GET("workouts/list.php")
    suspend fun getWorkouts(@Query("user_id") userId: Int): ApiListResponse<WorkoutDto>

    // Goals
    @POST("goals/add.php")
    suspend fun addGoal(@Body request: AddGoalRequest): ApiResponse<FitnessGoalDto>

    @GET("goals/list.php")
    suspend fun getGoals(@Query("user_id") userId: Int): ApiListResponse<FitnessGoalDto>
}
