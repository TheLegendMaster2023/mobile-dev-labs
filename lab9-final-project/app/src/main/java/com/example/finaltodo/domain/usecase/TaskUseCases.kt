package com.example.finaltodo.domain.usecase

import com.example.finaltodo.domain.model.Task
import com.example.finaltodo.domain.repository.SyncResult
import com.example.finaltodo.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/**
 * Набор сценариев использования (Use Cases) доменного слоя Clean Architecture.
 *
 * Инкапсулирует бизнес-правила приложения и изолирует ViewModel от прямого доступа к источникам данных.
 *
 * @property getTasks Получение реактивного потока задач.
 * @property getTaskById Получение одной задачи по ID.
 * @property syncTasks Синхронизация задач с удалённым API.
 * @property saveTask Валидация и сохранение/обновление задачи.
 * @property toggleTask Переключение статуса выполнения задачи.
 * @property deleteTask Удаление задачи.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
data class TaskUseCases(
    val getTasks: GetTasksUseCase,
    val getTaskById: GetTaskByIdUseCase,
    val syncTasks: SyncTasksUseCase,
    val saveTask: SaveTaskUseCase,
    val toggleTask: ToggleTaskUseCase,
    val deleteTask: DeleteTaskUseCase
) {
    companion object {
        fun create(repository: TaskRepository): TaskUseCases = TaskUseCases(
            getTasks = GetTasksUseCase(repository),
            getTaskById = GetTaskByIdUseCase(repository),
            syncTasks = SyncTasksUseCase(repository),
            saveTask = SaveTaskUseCase(repository),
            toggleTask = ToggleTaskUseCase(repository),
            deleteTask = DeleteTaskUseCase(repository)
        )
    }
}

class GetTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repository.observeTasks()
}

class GetTaskByIdUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: Int): Task? = repository.getTaskById(id)
}

class SyncTasksUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(force: Boolean = false): SyncResult =
        repository.syncFromNetwork(force)
}

class SaveTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task): Boolean {
        val cleanTitle = task.title.trim()
        require(cleanTitle.isNotEmpty()) { "Название задачи не может быть пустым" }
        return repository.saveTask(task.copy(title = cleanTitle, description = task.description.trim()))
    }
}

class ToggleTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.toggleCompletion(task)
}

class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.deleteTask(task)
}
