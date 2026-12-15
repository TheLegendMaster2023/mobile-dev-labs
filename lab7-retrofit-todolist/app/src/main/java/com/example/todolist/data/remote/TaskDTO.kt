package com.example.todolist.data.remote

/**
 * DTO (Data Transfer Object) для десериализации JSON-объектов из API JSONPlaceholder.
 *
 * @property id Уникальный идентификатор задачи на сервере.
 * @property userId Идентификатор владельца задачи.
 * @property title Текст задачи.
 * @property completed Статус выполнения на сервере.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
data class TaskDTO(
    val id: Int = 0,
    val userId: Int = 1,
    val title: String,
    val completed: Boolean = false
)
