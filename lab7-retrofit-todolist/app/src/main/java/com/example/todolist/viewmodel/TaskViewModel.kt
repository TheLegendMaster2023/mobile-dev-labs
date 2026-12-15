package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.local.Task
import com.example.todolist.data.repository.NetworkResult
import com.example.todolist.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана списка задач с сетевой синхронизацией, пагинацией и кешированием Room.
 *
 * @property repository Репозиторий, объединяющий Room и Retrofit.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _infoMessage = MutableStateFlow<String?>(null)
    val infoMessage: StateFlow<String?> = _infoMessage.asStateFlow()

    private val _canLoadMore = MutableStateFlow(true)
    val canLoadMore: StateFlow<Boolean> = _canLoadMore.asStateFlow()

    private var currentOffset = 0

    init {
        // 1. Немедленная подписка на локальный кеш Room (реактивный Flow)
        viewModelScope.launch {
            repository.getAllTasks().collect { taskList ->
                _tasks.value = taskList
            }
        }

        // 2. Первичная загрузка данных из сети
        loadTasks()
    }

    /**
     * Загрузить начальную страницу задач (с учётом TTL кеша).
     */
    fun loadTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            when (val result = repository.fetchTasksFromNetwork(start = 0, limit = TaskRepository.PAGE_SIZE)) {
                is NetworkResult.Success -> {
                    if (!result.fromCache) {
                        currentOffset = result.data.size
                        _canLoadMore.value = result.data.size >= TaskRepository.PAGE_SIZE
                    }
                }
                is NetworkResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    /**
     * Принудительно обновить данные из сети (Pull-to-Refresh или кнопка «Обновить»).
     */
    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null

            when (
                val result = repository.fetchTasksFromNetwork(
                    start = 0,
                    limit = TaskRepository.PAGE_SIZE,
                    forceRefresh = true
                )
            ) {
                is NetworkResult.Success -> {
                    currentOffset = result.data.size
                    _canLoadMore.value = result.data.size >= TaskRepository.PAGE_SIZE
                    _infoMessage.value = "Задачи обновлены с сервера (${result.data.size})"
                }
                is NetworkResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isRefreshing.value = false
        }
    }

    /**
     * Загрузить следующую страницу задач (пагинация).
     */
    fun loadNextPage() {
        if (_isLoadingMore.value || !_canLoadMore.value) return

        viewModelScope.launch {
            _isLoadingMore.value = true
            when (
                val result = repository.fetchTasksFromNetwork(
                    start = currentOffset,
                    limit = TaskRepository.PAGE_SIZE,
                    forceRefresh = true
                )
            ) {
                is NetworkResult.Success -> {
                    currentOffset += result.data.size
                    _canLoadMore.value = result.data.size >= TaskRepository.PAGE_SIZE
                }
                is NetworkResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoadingMore.value = false
        }
    }

    /**
     * Добавить новую задачу с синхронизацией на сервер.
     *
     * @param title Название задачи.
     */
    fun addTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            val synced = repository.addTaskWithSync(trimmed)
            _infoMessage.value = if (synced) {
                "Задача добавлена и синхронизирована с сервером"
            } else {
                "Нет сети: задача сохранена локально (офлайн)"
            }
        }
    }

    /**
     * Удалить задачу.
     *
     * @param task Удаляемая задача.
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    /**
     * Переключить статус выполнения задачи.
     *
     * @param task Изменяемая задача.
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    /**
     * Очистить сообщение об ошибке после показа в Snackbar.
     */
    fun clearError() {
        _errorMessage.value = null
    }

    /**
     * Очистить информационное сообщение после показа в Snackbar.
     */
    fun clearInfo() {
        _infoMessage.value = null
    }
}

/**
 * Фабрика создания [TaskViewModel] с передачей [TaskRepository].
 */
class TaskViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
