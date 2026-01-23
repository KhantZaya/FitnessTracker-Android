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

    // Workouts
    @POST("api/workouts/add.php")
    suspend fun addWorkout(@Body request: AddWorkoutRequest): WorkoutResponse

    @GET("api/workouts/list.php")
    suspend fun getWorkouts(@Query("user_id") userId: Int): List<WorkoutDto>

    // Goals
    @POST("api/goals/add.php")
    suspend fun addGoal(@Body request: AddGoalRequest): GoalResponse

    @GET("api/goals/list.php")
    suspend fun getGoals(@Query("user_id") userId: Int): List<FitnessGoalDto>
}
