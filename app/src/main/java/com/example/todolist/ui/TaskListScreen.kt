package com.example.todolist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.TaskRepository
import com.example.todolist.data.remote.RetrofitClient
import com.example.todolist.ui.components.TaskItem
import com.example.todolist.viewmodel.TaskViewModel
import com.example.todolist.viewmodel.TaskViewModelFactory

/**
 * Экран со списком задач.
 *
 * Отображает задачи из базы Room и позволяет:
 * добавлять, удалять и изменять задачи,
 * загружать данные из удалённого API.
 *
 * @param modifier Модификатор внешнего вида экрана.
 *
 * @author Лаврентьев Аврам Петрович
 * @since 2026-12-14
 */
@Composable
fun TaskListScreen(modifier: Modifier = Modifier) {

    // Получаем контекст приложения.
    val context = LocalContext.current

    // Создаём или получаем экземпляр базы данных.
    val database = remember(context) {
        AppDatabase.getInstance(context)
    }

    // Создаём репозиторий.
    val repository = remember(database) {
        TaskRepository(
            taskDao = database.taskDao(),
            apiService = RetrofitClient.apiService
        )
    }

    // Создаём фабрику ViewModel.
    val factory = remember(repository) {
        TaskViewModelFactory(repository)
    }

    // Получаем ViewModel.
    val taskViewModel: TaskViewModel = viewModel(
        factory = factory
    )

    // Подписываемся на состояния ViewModel.
    val tasks by taskViewModel.tasks.collectAsState()
    val isLoading by taskViewModel.isLoading.collectAsState()
    val isRefreshing by taskViewModel.isRefreshing.collectAsState()
    val errorMessage by taskViewModel.errorMessage.collectAsState()

    // Состояние Snackbar.
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Показываем сообщение при возникновении ошибки.
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            taskViewModel.clearError()
        }
    }

    // Состояние диалогового окна.
    var showDialog by remember {
        mutableStateOf(false)
    }

    // Название новой задачи.
    var newTaskTitle by remember {
        mutableStateOf("")
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showDialog = true
                }
            ) {
                Text("+")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            // Заголовок и кнопка обновления.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Список задач")

                TextButton(
                    onClick = {
                        taskViewModel.refresh()
                    },
                    enabled = !isRefreshing
                ) {
                    Text("Обновить")
                }
            }

            // Индикатор сетевого обновления.
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp)
                )
            }

            when {

                // Первоначальная загрузка.
                isLoading && tasks.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                // Если список пуст.
                tasks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Список задач пуст")

                        Button(
                            onClick = {
                                taskViewModel.refresh()
                            },
                            modifier = Modifier.padding(top = 16.dp),
                            enabled = !isRefreshing
                        ) {
                            Text("Загрузить из сети")
                        }
                    }
                }

                // Отображение списка задач.
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = tasks,
                            key = { task -> task.id }
                        ) { task ->

                            TaskItem(
                                task = task,

                                // Изменение статуса задачи.
                                onToggle = {
                                    taskViewModel.toggleTaskCompletion(task)
                                },

                                // Удаление задачи.
                                onDelete = {
                                    taskViewModel.deleteTask(task)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Диалог добавления новой задачи.
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text("Новая задача")
            },

            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = {
                        newTaskTitle = it
                    },
                    label = {
                        Text("Название задачи")
                    },
                    singleLine = true
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            taskViewModel.addTask(newTaskTitle)
                            newTaskTitle = ""
                            showDialog = false
                        }
                    }
                ) {
                    Text("Добавить")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}
