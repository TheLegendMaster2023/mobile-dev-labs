package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity, представляющий задачу в локальной базе данных Room.
 *
 * @property id Уникальный идентификатор задачи (автогенерация).
 * @property title Название задачи.
 * @property category Категория задачи (например, "Учёба", "Работа", "Личное", "Покупки").
 * @property isCompleted Статус выполнения задачи.
 * @property createdAt Временная метка создания задачи (в миллисекундах).
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-08
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: String = "Учёба",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Доступные категории задач в приложении.
 */
object TaskCategories {
    const val ALL = "Все"
    val LIST = listOf("Учёба", "Работа", "Личное", "Покупки")
}

/**
 * Варианты сортировки списка задач.
 */
enum class TaskSortOrder(val label: String) {
    DATE_DESC("По дате (новые)"),
    TITLE_ASC("По алфавиту (А–Я)"),
    STATUS("Сначала активные")
}
