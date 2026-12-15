package com.example.finaltodo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finaltodo.data.local.AppDatabase
import com.example.finaltodo.data.remote.RetrofitClient
import com.example.finaltodo.data.repository.TaskRepositoryImpl
import com.example.finaltodo.domain.usecase.TaskUseCases
import com.example.finaltodo.presentation.navigation.FinalNavGraph
import com.example.finaltodo.presentation.theme.FinalToDoTheme
import com.example.finaltodo.presentation.viewmodel.TaskViewModel
import com.example.finaltodo.presentation.viewmodel.TaskViewModelFactory

/**
 * Главная Activity итогового курсового проекта «Список задач» (ЛР №9).
 *
 * Выполняет ручное внедрение зависимостей (Composition Root):
 * Room + Retrofit → RepositoryImpl → Domain UseCases → TaskViewModel → Navigation Compose UI.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(applicationContext)
        val repository = TaskRepositoryImpl(
            taskDao = database.taskDao(),
            apiService = RetrofitClient.apiService
        )
        val useCases = TaskUseCases.create(repository)

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            FinalToDoTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: TaskViewModel = viewModel(
                        factory = TaskViewModelFactory(useCases)
                    )
                    FinalNavGraph(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        }
    }
}
