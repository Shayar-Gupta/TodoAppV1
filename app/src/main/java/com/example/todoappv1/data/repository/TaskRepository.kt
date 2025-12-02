package com.example.todoappv1.data.repository

import com.example.todoappv1.data.local.Task
import com.example.todoappv1.data.local.TaskDao

class TaskRepository(private val dao: TaskDao) {

    val tasks = dao.getAllTasks()

    suspend fun add(task: Task) = dao.insert(task)

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun load(id: Int) = dao.getTaskById(id)
}
