package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.Task
import com.example.todolist.data.TaskCategories
import com.example.todolist.data.TaskRepository
import com.example.todolist.data.TaskSortOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана списка задач с использованием Room и реактивных потоков StateFlow.
 *
 * Реализует подписку на базу данных, фильтрацию по категориям, поиск по названию
 * и динамическую сортировку списка задач.
 *
 * @property repository Репозиторий доступа к данным задач.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-08
 */
class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(TaskCategories.ALL)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOrder = MutableStateFlow(TaskSortOrder.DATE_DESC)
    val sortOrder: StateFlow<TaskSortOrder> = _sortOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * Реактивный поток отфильтрованных и отсортированных задач.
     * Автоматически пересчитывается при изменении БД, поиска, категории или сортировки.
     */
    val tasks: StateFlow<List<Task>> = combine(
        repository.getAllTasks(),
        _searchQuery,
        _selectedCategory,
        _sortOrder
    ) { allTasks, query, category, sort ->
        _isLoading.value = false
        val filtered = allTasks.filter { task ->
            val matchesCategory = category == TaskCategories.ALL || task.category == category
            val matchesQuery = query.isBlank() || task.title.contains(query.trim(), ignoreCase = true)
            matchesCategory && matchesQuery
        }
        when (sort) {
            TaskSortOrder.DATE_DESC -> filtered.sortedByDescending { it.createdAt }
            TaskSortOrder.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
            TaskSortOrder.STATUS -> filtered.sortedWith(
                compareBy<Task> { it.isCompleted }.thenByDescending { it.createdAt }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * Добавить новую задачу в локальную БД.
     *
     * @param title Название задачи.
     * @param category Категория задачи.
     */
    fun addTask(title: String, category: String = TaskCategories.LIST.first()) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = trimmed,
                    category = category,
                    isCompleted = false,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * Обновить название и категорию существующей задачи.
     *
     * @param task Существующая задача.
     * @param newTitle Новое название.
     * @param newCategory Новая категория.
     */
    fun updateTask(task: Task, newTitle: String, newCategory: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    title = trimmed,
                    category = newCategory
                )
            )
        }
    }

    /**
     * Удалить задачу из базы данных.
     *
     * @param task Задача для удаления.
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    /**
     * Восстановить ранее удалённую задачу (Undo).
     *
     * @param task Удалённая задача.
     */
    fun restoreTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }

    /**
     * Переключить статус выполнения задачи.
     *
     * @param task Задача для переключения.
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    /**
     * Изменить поисковый запрос.
     *
     * @param query Текст поиска.
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Выбрать фильтр по категории.
     *
     * @param category Название категории или [TaskCategories.ALL].
     */
    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    /**
     * Установить порядок сортировки задач.
     *
     * @param order Режим сортировки [TaskSortOrder].
     */
    fun setSortOrder(order: TaskSortOrder) {
        _sortOrder.value = order
    }
}

/**
 * Фабрика для создания экземпляра [TaskViewModel] с внедрением [TaskRepository].
 *
 * @property repository Экземпляр репозитория задач.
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
