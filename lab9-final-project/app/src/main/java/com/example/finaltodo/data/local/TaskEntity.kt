package com.example.finaltodo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.finaltodo.domain.model.Task
import com.example.finaltodo.domain.model.TaskPriority

/**
 * Room Entity для хранения задач в локальной базе данных SQLite.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
@Entity(tableName = "final_tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val title: String,
    val description: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val isCompleted: Boolean = false,
    val isSynced: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    priority = TaskPriority.fromName(priority),
    isCompleted = isCompleted,
    isSynced = isSynced,
    createdAt = createdAt
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    priority = priority.name,
    isCompleted = isCompleted,
    isSynced = isSynced,
    createdAt = createdAt
)
