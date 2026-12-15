package com.example.finaltodo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finaltodo.domain.model.Task
import com.example.finaltodo.domain.model.TaskPriority
import com.example.finaltodo.domain.repository.SyncResult
import com.example.finaltodo.domain.usecase.TaskUseCases
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Режимы фильтрации списка задач на главном экране.
 */
enum class TaskFilter(val label: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Выполненные"),
    HIGH_PRIORITY("Важные")
}

/**
 * Единое неизменяемое состояние интерфейса экрана списка задач.
 */
data class TaskUiState(
    val allTasks: List<Task> = emptyList(),
    val visibleTasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

/**
 * ViewModel итогового проекта (MVVM + Clean Architecture + StateFlow).
 *
 * Взаимодействует с доменным слоем исключительно через [TaskUseCases].
 * Переживает смену конфигурации (поворот экрана).
 *
 * @property useCases Набор сценариев использования доменного слоя.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
class TaskViewModel(
    private val useCases: TaskUseCases
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _infoMessage = MutableStateFlow<String?>(null)

    private val _allTasks = useCases.getTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * Комбинированный реактивный поток состояния экрана [TaskUiState].
     */
    val uiState: StateFlow<TaskUiState> = combine(
        _allTasks,
        _searchQuery,
        _selectedFilter,
        combine(_isLoading, _isRefreshing, _errorMessage, _infoMessage) { l, r, e, i ->
            StatusFlags(l, r, e, i)
        }
    ) { tasks, query, filter, flags ->
        val filtered = tasks.filter { task ->
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.ACTIVE -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
                TaskFilter.HIGH_PRIORITY -> task.priority == TaskPriority.HIGH
            }
            val matchesQuery = query.isBlank() ||
                    task.title.contains(query.trim(), ignoreCase = true) ||
                    task.description.contains(query.trim(), ignoreCase = true)
            matchesFilter && matchesQuery
        }
        TaskUiState(
            allTasks = tasks,
            visibleTasks = filtered,
            searchQuery = query,
            selectedFilter = filter,
            isLoading = flags.isLoading,
            isRefreshing = flags.isRefreshing,
            errorMessage = flags.error,
            infoMessage = flags.info
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskUiState(isLoading = true)
    )

    init {
        initialSync()
    }

    private fun initialSync() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val res = useCases.syncTasks(force = false)) {
                is SyncResult.Error -> _errorMessage.value = res.message
                is SyncResult.Success -> Unit
            }
            _isLoading.value = false
        }
    }

    /**
     * Принудительно обновить список задач из удалённого API.
     */
    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            when (val res = useCases.syncTasks(force = true)) {
                is SyncResult.Success -> _infoMessage.value = "Синхронизировано с API: ${res.syncedCount} задач"
                is SyncResult.Error -> _errorMessage.value = res.message
            }
            _isRefreshing.value = false
        }
    }

    /**
     * Создать новую или обновить существующую задачу.
     */
    fun saveTask(task: Task, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            runCatching { useCases.saveTask(task) }
                .onSuccess { synced ->
                    _infoMessage.value = if (task.id == 0) {
                        if (synced) "Задача создана и синхронизирована" else "Задача сохранена офлайн"
                    } else {
                        "Изменения сохранены"
                    }
                    onComplete()
                }
                .onFailure { err ->
                    _errorMessage.value = err.message ?: "Ошибка сохранения задачи"
                }
        }
    }

    /**
     * Переключить статус выполнения задачи.
     */
    fun toggleTask(task: Task) {
        viewModelScope.launch {
            useCases.toggleTask(task)
        }
    }

    /**
     * Удалить задачу.
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            useCases.deleteTask(task)
            _infoMessage.value = "Задача удалена"
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearInfo() {
        _infoMessage.value = null
    }

    private data class StatusFlags(
        val isLoading: Boolean,
        val isRefreshing: Boolean,
        val error: String?,
        val info: String?
    )
}

/**
 * Фабрика для внедрения [TaskUseCases] в [TaskViewModel].
 */
class TaskViewModelFactory(
    private val useCases: TaskUseCases
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(useCases) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
