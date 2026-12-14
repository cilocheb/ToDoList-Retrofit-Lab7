package com.example.todolist.data

import com.example.todolist.data.entity.Task
import com.example.todolist.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.io.IOException

/**
 * Репозиторий для работы с задачами.
 * Объединяет локальную базу Room и удалённый API.
 *
 * @param taskDao DAO для работы с локальной базой.
 * @param apiService сервис удалённого API.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
class TaskRepository(
    private val taskDao: TaskDao,
    private val apiService: ApiService
) {

    /**
     * Получить все задачи из локальной базы данных.
     */
    fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks()
    }

    /**
     * Загрузить задачи с сервера и сохранить их в Room.
     *
     * @return список загруженных задач или null при ошибке.
     */
    suspend fun fetchTasksFromNetwork(): List<Task>? {
        return try {
            // Получаем задачи с удалённого API.
            val taskDTOs = apiService.getTasks()

            // Преобразуем DTO в сущности Room.
            val tasks = taskDTOs.map { dto ->
                val existingTask = taskDao.getTaskByRemoteId(dto.id)

                Task(
                    id = existingTask?.id ?: 0,
                    title = dto.title,
                    isCompleted = dto.completed,
                    createdAt = existingTask?.createdAt
                        ?: System.currentTimeMillis(),
                    userId = dto.userId,
                    remoteId = dto.id,
                    isSynced = true
                )
            }

            // Сохраняем новые задачи и обновляем уже существующие.
            tasks.forEach { task ->
                if (task.id == 0) {
                    taskDao.insert(task)
                } else {
                    taskDao.update(task)
                }
            }

            tasks
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Добавить новую локальную задачу.
     */
    suspend fun insertTask(task: Task) {
        taskDao.insert(task)
    }

    /**
     * Обновить существующую задачу.
     */
    suspend fun updateTask(task: Task) {
        taskDao.update(task)
    }

    /**
     * Удалить задачу.
     */
    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
    }

    /**
     * Переключить статус выполнения задачи.
     */
    suspend fun toggleTaskCompletion(task: Task) {
        val updatedTask = task.copy(
            isCompleted = !task.isCompleted
        )
        updateTask(updatedTask)
    }
}
