package com.example.fitnesstracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitnesstracker.feature.auth.LoginScreen
import com.example.fitnesstracker.feature.auth.RegisterScreen
import com.example.fitnesstracker.feature.auth.WelcomeScreen
import com.example.fitnesstracker.feature.dashboard.DashboardScreen
import com.example.fitnesstracker.feature.goal.AddGoalScreen
import com.example.fitnesstracker.feature.goal.GoalListScreen
import com.example.fitnesstracker.feature.workout.AddWorkoutScreen
import com.example.fitnesstracker.feature.workout.WorkoutHistoryScreen

/**
 * Navigation routes for the app.
 */
object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val WORKOUT_HISTORY = "workout_history"
    const val ADD_WORKOUT = "add_workout"
    const val GOAL_LIST = "goal_list"
    const val ADD_GOAL = "add_goal"
}

/**
 * Main navigation graph for the Fitness Tracker app.
 */
@Composable
fun FitnessNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: String = Routes.WELCOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Welcome/Onboarding
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStartedClick = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                }
            )
        }

        // Authentication
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Dashboard
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onNavigateToWorkouts = {
                    navController.navigate(Routes.WORKOUT_HISTORY)
                },
                onNavigateToAddWorkout = {
                    navController.navigate(Routes.ADD_WORKOUT)
                },
                onNavigateToGoals = {
                    navController.navigate(Routes.GOAL_LIST)
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // Workouts
        composable(Routes.WORKOUT_HISTORY) {
            WorkoutHistoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddWorkout = {
                    navController.navigate(Routes.ADD_WORKOUT)
                }
            )
        }

        composable(Routes.ADD_WORKOUT) {
            AddWorkoutScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onWorkoutAdded = {
                    navController.popBackStack()
                }
            )
        }

        // Goals
        composable(Routes.GOAL_LIST) {
            GoalListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddGoal = {
                    navController.navigate(Routes.ADD_GOAL)
                }
            )
        }

        composable(Routes.ADD_GOAL) {
            AddGoalScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onGoalAdded = {
                    navController.popBackStack()
                }
            )
        }
    }
}
