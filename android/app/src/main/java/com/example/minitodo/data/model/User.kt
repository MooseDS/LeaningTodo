package com.example.minitodo.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class User(
    val id: String,
    val email: String,
    val username: String? = null,
    val displayName: String? = null
)

