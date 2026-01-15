package com.example.minitodo.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Todo(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val title: String,
    val description: String? = null,
    @SerialName("project_id")
    val projectId: String,
    val priority: Int, // 1=highest, 4=none
    @SerialName("is_completed")
    val completed: Boolean,
    @SerialName("due_date")
    val dueDate: String? = null,
    @SerialName("created_at")
    val createdAt: String
)

@Serializable
data class CreateTodoInput(
    @SerialName("user_id")
    val userId: String,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("project_id")
    val projectId: String,
    @SerialName("priority")
    val priority: Int,
    @SerialName("is_completed")
    val completed: Boolean = false,
    @SerialName("due_date")
    val dueDate: String? = null
)

@Serializable
data class UpdateTodoInput(
    @SerialName("title")
    val title: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("project_id")
    val projectId: String? = null,
    @SerialName("priority")
    val priority: Int? = null,
    @SerialName("is_completed")
    val completed: Boolean? = null,
    @SerialName("due_date")
    val dueDate: String? = null
)

@Serializable
data class UpdateTodoCompleted(
    @SerialName("is_completed")
    val completed: Boolean = false
)

