package com.example.finaltodo.domain.repository

import com.example.finaltodo.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Результат операции синхронизации с сетью в доменном слое.
 */
sealed class SyncResult {
    data class Success(val syncedCount: Int) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

/**
 * Контракт репозитория задач (принцип инверсии зависимостей Clean Architecture).
 *
 * Слой Domain зависит только от этого интерфейса, не зная о деталях Room или Retrofit.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Int): Task?
    suspend fun syncFromNetwork(force: Boolean = false): SyncResult
    suspend fun saveTask(task: Task): Boolean
    suspend fun toggleCompletion(task: Task)
    suspend fun deleteTask(task: Task)
}
