package com.example.minitodo.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Immutable
@Serializable
data class Project(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val name: String,
    val color: String,
    @SerialName("created_at")
    val createdAt: String,
    @Transient
    val todoCount: Int = 0
)

data class CreateProjectInput(
    val userId: String,
    val name: String,
    val color: String
)

enum class ViewType {
    TODAY,
    ALL,
    PROJECT
}

