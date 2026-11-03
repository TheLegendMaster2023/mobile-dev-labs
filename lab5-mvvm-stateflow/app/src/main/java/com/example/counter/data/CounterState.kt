package com.example.counter.data

/**
 * Неизменяемое состояние экрана счётчика в архитектуре MVVM.
 *
 * @property count Текущее числовое значение счётчика.
 * @property step Шаг изменения счётчика (например, 1, 5, 10, 25).
 * @property maxValue Максимально допустимое верхнее значение счёта (по умолчанию 100).
 * @property minValue Минимально допустимое нижнее значение счёта (по умолчанию 0).
 * @property history Список предыдущих числовых значений счётчика (история изменений).
 * @property isLoading Флаг выполнения асинхронной загрузки данных.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
data class CounterState(
    val count: Int = 0,
    val step: Int = 1,
    val maxValue: Int = 100,
    val minValue: Int = 0,
    val history: List<Int> = emptyList(),
    val isLoading: Boolean = false
)
