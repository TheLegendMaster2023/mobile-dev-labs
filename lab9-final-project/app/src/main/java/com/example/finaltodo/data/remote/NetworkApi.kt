package com.example.finaltodo.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * DTO для обмена задачами с удалённым API JSONPlaceholder.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-12-10
 */
data class TaskDTO(
    val id: Int = 0,
    val userId: Int = 1,
    val title: String,
    val completed: Boolean = false
)

/**
 * Retrofit-интерфейс сетевого API.
 */
interface ApiService {
    @GET("todos")
    suspend fun getTasks(
        @Query("_start") start: Int = 0,
        @Query("_limit") limit: Int = 15
    ): List<TaskDTO>

    @POST("todos")
    suspend fun createTask(@Body dto: TaskDTO): TaskDTO

    @DELETE("todos/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>
}

/**
 * Клиент Retrofit с настроенным OkHttpClient и перехватчиком логирования.
 */
object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
