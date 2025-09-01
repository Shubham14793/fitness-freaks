package com.example.fitnessfreaks.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitnessfreaks.ui.screens.*
import com.example.fitnessfreaks.ui.viewmodel.*

@Composable
fun FitnessNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    fitnessPathViewModel: FitnessPathViewModel,
    workoutViewModel: WorkoutViewModel,
    timelineViewModel: TimelineViewModel,
    adminViewModel: AdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val currentAdmin by adminViewModel.currentAdmin.collectAsState()

    NavHost(
        navController = navController,
        startDestination = when {
            currentAdmin != null -> Screen.AdminDashboard.route
            currentUser != null -> Screen.Home.route
            else -> Screen.Welcome.route
        },
        modifier = modifier
    ) {
        // Authentication screens
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToAdminLogin = { navController.navigate(Screen.AdminLogin.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminLogin.route) {
            AdminLoginScreen(
                adminViewModel = adminViewModel,
                onNavigateToAdminDashboard = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.AdminLogin.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Main app screens
        composable(Screen.Home.route) {
            HomeScreen(
                currentUser = currentUser,
                onNavigateToFitnessPath = { navController.navigate(Screen.FitnessPath.route) },
                onNavigateToWorkout = { navController.navigate(Screen.Workout.route) },
                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.FitnessPath.route) {
            FitnessPathScreen(
                fitnessPathViewModel = fitnessPathViewModel,
                currentUser = currentUser,
                onNavigateToWorkout = { navController.navigate(Screen.Workout.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Workout.route) {
            WorkoutScreen(
                workoutViewModel = workoutViewModel,
                currentUser = currentUser,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Timeline.route) {
            TimelineScreen(
                timelineViewModel = timelineViewModel,
                currentUser = currentUser,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                currentUser = currentUser,
                fitnessPathViewModel = fitnessPathViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Profile.route) { inclusive = true }
                    }
                }
            )
        }

        // Admin screens
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                adminViewModel = adminViewModel,
                onNavigateToContentManagement = { navController.navigate(Screen.ContentManagement.route) },
                onNavigateToExerciseManagement = { navController.navigate(Screen.ExerciseManagement.route) },
                onNavigateToPackageManagement = { navController.navigate(Screen.PackageManagement.route) },
                onLogout = {
                    adminViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.AdminDashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ContentManagement.route) {
            ContentManagementScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ExerciseManagement.route) {
            ExerciseManagementScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PackageManagement.route) {
            PackageManagementScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Register : Screen("register")
    object Login : Screen("login")
    object AdminLogin : Screen("admin_login")
    object Home : Screen("home")
    object FitnessPath : Screen("fitness_path")
    object Workout : Screen("workout")
    object Timeline : Screen("timeline")
    object Profile : Screen("profile")
    object AdminDashboard : Screen("admin_dashboard")
    object ContentManagement : Screen("content_management")
    object ExerciseManagement : Screen("exercise_management")
    object PackageManagement : Screen("package_management")
}
