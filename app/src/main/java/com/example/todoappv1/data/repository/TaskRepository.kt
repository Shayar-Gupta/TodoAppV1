package com.example.todoappv1.data.repository

import com.example.todoappv1.data.local.Task
import com.example.todoappv1.data.local.TaskDao

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks = taskDao.getAllTasks()

    suspend fun getTaskById(id: Int) = taskDao.getTaskById(id)

    suspend fun insert(task: Task) = taskDao.insert(task)

    suspend fun update(task: Task) = taskDao.update(task)

    suspend fun delete(task: Task) = taskDao.delete(task)
}