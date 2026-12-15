package com.example.finaltodo.domain.model

/**
 * Приоритет задачи в доменном слое.
 */
enum class TaskPriority(val label: String, val weight: Int) {
    LOW("Низкий", 1),
    MEDIUM("Средний", 2),
    HIGH("Высокий", 3);

    companion object {
        fun fromName(name: String): TaskPriority =
            entries.find { it.name == name } ?: MEDIUM
    }
}

/**
 * Чистая доменная модель задачи (Domain Layer, не зависит от Android/Room/Retrofit).
 *
 * @property id Уникальный идентификатор задачи.
 * @property title Заголовок задачи.
 * @property description Подробное описание задачи.
 * @property priority Приоритет выполнения [TaskPriority].
 * @property isCompleted Флаг выполнения задачи.
 * @property isSynced Флаг синхронизации с удалённым сервером.
 * @property createdAt Временная метка создания.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
data class Task(
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val isSynced: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
