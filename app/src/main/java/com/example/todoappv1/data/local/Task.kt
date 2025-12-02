package com.example.todoappv1.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "tasks",
    indices = [Index(value = ["dateTime"])]
)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val dateTime: Long,
    val isCompleted: Boolean = false
)
