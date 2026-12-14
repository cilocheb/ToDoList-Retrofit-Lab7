package com.example.todolist.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность задачи для хранения в локальной базе данных Room.
 *
 * @property id локальный идентификатор задачи.
 * @property title название задачи.
 * @property isCompleted состояние выполнения задачи.
 * @property createdAt время создания задачи.
 * @property userId идентификатор пользователя из API.
 * @property remoteId идентификатор задачи на сервере.
 * @property isSynced признак получения задачи с сервера.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val isCompleted: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val userId: Int = 0,

    val remoteId: Int? = null,

    val isSynced: Boolean = false
)
