package com.example.todolist.data

import kotlinx.coroutines.flow.Flow

/**
 * Репозиторий для управления данными задач.
 *
 * Инкапсулирует источник данных (Room DAO), предоставляя чистый API для слоя ViewModel.
 *
 * @property taskDao Интерфейс доступа к таблице задач.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-08
 */
class TaskRepository(
    private val taskDao: TaskDao
) {

    /**
     * Получить реактивный поток всех задач.
     */
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    /**
     * Получить задачи по статусу выполнения.
     *
     * @param isCompleted true — выполненные, false — активные.
     */
    fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>> =
        taskDao.getTasksByStatus(isCompleted)

    /**
     * Добавить новую задачу в базу данных.
     *
     * @param task Новая задача.
     */
    suspend fun insertTask(task: Task) {
        taskDao.insert(task)
    }

    /**
     * Обновить существующую задачу.
     *
     * @param task Изменённая задача.
     */
    suspend fun updateTask(task: Task) {
        taskDao.update(task)
    }

    /**
     * Удалить задачу из базы данных.
     *
     * @param task Удаляемая задача.
     */
    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
    }

    /**
     * Переключить статус выполнения задачи на противоположный.
     *
     * @param task Задача, статус которой нужно переключить.
     */
    suspend fun toggleTaskCompletion(task: Task) {
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        updateTask(updatedTask)
    }
}
