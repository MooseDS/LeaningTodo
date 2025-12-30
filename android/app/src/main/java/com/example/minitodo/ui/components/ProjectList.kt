package com.example.minitodo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants
import androidx.core.graphics.toColorInt

@Composable
fun ProjectList(
    projects: List<Project>,
    selectedProjectId: String,
    currentView: ViewType,
    onViewChange: (ViewType, String?) -> Unit,
    onAddProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }
    var showAddForm by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(Constants.PROJECT_COLORS[0]) }

    Column(modifier = modifier) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Neutral600
                )
                Text(
                    text = "프로젝트",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral600
                )
            }
            IconButton(
                onClick = { showAddForm = !showAddForm },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "프로젝트 추가",
                    modifier = Modifier.size(16.dp),
                    tint = Neutral500
                )
            }
        }

        if (isExpanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                projects.forEach { project ->
                    ProjectItem(
                        project = project,
                        isSelected = currentView == ViewType.PROJECT && selectedProjectId == project.id,
                        onClick = { onViewChange(ViewType.PROJECT, project.id) },
                        onDelete = { onDeleteProject(project.id) }
                    )
                }

                // Add Project Form
                if (showAddForm) {
                    AddProjectForm(
                        projectName = newProjectName,
                        selectedColor = selectedColor,
                        onProjectNameChange = { newProjectName = it },
                        onColorSelect = { selectedColor = it },
                        onAdd = {
                            if (newProjectName.trim().isNotEmpty()) {
                                onAddProject(
                                    newProjectName.trim(),
                                    com.example.minitodo.utils.Constants.colorToHex(selectedColor)
                                )
                                newProjectName = ""
                                showAddForm = false
                                selectedColor = Constants.PROJECT_COLORS[0]
                            }
                        },
                        onCancel = {
                            showAddForm = false
                            newProjectName = ""
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectItem(
    project: Project,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDelete by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Red50 else Color.Transparent,
        contentColor = if (isSelected) Red600 else Neutral700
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
                        color = Neutral500
                    )
                }
                IconButton(
                    onClick = { onDelete() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "삭제",
                        modifier = Modifier.size(12.dp),
                        tint = Neutral400
                    )
                }
            }
        }
    }
}

@Composable
private fun AddProjectForm(
    projectName: String,
    selectedColor: Color,
    onProjectNameChange: (String) -> Unit,
    onColorSelect: (Color) -> Unit,
    onAdd: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(width = 1.dp, color = Color.Gray), // 또는 CardDefaults.outlinedCardBorder() 사용
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = projectName,
                onValueChange = onProjectNameChange,
                label = { Text("프로젝트 이름") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("프로젝트 이름") }
            )

            // Color Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Constants.PROJECT_COLORS.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(color = color, shape = CircleShape)
                            .clickable { onColorSelect(color) }
                            .then(
                                if (selectedColor == color) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = Neutral400,
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAdd,
                    enabled = projectName.trim().isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red500
                    )
                ) {
                    Text("추가")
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

@Preview(showBackground = true)
@Composable
fun ProjectListPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 3
            ),
            Project(
                id = "2",
                userId = "1",
                name = "프로젝트 2",
                color = "#2563EB",
                createdAt = "2024-01-02",
                todoCount = 2
            ),
            Project(
                id = "3",
                userId = "1",
                name = "프로젝트 3",
                color = "#10B981",
                createdAt = "2024-01-03",
                todoCount = 0
            )
        )
        
        ProjectList(
            projects = sampleProjects,
            selectedProjectId = "1",
            currentView = ViewType.PROJECT,
            onViewChange = { _, _ -> },
            onAddProject = { _, _ -> },
            onDeleteProject = {}
        )
    }
}

@Preview(showBackground = true)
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

