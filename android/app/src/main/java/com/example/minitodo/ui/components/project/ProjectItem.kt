package com.example.minitodo.ui.components.project

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.ui.theme.*
import androidx.core.graphics.toColorInt

@Composable
fun ProjectItem(
    project: Project,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tag,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(project.color.toColorInt())
                )
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (project.todoCount > 0) {
                    Text(
                        text = project.todoCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "삭제",
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode - Selected")
@Composable
fun ProjectItemPreview() {
    MiniTodoTheme {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 1",
            color = "#EF4444",
            createdAt = "2024-01-01",
            todoCount = 3
        )

        ProjectItem(
            project = sampleProject,
            isSelected = true,
            onClick = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Selected")
@Composable
fun ProjectItemDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 1",
            color = "#EF4444",
            createdAt = "2024-01-01",
            todoCount = 3
        )

        ProjectItem(
            project = sampleProject,
            isSelected = true,
            onClick = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Light Mode - Unselected")
@Composable
fun ProjectItemUnselectedPreview() {
    MiniTodoTheme {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 2",
            color = "#2563EB",
            createdAt = "2024-01-02",
            todoCount = 0
        )

        ProjectItem(
            project = sampleProject,
            isSelected = false,
            onClick = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Unselected")
@Composable
fun ProjectItemUnselectedDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 2",
            color = "#2563EB",
            createdAt = "2024-01-02",
            todoCount = 0
        )

        ProjectItem(
            project = sampleProject,
            isSelected = false,
            onClick = {},
            onDelete = {}
        )
    }
}


