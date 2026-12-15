package com.example.finaltodo.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finaltodo.presentation.screens.StatsScreen
import com.example.finaltodo.presentation.screens.TaskDetailScreen
import com.example.finaltodo.presentation.screens.TaskListScreen
import com.example.finaltodo.presentation.viewmodel.TaskViewModel

/**
 * Навигационный граф итогового проекта (3 экрана: список, детали/редактирование, статистика).
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
@Composable
fun FinalNavGraph(
    viewModel: TaskViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "task_list",
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable("task_list") {
            TaskListScreen(
                viewModel = viewModel,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onTaskClick = { id -> navController.navigate("task_detail/$id") },
                onAddTaskClick = { navController.navigate("task_detail/0") },
                onStatsClick = { navController.navigate("stats") }
            )
        }

        composable(
            route = "task_detail/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { entry ->
            val taskId = entry.arguments?.getInt("taskId") ?: 0
            TaskDetailScreen(
                taskId = taskId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("stats") {
            StatsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
