package com.example.todolist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) для выполнения CRUD-операций над таблицей задач.
 *
 * Все операции модификации выполняются асинхронно (`suspend`),
 * а запросы выборки возвращают реактивный [Flow] для автоматического обновления UI.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-08
 */
@Dao
interface TaskDao {

    /**
     * Добавить новую задачу в базу данных.
     *
     * @param task Задача для вставки.
     * @return Идентификатор добавленной записи.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    /**
     * Обновить существующую задачу.
     *
     * @param task Обновлённый объект задачи.
     */
    @Update
    suspend fun update(task: Task)

    /**
     * Удалить задачу из базы данных.
     *
     * @param task Задача для удаления.
     */
    @Delete
    suspend fun delete(task: Task)

    /**
     * Получить все задачи в виде реактивного потока [Flow], отсортированные по дате создания.
     *
     * @return Поток списка всех задач.
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    /**
     * Получить задачи, отфильтрованные по статусу выполнения.
     *
     * @param isCompleted Статус выполнения задачи.
     * @return Поток отфильтрованных задач.
     */
    @Query("SELECT * FROM tasks WHERE isCompleted = :isCompleted ORDER BY createdAt DESC")
    fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>>

    /**
     * Поиск задач по подстроке в названии.
     *
     * @param query Поисковый запрос.
     * @return Поток найденных задач.
     */
    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchTasks(query: String): Flow<List<Task>>
}
