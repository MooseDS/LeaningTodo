package com.example.minitodo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.ui.components.todo.TodoCheckbox
import com.example.minitodo.ui.components.todo.TodoEditForm
import com.example.minitodo.ui.components.todo.TodoMetadata
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoItem(
    todo: Todo,
    projects: ImmutableList<Project>,
    onToggle: (String) -> Unit,
    onUpdate: (String, Todo) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    
    var editTitle by remember { mutableStateOf(todo.title) }
    var editDescription by remember { mutableStateOf(todo.description ?: "") }
    var editDueDate by remember { mutableStateOf(todo.dueDate ?: "") }
    var editProjectId by remember { mutableStateOf(todo.projectId) }
    var editPriority by remember { mutableStateOf(todo.priority) }

    val project = projects.find { it.id == todo.projectId }
    val priorityColor = Constants.PRIORITY_COLORS[todo.priority] ?: Priority4

    if (isEditing) {
        TodoEditForm(
            title = editTitle,
            description = editDescription,
            dueDate = editDueDate,
            projectId = editProjectId,
            priority = editPriority,
            projects = projects,
            onTitleChange = { editTitle = it },
            onDescriptionChange = { editDescription = it },
            onDueDateChange = { editDueDate = it },
            onProjectChange = { editProjectId = it },
            onPriorityChange = { editPriority = it },
            onSave = {
                onUpdate(todo.id, todo.copy(
                    title = editTitle.trim(),
                    description = editDescription.trim().takeIf { it.isNotEmpty() },
                    dueDate = editDueDate.takeIf { it.isNotEmpty() },
                    projectId = editProjectId,
                    priority = editPriority
                ))
                isEditing = false
            },
            onCancel = {
                isEditing = false
                editTitle = todo.title
                editDescription = todo.description ?: ""
                editDueDate = todo.dueDate ?: ""
                editProjectId = todo.projectId
                editPriority = todo.priority
            },
            modifier = modifier
        )
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            border = BorderStroke(width = 1.dp, color = Color.Gray), // 또는 CardDefaults.outlinedCardBorder() 사용
            shape = RoundedCornerShape(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Checkbox
                TodoCheckbox(
                    isCompleted = todo.completed,
                    priorityColor = if (todo.priority != 4) priorityColor else Neutral400,
                    onClick = { onToggle(todo.id) }
                )

                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDetails = !showDetails }
                ) {
                    Text(
                        text = todo.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (todo.completed) Neutral400 else Neutral900,
                        textDecoration = if (todo.completed) TextDecoration.LineThrough else null
                    )
                    
                    if (todo.description != null) {
                        Text(
                            text = todo.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Neutral500,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Metadata
                    TodoMetadata(
                        dueDate = todo.dueDate,
                        project = project,
                        priority = todo.priority,
                        priorityColor = priorityColor
                    )
                }

                // Actions
                Row(
                    modifier = Modifier.padding(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("편집", style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = { onDelete(todo.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "삭제",
                            tint = Neutral400,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun TodoItemPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 1
            )
        )
        val sampleTodo = Todo(
            id = "1",
            userId = "1",
            title = "할 일 제목",
            description = "할 일 설명입니다",
            projectId = "1",
            priority = 1,
            completed = false,
            dueDate = "2024-01-15",
            createdAt = "2024-01-01"
        )
        
        TodoItem(
            todo = sampleTodo,
            projects = sampleProjects.toImmutableList(),
            onToggle = {},
            onUpdate = { _, _ -> },
            onDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TodoItemCompletedPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 1
            )
        )
        val sampleTodo = Todo(
            id = "1",
            userId = "1",
            title = "완료된 할 일",
            projectId = "1",
            priority = 2,
            completed = true,
            createdAt = "2024-01-01"
        )
        
        TodoItem(
            todo = sampleTodo,
            projects = sampleProjects.toImmutableList(),
            onToggle = {},
            onUpdate = { _, _ -> },
            onDelete = {}
        )
    }
}