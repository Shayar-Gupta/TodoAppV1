package com.example.todoappv1.data

import com.example.todoappv1.data.local.Task
import com.example.todoappv1.data.local.TaskDao
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val tasksFlow: Flow<List<Task>> = taskDao.getAllTasksFlow()

    suspend fun getTaskById(id: Int) = taskDao.getTaskById(id)

    suspend fun insert(task: Task) = taskDao.insert(task)

    suspend fun update(task: Task) = taskDao.update(task)

    suspend fun delete(task: Task) = taskDao.delete(task)
}
