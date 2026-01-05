package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.ui.components.project.AddProjectForm
import com.example.minitodo.ui.components.project.ProjectItem
import com.example.minitodo.ui.components.project.ProjectListHeader
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants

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
        ProjectListHeader(
            isExpanded = isExpanded,
            onExpandToggle = { isExpanded = !isExpanded },
            onAddClick = { showAddForm = !showAddForm }
        )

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
                                    Constants.colorToHex(selectedColor)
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

