package com.example.todolist.data.remote

/**
 * DTO (Data Transfer Object) для задач из удалённого API.
 *
 * @property id Идентификатор задачи.
 * @property userId Идентификатор пользователя.
 * @property title Название задачи.
 * @property completed Статус выполнения.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
data class TaskDTO(
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean
)
