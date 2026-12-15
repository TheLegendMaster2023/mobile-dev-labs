package com.example.todolist.data.repository

import com.example.todolist.data.local.Task
import com.example.todolist.data.local.TaskDao
import com.example.todolist.data.remote.ApiService
import com.example.todolist.data.remote.TaskDTO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Результат сетевой операции с явной обработкой успеха и ошибки.
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : NetworkResult<T>()
    data class Error(val message: String, val cause: Throwable? = null) : NetworkResult<Nothing>()
}

/**
 * Репозиторий задач, объединяющий локальный кеш (Room) и удалённый API (Retrofit).
 *
 * Реализует:
 * - Стратегию Single Source of Truth (UI всегда читает из Room Flow).
 * - Кеширование с истечением срока жизни (TTL = 5 минут).
 * - Повторные попытки при временных сетевых сбоях (RetryPolicy с экспоненциальной задержкой).
 * - Постраничную загрузку (пагинацию) и синхронизацию добавления/удаления с сервером.
 *
 * @property taskDao DAO локальной базы данных Room.
 * @property apiService Интерфейс сетевого API Retrofit.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
class TaskRepository(
    private val taskDao: TaskDao,
    private val apiService: ApiService
) {

    companion object {
        private val CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(5)
        private const val MAX_RETRIES = 3
        const val PAGE_SIZE = 20
    }

    private var lastFetchTimestamp: Long = 0L

    /**
     * Получить реактивный поток всех задач из локального кеша Room.
     */
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    /**
     * Проверить, истёк ли срок годности кеша (5 минут).
     */
    fun isCacheExpired(): Boolean {
        return System.currentTimeMillis() - lastFetchTimestamp > CACHE_TTL_MS
    }

    /**
     * Загрузить страницу задач из сети с политикой повторных попыток и сохранить в Room.
     *
     * @param start Смещение (номер первой задачи).
     * @param limit Количество загружаемых задач.
     * @param forceRefresh Принудительно игнорировать срок жизни кеша.
     * @return [NetworkResult] со списком загруженных задач или описанием ошибки.
     */
    suspend fun fetchTasksFromNetwork(
        start: Int = 0,
        limit: Int = PAGE_SIZE,
        forceRefresh: Boolean = false
    ): NetworkResult<List<Task>> {
        val cachedCount = taskDao.getCount()
        if (!forceRefresh && start == 0 && cachedCount > 0 && !isCacheExpired()) {
            return NetworkResult.Success(emptyList(), fromCache = true)
        }

        return try {
            val dtos = executeWithRetry {
                apiService.getTasks(start = start, limit = limit)
            }

            val baseTime = System.currentTimeMillis()
            val entities = dtos.mapIndexed { index, dto ->
                Task(
                    id = dto.id,
                    title = dto.title.replaceFirstChar { it.uppercase() },
                    isCompleted = dto.completed,
                    userId = dto.userId,
                    createdAt = baseTime - (start + index) * 1000L,
                    isSynced = true
                )
            }

            taskDao.insertAll(entities)
            if (start == 0) {
                lastFetchTimestamp = System.currentTimeMillis()
            }

            NetworkResult.Success(entities, fromCache = false)
        } catch (e: IOException) {
            NetworkResult.Error(
                message = "Нет подключения к интернету. Показаны сохранённые данные из кеша.",
                cause = e
            )
        } catch (e: Exception) {
            NetworkResult.Error(
                message = "Ошибка сервера: ${e.localizedMessage ?: "неизвестная ошибка"}",
                cause = e
            )
        }
    }

    /**
     * Добавить новую задачу с попыткой синхронизации с удалённым сервером.
     * При отсутствии сети задача сохраняется локально с флагом `isSynced = false`.
     *
     * @param title Название новой задачи.
     * @return true, если задача синхронизирована с сервером, false — если сохранена только локально.
     */
    suspend fun addTaskWithSync(title: String): Boolean {
        val localTempId = -(System.currentTimeMillis() % Int.MAX_VALUE).toInt().let {
            if (it == 0) 1 else it
        }

        return try {
            val response = apiService.createTask(
                TaskDTO(title = title, completed = false, userId = 1)
            )
            val syncedTask = Task(
                id = if (response.id > 0) response.id + (System.currentTimeMillis() % 10000).toInt() else -localTempId,
                title = title,
                isCompleted = false,
                userId = response.userId,
                createdAt = System.currentTimeMillis(),
                isSynced = true
            )
            taskDao.insert(syncedTask)
            true
        } catch (_: Exception) {
            // Офлайн-режим: сохраняем локально с временным отрицательным ID
            val offlineTask = Task(
                id = localTempId,
                title = title,
                isCompleted = false,
                userId = 1,
                createdAt = System.currentTimeMillis(),
                isSynced = false
            )
            taskDao.insert(offlineTask)
            false
        }
    }

    /**
     * Удалить задачу локально и отправить запрос удаления на сервер.
     *
     * @param task Удаляемая задача.
     */
    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
        if (task.id > 0) {
            runCatching { apiService.deleteTask(task.id) }
        }
    }

    /**
     * Переключить статус выполнения задачи в локальной базе.
     *
     * @param task Изменяемая задача.
     */
    suspend fun toggleTaskCompletion(task: Task) {
        taskDao.update(task.copy(isCompleted = !task.isCompleted))
    }

    /**
     * Политика повторных попыток (RetryPolicy) с экспоненциальной задержкой
     * для повышения отказоустойчивости сетевых вызовов.
     */
    private suspend fun <T> executeWithRetry(
        times: Int = MAX_RETRIES,
        initialDelayMs: Long = 500L,
        block: suspend () -> T
    ): T {
        var currentDelay = initialDelayMs
        repeat(times - 1) {
            try {
                return block()
            } catch (_: IOException) {
                delay(currentDelay)
                currentDelay *= 2
            }
        }
        return block()
    }
}
