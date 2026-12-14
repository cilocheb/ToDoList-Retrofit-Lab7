package com.example.todolist.data.remote

import retrofit2.http.GET

/**
 * Интерфейс для взаимодействия с удалённым API.
 * Retrofit автоматически генерирует реализацию.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
interface ApiService {

    /**
     * Получить список всех задач.
     *
     * @return Список задач в формате TaskDTO.
     */
    @GET("todos")
    suspend fun getTasks(): List<TaskDTO>
}
