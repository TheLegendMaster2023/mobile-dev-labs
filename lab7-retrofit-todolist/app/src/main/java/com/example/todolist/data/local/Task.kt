package com.example.todolist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity, представляющий задачу в локальной базе данных Room с поддержкой синхронизации.
 *
 * @property id Уникальный идентификатор задачи (положительный для API, отрицательный для локальных офлайн-задач).
 * @property title Название задачи.
 * @property isCompleted Статус выполнения задачи.
 * @property userId Идентификатор пользователя из удалённого API.
 * @property createdAt Временная метка добавления записи в кеш.
 * @property isSynced Флаг синхронизации с удалённым сервером.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val title: String,
    val isCompleted: Boolean = false,
    val userId: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
)
