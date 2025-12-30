package com.example.minitodo.utils

import androidx.compose.ui.graphics.Color
import com.example.minitodo.ui.theme.*

object Constants {
    val PROJECT_COLORS = listOf(
        ProjectRed,
        ProjectOrange,
        ProjectAmber,
        ProjectLime,
        ProjectGreen,
        ProjectTeal,
        ProjectCyan,
        ProjectBlue,
        ProjectIndigo,
        ProjectViolet,
        ProjectPurple,
        ProjectPink
    )

    val PRIORITY_COLORS = mapOf(
        1 to Priority1,
        2 to Priority2,
        3 to Priority3,
        4 to Priority4
    )

    val PRIORITY_LABELS = mapOf(
        1 to "P1",
        2 to "P2",
        3 to "P3",
        4 to "P4"
    )

    val PRIORITY_OPTIONS = listOf(
        PriorityOption(1, "P1", Priority1),
        PriorityOption(2, "P2", Priority2),
        PriorityOption(3, "P3", Priority3),
        PriorityOption(4, "없음", Priority4)
    )

    val DEFAULT_PROJECT = com.example.minitodo.data.model.Project(
        id = "inbox",
        userId = "",
        name = "받은편지함",
        color = "#6366F1", // ProjectIndigo
        createdAt = "",
        todoCount = 0
    )
    
    fun colorToHex(color: Color): String {
        val r = (color.red * 255).toInt()
        val g = (color.green * 255).toInt()
        val b = (color.blue * 255).toInt()
        return String.format("#%02X%02X%02X", r, g, b)
    }
}

data class PriorityOption(
    val value: Int,
    val label: String,
    val color: Color
)

