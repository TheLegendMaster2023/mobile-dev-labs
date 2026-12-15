package com.example.finaltodo.data.repository

import com.example.finaltodo.data.local.TaskDao
import com.example.finaltodo.data.local.TaskEntity
import com.example.finaltodo.data.local.toDomain
import com.example.finaltodo.data.local.toEntity
import com.example.finaltodo.data.remote.ApiService
import com.example.finaltodo.data.remote.TaskDTO
import com.example.finaltodo.domain.model.Task
import com.example.finaltodo.domain.model.TaskPriority
import com.example.finaltodo.domain.repository.SyncResult
import com.example.finaltodo.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Реализация репозитория [TaskRepository] на уровне Data Layer.
 *
 * Объединяет локальную БД Room (единый источник истины) и удалённый REST API (Retrofit).
 *
 * @property taskDao DAO базы данных Room.
 * @property apiService Клиент Retrofit.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val apiService: ApiService
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTaskById(id: Int): Task? =
        taskDao.getById(id)?.toDomain()

    override suspend fun syncFromNetwork(force: Boolean): SyncResult {
        if (!force && taskDao.count() > 0) {
            return SyncResult.Success(0)
        }
        return try {
            val dtos = apiService.getTasks(start = 0, limit = 15)
            val now = System.currentTimeMillis()
            val priorities = TaskPriority.entries
            val entities = dtos.mapIndexed { idx, dto ->
                TaskEntity(
                    id = dto.id,
                    title = dto.title.replaceFirstChar { it.uppercase() },
                    description = "Задача синхронизирована с JSONPlaceholder API (Пользователь #${dto.userId}).",
                    priority = priorities[idx % priorities.size].name,
                    isCompleted = dto.completed,
                    isSynced = true,
                    createdAt = now - idx * 60_000L
                )
            }
            taskDao.upsertAll(entities)
            SyncResult.Success(entities.size)
        } catch (e: IOException) {
            SyncResult.Error("Нет доступа к сети. Показаны задачи из локальной БД Room.")
        } catch (e: Exception) {
            SyncResult.Error("Ошибка синхронизации: ${e.localizedMessage ?: "неизвестная ошибка"}")
        }
    }

    override suspend fun saveTask(task: Task): Boolean {
        val isNew = task.id == 0
        if (!isNew) {
            taskDao.upsert(task.toEntity())
            return task.isSynced
        }

        val generatedOfflineId = -(System.currentTimeMillis() % Int.MAX_VALUE).toInt().let {
            if (it == 0) 1 else it
        }

        return try {
            val response = apiService.createTask(
                TaskDTO(title = task.title, completed = task.isCompleted, userId = 1)
            )
            val newId = if (response.id > 0) response.id + (System.currentTimeMillis() % 10000).toInt() else -generatedOfflineId
            taskDao.upsert(
                task.copy(id = newId, isSynced = true, createdAt = System.currentTimeMillis()).toEntity()
            )
            true
        } catch (_: Exception) {
            taskDao.upsert(
                task.copy(id = generatedOfflineId, isSynced = false, createdAt = System.currentTimeMillis()).toEntity()
            )
            false
        }
    }

    override suspend fun toggleCompletion(task: Task) {
        taskDao.update(task.copy(isCompleted = !task.isCompleted).toEntity())
    }

    override suspend fun deleteTask(task: Task) {
        taskDao.delete(task.toEntity())
        if (task.id > 0) {
            runCatching { apiService.deleteTask(task.id) }
        }
    }
}
