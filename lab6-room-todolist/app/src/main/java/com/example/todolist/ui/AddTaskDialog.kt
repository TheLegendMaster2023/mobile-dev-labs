package com.example.todolist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todolist.data.Task
import com.example.todolist.data.TaskCategories

/**
 * Универсальное диалоговое окно для добавления новой или редактирования существующей задачи.
 *
 * @param existingTask Редактируемая задача (или `null` для создания новой).
 * @param onDismiss Обработчик закрытия диалога без сохранения.
 * @param onConfirm Обработчик подтверждения с параметрами `(title, category)`.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-08
 */
@Composable
fun AddTaskDialog(
    existingTask: Task? = null,
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String) -> Unit
) {
    var title by remember(existingTask) { mutableStateOf(existingTask?.title ?: "") }
    var selectedCategory by remember(existingTask) {
        mutableStateOf(existingTask?.category ?: TaskCategories.LIST.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (existingTask == null) "Новая задача" else "Редактировать задачу")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    placeholder = { Text("Например, сдать ЛР №6") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Категория:",
                    style = MaterialTheme.typography.labelLarge
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TaskCategories.LIST) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), selectedCategory)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text(text = if (existingTask == null) "Добавить" else "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
