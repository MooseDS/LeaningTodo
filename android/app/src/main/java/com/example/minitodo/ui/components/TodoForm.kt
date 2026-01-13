package com.example.minitodo.ui.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.CreateTodoInput
import com.example.minitodo.data.model.Project
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants
import androidx.core.graphics.toColorInt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val dateFormatter = remember {
        SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 필드 클릭 시 다이얼로그 표시
    LaunchedEffect(isPressed) {
        if (isPressed) showDatePicker = true
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onValueChange(dateFormatter.format(Date(millis)))
                    }
                    showDatePicker = false
                }) { Text("확인") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("취소") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = { },
        label = { Text(label) },
        modifier = modifier,
        readOnly = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        interactionSource = interactionSource,
        singleLine = true,
        placeholder = { Text("YYYY-MM-DD") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoForm(
    projects: List<Project>,
    defaultProjectId: String,
    onAdd: (CreateTodoInput) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var projectId by remember { mutableStateOf(defaultProjectId) }
    var priority by remember { mutableStateOf(4) }
    var dueDate by remember { mutableStateOf("") }

    // Sync projectId with defaultProjectId
    LaunchedEffect(defaultProjectId, projects) {
        if (defaultProjectId.isNotEmpty() && projects.any { it.id == defaultProjectId }) {
            projectId = defaultProjectId
        } else if (projects.isNotEmpty() && projectId.isEmpty()) {
            projectId = projects[0].id
        }
    }

    if (!isExpanded) {
        OutlinedButton(
            onClick = { isExpanded = true },
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp),
            border = BorderStroke(width = 2.dp, color = Color.Gray), // 또는 CardDefaults.outlinedCardBorder() 사용
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Neutral500
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("할 일 추가")
        }
        return
    }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                onValueChange = { title = it },
                label = { Text("할 일 이름") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("할 일 이름") }
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("설명") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                placeholder = { Text("설명") }
            )

            // Due Date, Priority, Project in a row
            Column (
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Due Date
                DatePickerField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = "마감일",
                    modifier = Modifier.fillMaxWidth()
                )

                // Priority
                var priorityExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = !priorityExpanded }
                ) {
                    OutlinedTextField(
                        value = Constants.PRIORITY_OPTIONS.find { it.value == priority }?.label ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("우선순위") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Constants.PRIORITY_COLORS[priority] ?: Priority4
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        Constants.PRIORITY_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    priority = option.value
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }

                // Project
                var projectExpanded by remember { mutableStateOf(false) }
                val selectedProject = projects.find { it.id == projectId }
                ExposedDropdownMenuBox(
                    expanded = projectExpanded,
                    onExpandedChange = { projectExpanded = !projectExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedProject?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("프로젝트") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Tag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = selectedProject?.let { 
                                    Color(it.color.toColorInt())
                                } ?: Neutral400
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projectExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = projectExpanded,
                        onDismissRequest = { projectExpanded = false }
                    ) {
                        projects.forEach { project ->
                            DropdownMenuItem(
                                text = { Text(project.name) },
                                onClick = {
                                    projectId = project.id
                                    projectExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (title.trim().isNotEmpty() && projectId.isNotEmpty()) {
                            onAdd(
                                CreateTodoInput(
                                    userId = "", // Will be set by ViewModel
                                    title = title.trim(),
                                    description = description.trim().takeIf { it.isNotEmpty() },
                                    projectId = projectId,
                                    priority = priority,
                                    completed = false,
                                    dueDate = dueDate.takeIf { it.isNotEmpty() }
                                )
                            )
                            // Reset form
                            title = ""
                            description = ""
                            priority = 4
                            dueDate = ""
                            isExpanded = false
                        }
                    },
                    enabled = title.trim().isNotEmpty() && projectId.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red500
                    )
                ) {
                    Text("추가")
                }
                OutlinedButton(
                    onClick = {
                        isExpanded = false
                        title = ""
                        description = ""
                        priority = 4
                        dueDate = ""
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("취소")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TodoFormCollapsedPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 0
            )
        )
        
        TodoForm(
            projects = sampleProjects,
            defaultProjectId = "1",
            onAdd = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun TodoFormExpandedPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 0
            ),
            Project(
                id = "2",
                userId = "1",
                name = "프로젝트 2",
                color = "#2563EB",
                createdAt = "2024-01-02",
                todoCount = 0
            )
        )
        
        var isExpanded by remember { mutableStateOf(true) }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var projectId by remember { mutableStateOf("1") }
        var priority by remember { mutableStateOf(4) }
        var dueDate by remember { mutableStateOf("") }

        if (!isExpanded) {
            OutlinedButton(
                onClick = { isExpanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(width = 2.dp, color = Color.Gray),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Neutral500
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("할 일 추가")
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = BorderStroke(width = 1.dp, color = Color.Gray),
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
                        onValueChange = { title = it },
                        label = { Text("할 일 이름") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("할 일 이름") }
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("설명") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text("설명") }
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DatePickerField(
                            value = dueDate,
                            onValueChange = { dueDate = it },
                            label = "마감일",
                            modifier = Modifier.fillMaxWidth()
                        )

                        var priorityExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = priorityExpanded,
                            onExpandedChange = { priorityExpanded = !priorityExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = Constants.PRIORITY_OPTIONS.find { it.value == priority }?.label ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("우선순위") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = Constants.PRIORITY_COLORS[priority] ?: Priority4
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = priorityExpanded,
                                onDismissRequest = { priorityExpanded = false }
                            ) {
                                Constants.PRIORITY_OPTIONS.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            priority = option.value
                                            priorityExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        var projectExpanded by remember { mutableStateOf(false) }
                        val selectedProject = sampleProjects.find { it.id == projectId }
                        ExposedDropdownMenuBox(
                            expanded = projectExpanded,
                            onExpandedChange = { projectExpanded = !projectExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedProject?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("프로젝트") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Tag,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = selectedProject?.let { 
                                            Color(it.color.toColorInt())
                                        } ?: Neutral400
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projectExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = projectExpanded,
                                onDismissRequest = { projectExpanded = false }
                            ) {
                                sampleProjects.forEach { project ->
                                    DropdownMenuItem(
                                        text = { Text(project.name) },
                                        onClick = {
                                            projectId = project.id
                                            projectExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {},
                            enabled = title.trim().isNotEmpty() && projectId.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Red500
                            )
                        ) {
                            Text("추가")
                        }
                        OutlinedButton(
                            onClick = { isExpanded = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("취소")
                        }
                    }
                }
            }
        }
    }
}


