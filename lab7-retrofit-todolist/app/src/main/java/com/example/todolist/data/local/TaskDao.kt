package com.example.todolist.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) для кеширования и управления задачами в локальной БД Room.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
@Dao
interface TaskDao {

    /**
     * Вставить или заменить одну задачу.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    /**
     * Пакетная вставка списка задач из сети в локальный кеш.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<Task>)

    /**
     * Обновить задачу.
     */
    @Update
    suspend fun update(task: Task)

    /**
     * Удалить задачу.
     */
    @Delete
    suspend fun delete(task: Task)

    /**
     * Очистить всю таблицу задач.
     */
    @Query("DELETE FROM tasks")
    suspend fun deleteAll()

    /**
     * Получить количество закешированных задач.
     */
    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getCount(): Int

    /**
     * Получить реактивный поток всех задач.
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC, id ASC")
    fun getAllTasks(): Flow<List<Task>>

    /**
     * Получить задачи по статусу выполнения.
     */
    @Query("SELECT * FROM tasks WHERE isCompleted = :isCompleted ORDER BY id ASC")
    fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>>
}
