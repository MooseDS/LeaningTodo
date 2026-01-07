package com.example.minitodo.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class Todo(
    val id: String,
    val userId: String,
    val title: String,
    val description: String? = null,
    val projectId: String,
    val priority: Int, // 1=highest, 4=none
    val completed: Boolean,
    val dueDate: String? = null,
    val createdAt: String
)

data class CreateTodoInput(
    val userId: String,
    val title: String,
    val description: String? = null,
    val projectId: String,
    val priority: Int,
    val completed: Boolean,
    val dueDate: String? = null
)

data class UpdateTodoInput(
    val title: String? = null,
    val description: String? = null,
    val projectId: String? = null,
    val priority: Int? = null,
    val completed: Boolean? = null,
    val dueDate: String? = null
)

