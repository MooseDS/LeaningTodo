package com.example.minitodo.data.model

data class Project(
    val id: String,
    val userId: String,
    val name: String,
    val color: String,
    val createdAt: String,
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




