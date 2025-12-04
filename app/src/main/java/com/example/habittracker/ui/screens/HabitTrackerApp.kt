package com.example.habittracker.ui.screens

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habittracker.ui.screens.data.HabitViewModel


@Composable
fun HabitTrackerApp() {
    val navController = rememberNavController()
    val viewModel: HabitViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onGetStarted = { navController.navigate("habits") }
            )
        }

        composable("habits") {
            HabitsScreen(
                onAddHabit = { navController.navigate("add_habit") },
                onHabitClick = { habitId ->
                    navController.navigate("habit_detail/$habitId")
                },
                onViewStats = { navController.navigate("stats") },
                viewModel = viewModel
            )
        }

        composable("add_habit") {
            AddHabitScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = "edit_habit/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
            AddHabitScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel,
                habitId = habitId
            )
        }

        composable(
            route = "habit_detail/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
            HabitDetailScreen(
                habitId = habitId,
                onNavigateBack = { navController.popBackStack() },
                onEditHabit = { navController.navigate("edit_habit/$it") },
                viewModel = viewModel
            )
        }

        composable("stats") {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}
