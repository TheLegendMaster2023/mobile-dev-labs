package com.example.finaltodo

import com.example.finaltodo.domain.model.Task
import com.example.finaltodo.domain.model.TaskPriority
import com.example.finaltodo.domain.repository.SyncResult
import com.example.finaltodo.domain.repository.TaskRepository
import com.example.finaltodo.domain.usecase.TaskUseCases
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Модульные тесты доменного слоя Clean Architecture (без Android-зависимостей).
 */
class TaskUseCasesTest {

    private class FakeTaskRepository : TaskRepository {
        private val items = MutableStateFlow<List<Task>>(emptyList())
        private var nextId = 1

        override fun observeTasks(): Flow<List<Task>> = items
        override suspend fun getTaskById(id: Int): Task? = items.value.find { it.id == id }
        override suspend fun syncFromNetwork(force: Boolean): SyncResult = SyncResult.Success(0)

        override suspend fun saveTask(task: Task): Boolean {
            val saved = if (task.id == 0) task.copy(id = nextId++) else task
            items.value = items.value.filterNot { it.id == saved.id } + saved
            return true
        }

        override suspend fun toggleCompletion(task: Task) {
            items.value = items.value.map {
                if (it.id == task.id) it.copy(isCompleted = !it.isCompleted) else it
            }
        }

        override suspend fun deleteTask(task: Task) {
            items.value = items.value.filterNot { it.id == task.id }
        }
    }

    @Test
    fun saveAndToggleTaskWorksCorrectly() = runBlocking {
        val useCases = TaskUseCases.create(FakeTaskRepository())
        useCases.saveTask(Task(title = "  Защитить проект  ", priority = TaskPriority.HIGH))

        val list = useCases.getTasks().first()
        assertEquals(1, list.size)
        assertEquals("Защитить проект", list.first().title)

        useCases.toggleTask(list.first())
        val updated = useCases.getTasks().first()
        assertTrue(updated.first().isCompleted)
    }

    @Test(expected = IllegalArgumentException::class)
    fun saveBlankTitleThrowsException() = runBlocking {
        val useCases = TaskUseCases.create(FakeTaskRepository())
        useCases.saveTask(Task(title = "   "))
        Unit
    }
}
