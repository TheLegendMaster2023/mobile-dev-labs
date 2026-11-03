package com.example.counter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.counter.data.CounterState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel для управления состоянием счётчика в паттерне MVVM.
 *
 * Инкапсулирует бизнес-логику подсчёта, проверку границ диапазона, управление историей
 * и асинхронную загрузку данных. Состояние переживает поворот экрана (смену конфигурации).
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
class CounterViewModel : ViewModel() {

    // Приватный изменяемый поток (Backing Property)
    private val _state = MutableStateFlow(CounterState())

    // Публичный неизменяемый поток для подписки во View
    val state: StateFlow<CounterState> = _state.asStateFlow()

    init {
        // Загрузка начального значения при создании ViewModel
        loadInitialValue()
    }

    /**
     * Увеличивает счётчик на текущее значение [CounterState.step].
     * Если новое значение превысит [CounterState.maxValue], значение ограничивается максимумом.
     */
    fun increment() {
        _state.update { current ->
            val nextValue = (current.count + current.step).coerceAtMost(current.maxValue)
            if (nextValue != current.count) {
                current.copy(
                    count = nextValue,
                    history = (current.history + current.count).takeLast(10)
                )
            } else {
                current
            }
        }
    }

    /**
     * Уменьшает счётчик на текущее значение [CounterState.step].
     * Если новое значение меньше [CounterState.minValue], значение ограничивается минимумом.
     */
    fun decrement() {
        _state.update { current ->
            val nextValue = (current.count - current.step).coerceAtLeast(current.minValue)
            if (nextValue != current.count) {
                current.copy(
                    count = nextValue,
                    history = (current.history + current.count).takeLast(10)
                )
            } else {
                current
            }
        }
    }

    /**
     * Сбрасывает текущее значение счётчика к 0 и очищает историю изменений.
     */
    fun reset() {
        _state.update { current ->
            current.copy(
                count = 0,
                history = emptyList()
            )
        }
    }

    /**
     * Устанавливает величину шага изменения счётчика.
     *
     * @param newStep Новое значение шага (1, 5, 10, 25).
     */
    fun setStep(newStep: Int) {
        _state.update { it.copy(step = newStep) }
    }

    /**
     * Асинхронно имитирует загрузку начального значения (например, из БД или сети).
     * Выполняется в области корутин [viewModelScope].
     */
    fun loadInitialValue() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(800L) // имитация сетевой задержки
            _state.update {
                it.copy(
                    count = 42,
                    history = listOf(0, 10, 25),
                    isLoading = false
                )
            }
        }
    }
}
