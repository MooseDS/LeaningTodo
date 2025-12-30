package com.example.minitodo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.graphics.toColorInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoItem(
    todo: Todo,
    projects: List<Project>,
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
                IconButton(
                    onClick = { onToggle(todo.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (todo.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (todo.completed) "완료됨" else "완료 안됨",
                        tint = if (todo.priority != 4) priorityColor else Neutral400,
                        modifier = Modifier.size(20.dp)
                    )
                }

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
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        todo.dueDate?.let { date ->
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
                                    tint = Color(android.graphics.Color.parseColor(it.color))
                                )
                                Text(
                                    text = it.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Neutral500
                                )
                            }
                        }

                        if (todo.priority != 4) {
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
                                    text = Constants.PRIORITY_LABELS[todo.priority] ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = priorityColor
                                )
                            }
                        }
                    }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoEditForm(
    title: String,
    description: String,
    dueDate: String,
    projectId: String,
    priority: Int,
    projects: List<Project>,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDueDateChange: (String) -> Unit,
    onProjectChange: (String) -> Unit,
    onPriorityChange: (Int) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("할 일 이름") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("설명") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            // Due Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Neutral700
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = onDueDateChange,
                    label = { Text("마감일") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Project Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tag,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = projects.find { it.id == projectId }?.let { 
                        Color(it.color.toColorInt())
                    } ?: Neutral400
                )
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = projects.find { it.id == projectId }?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("프로젝트") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .weight(1f)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        projects.forEach { project ->
                            DropdownMenuItem(
                                text = { Text(project.name) },
                                onClick = {
                                    onProjectChange(project.id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Priority Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tour,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Constants.PRIORITY_COLORS[priority] ?: Priority4
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Constants.PRIORITY_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = priority == option.value,
                            onClick = { onPriorityChange(option.value) },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = option.color.copy(alpha = 0.1f),
                                selectedLabelColor = option.color
                            )
                        )
                    }
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red500
                    )
                ) {
                    Text("저장")
                }
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("취소")
                }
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
            projects = sampleProjects,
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
            projects = sampleProjects,
            onToggle = {},
            onUpdate = { _, _ -> },
            onDelete = {}
        )
    }
}