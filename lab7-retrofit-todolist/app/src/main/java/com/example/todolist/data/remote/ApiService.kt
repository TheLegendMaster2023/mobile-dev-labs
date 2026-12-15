package com.example.todolist.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Интерфейс REST API для Retrofit (JSONPlaceholder).
 *
 * Поддерживает получение списка задач (включая постраничную загрузку),
 * отправку новой задачи и удаление задачи на сервере.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-15
 */
interface ApiService {

    /**
     * Загрузить задачи с сервера с поддержкой пагинации.
     *
     * @param start Смещение (индекс первого элемента).
     * @param limit Количество элементов на странице.
     * @return Список объектов [TaskDTO].
     */
    @GET("todos")
    suspend fun getTasks(
        @Query("_start") start: Int = 0,
        @Query("_limit") limit: Int = 20
    ): List<TaskDTO>

    /**
     * Отправить новую задачу на удалённый сервер (синхронизация).
     *
     * @param task Тело запроса [TaskDTO].
     * @return Созданная задача от сервера.
     */
    @POST("todos")
    suspend fun createTask(@Body task: TaskDTO): TaskDTO

    /**
     * Удалить задачу на сервере по идентификатору.
     *
     * @param id Идентификатор задачи.
     */
    @DELETE("todos/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>
}
