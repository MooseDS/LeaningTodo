package com.example.minitodo.ui.components.todo

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.graphics.toColorInt

@Composable
fun TodoMetadata(
    dueDate: String?,
    project: Project?,
    priority: Int,
    priorityColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(top = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        dueDate?.let { date ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "마감일",
                    modifier = Modifier.size(14.dp),
                    tint = Neutral500
                )
                Text(
                    text = formatDate(date),
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500
                )
            }
        }

        project?.let {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tag,
                    contentDescription = "프로젝트",
                    modifier = Modifier.size(14.dp),
                    tint = Color(it.color.toColorInt())
                )
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500
                )
            }
        }

        if (priority != 4) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = "우선순위",
                    modifier = Modifier.size(14.dp),
                    tint = priorityColor
                )
                Text(
                    text = Constants.PRIORITY_LABELS[priority] ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = priorityColor
                )
            }
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

@Preview(showBackground = true)
@Composable
fun TodoMetadataPreview() {
    MiniTodoTheme {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 1",
            color = "#EF4444",
            createdAt = "2024-01-01",
            todoCount = 1
        )
        TodoMetadata(
            dueDate = "2024-01-15",
            project = sampleProject,
            priority = 1,
            priorityColor = Priority1
        )
    }
}




