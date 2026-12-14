package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.TaskRepository
import com.example.todolist.data.entity.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана списка задач.
 *
 * Обеспечивает взаимодействие интерфейса
 * с репозиторием, локальной базой данных
 * и удалённым API.
 *
 * @param repository Репозиторий для доступа к данным.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    // Список задач.
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    // Состояние первоначальной загрузки.
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Сообщение об ошибке.
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Состояние обновления данных.
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        // Подписываемся на изменения локальной базы Room.
        viewModelScope.launch {
            repository.getAllTasks().collect { taskList ->
                _tasks.value = taskList
            }
        }

        // Загружаем данные при запуске.
        loadTasks()
    }

    /**
     * Первоначальная загрузка задач.
     */
    fun loadTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                refreshFromNetwork()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    "Ошибка загрузки данных: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Загрузка задач из удалённого API.
     */
    private suspend fun refreshFromNetwork() {
        val result = repository.fetchTasksFromNetwork()

        if (result == null) {
            _errorMessage.value =
                "Не удалось загрузить данные из сети"
        } else {
            _errorMessage.value = null
        }
    }

    /**
     * Повторное обновление данных из сети.
     */
    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null

            try {
                refreshFromNetwork()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    "Ошибка обновления: ${e.message}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    /**
     * Добавить новую локальную задачу.
     */
    fun addTask(title: String) {
        if (title.isBlank()) return

        viewModelScope.launch {
            val task = Task(title = title.trim())
            repository.insertTask(task)
        }
    }

    /**
     * Удалить задачу.
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    /**
     * Переключить статус выполнения задачи.
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    /**
     * Сбросить сообщение об ошибке.
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
