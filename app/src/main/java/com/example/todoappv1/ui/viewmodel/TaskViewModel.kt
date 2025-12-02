package com.example.todoappv1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.todoappv1.data.local.AppDatabase
import com.example.todoappv1.data.local.Task
import com.example.todoappv1.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    val tasks: LiveData<List<Task>>

    init {
        val dao = AppDatabase.Companion.getInstance(application).taskDao()
        repository = TaskRepository(dao)
        tasks = repository.tasks
    }

    fun addTask(title: String, subtitle: String, dateTime: Long) {
        viewModelScope.launch {
            val task = Task(title = title, subtitle = subtitle, dateTime = dateTime)
            repository.add(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    fun toggleCompleted(task: Task) {
        val updated = task.copy(isCompleted = !task.isCompleted)
        viewModelScope.launch {
            repository.update(updated)
        }
    }


    fun loadTask(id: Int): LiveData<Task?> {
        val result = MutableLiveData<Task?>()
        viewModelScope.launch {
            result.postValue(repository.load(id))
        }
        return result
    }
}