package com.example.minitodo.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class User(
    val id: String,
    val email: String,
    val username: String? = null,
    @SerialName("display_name")
    val displayName: String? = null
)

