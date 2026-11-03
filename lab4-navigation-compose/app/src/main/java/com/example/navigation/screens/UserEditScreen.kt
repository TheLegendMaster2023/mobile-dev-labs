package com.example.navigation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.navigation.data.User

/**
 * Экран редактирования профиля пользователя (3-й экран навигационной цепочки).
 *
 * Позволяет изменить имя, возраст и город пользователя.
 * При сохранении вызывает callback [onUserSaved] и возвращается на предыдущий экран [NavController.popBackStack].
 *
 * @param userId Идентификатор редактируемого пользователя.
 * @param users Список пользователей.
 * @param onUserSaved Callback сохранения обновлённого объекта [User].
 * @param navController Навигационный контроллер.
 * @param modifier Модификатор оформления.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserEditScreen(
    userId: Int,
    users: List<User>,
    onUserSaved: (User) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val user = users.find { it.id == userId }

    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var ageText by remember(user) { mutableStateOf(user?.age?.toString() ?: "") }
    var city by remember(user) { mutableStateOf(user?.city ?: "") }
    var bio by remember(user) { mutableStateOf(user?.bio ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Отмена"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Имя и фамилия") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it.filter { char -> char.isDigit() } },
                label = { Text("Возраст") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Город") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("О себе") },
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (user != null) {
                        val updated = user.copy(
                            name = name.ifBlank { user.name },
                            age = ageText.toIntOrNull() ?: user.age,
                            city = city.ifBlank { user.city },
                            bio = bio.ifBlank { user.bio }
                        )
                        onUserSaved(updated)
                        navController.popBackStack()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить изменения")
            }
        }
    }
}
