package com.example.navigation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.navigation.navigation.NavGraph
import com.example.navigation.ui.theme.NavigationTheme

/**
 * Главная Activity приложения навигации.
 *
 * Демонстрирует отслеживание всех состояний жизненного цикла Activity
 * (onCreate, onStart, onResume, onPause, onStop, onDestroy) в Logcat
 * и инициализирует навигационный граф [NavGraph].
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "ActivityLifecycle"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Lifecycle: onCreate() — Activity создана, инициализация UI")

        setContent {
            NavigationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "Lifecycle: onStart() — Activity становится видимой для пользователя")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Lifecycle: onResume() — Activity получила фокус и готова к взаимодействию")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Lifecycle: onPause() — Activity теряет фокус (открыт диалог или переход)")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "Lifecycle: onStop() — Activity полностью скрыта другим экраном")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Lifecycle: onDestroy() — Activity уничтожается системой")
    }
}
