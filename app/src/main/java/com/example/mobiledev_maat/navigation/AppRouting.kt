package com.example.mobiledev_maat.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobiledev_maat.models.IronGridFactory
import com.example.mobiledev_maat.repository.AuthRepository
import com.example.mobiledev_maat.repository.WorkoutRepository
import com.example.mobiledev_maat.viewmodel.AuthViewModel
import com.example.mobiledev_maat.viewmodel.DayLogViewModel
import com.example.mobiledev_maat.screen.*

@Composable
fun AppRouting() {
    val navController = rememberNavController()

    val dayLogRepository = WorkoutRepository()
    val authRepo = AuthRepository()
    val factory = IronGridFactory(dayLogRepository, authRepo)

    val dayLogViewModel: DayLogViewModel = viewModel(factory = factory)
    val authViewModel: AuthViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable(route = "splash") {
            SplashScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = "welcome") {
            WelcomeScreen(
                onStart = {
                    navController.navigate("login") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        composable(route = "login") {
            LoginScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = "register") {
            RegistrationScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = "grid") {
            GridScreen(
                viewModel = dayLogViewModel,
                onDayClick = { date -> navController.navigate("log/$date") },
                onRecoveryClick = { navController.navigate("recovery") },
                onHistoryClick = { navController.navigate("history") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("grid") { inclusive = true }
                    }
                }
            )
        }

        composable(route = "history") {
            HistoryScreen(
                viewModel = dayLogViewModel,
                onBack = { navController.popBackStack() },
                onWorkoutClick = { date -> navController.navigate("log/$date") }
            )
        }

        composable(route = "recovery") {
            RecoveryScreen(
                viewModel = dayLogViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "log/{date}",
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: return@composable
            LogScreen(
                viewModel = dayLogViewModel,
                date = date,
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}