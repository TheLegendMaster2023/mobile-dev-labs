package com.example.navigation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.navigation.data.User
import com.example.navigation.data.getSampleUsers
import com.example.navigation.screens.UserDetailScreen
import com.example.navigation.screens.UserEditScreen
import com.example.navigation.screens.UserListScreen

/**
 * Главный навигационный граф приложения (NavGraph).
 *
 * Управляет переходами между экранами:
 * - `user_list`: Список всех пользователей.
 * - `user_detail/{userId}`: Детальная информация с передачей аргумента ID.
 * - `user_edit/{userId}`: Редактирование профиля с сохранением изменений.
 *
 * Настроены плавные горизонтальные анимации перехода [fadeIn], [fadeOut], [slideInHorizontally].
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()

    // Центральное состояние списка пользователей
    var userList by remember { mutableStateOf(getSampleUsers()) }

    NavHost(
        navController = navController,
        startDestination = "user_list",
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(350)) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(350)) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(350)) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(350)) + fadeOut() }
    ) {
        // Экран 1: Список пользователей
        composable(route = "user_list") {
            UserListScreen(
                navController = navController,
                users = userList
            )
        }

        // Экран 2: Детальный экран пользователя
        composable(
            route = "user_detail/{userId}",
            arguments = listOf(
                navArgument("userId") {
                    type = NavType.IntType
                    defaultValue = 1
                }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 1
            UserDetailScreen(
                userId = userId,
                users = userList,
                navController = navController
            )
        }

        // Экран 3: Редактирование профиля (Дополнительное задание)
        composable(
            route = "user_edit/{userId}",
            arguments = listOf(
                navArgument("userId") {
                    type = NavType.IntType
                    defaultValue = 1
                }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 1
            UserEditScreen(
                userId = userId,
                users = userList,
                onUserSaved = { updatedUser ->
                    userList = userList.map { if (it.id == updatedUser.id) updatedUser else it }
                },
                navController = navController
            )
        }
    }
}
