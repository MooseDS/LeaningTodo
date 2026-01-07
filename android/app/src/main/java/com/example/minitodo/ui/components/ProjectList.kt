package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.ui.components.project.AddProjectForm
import com.example.minitodo.ui.components.project.ProjectItem
import com.example.minitodo.ui.components.project.ProjectListHeader
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.utils.Constants
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun ProjectList(
    projects: ImmutableList<Project>,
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

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun ProjectListPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 3),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 2),
            Project("3", "1", "프로젝트 3", "#10B981", "2024-01-03", 0)
        )

        ProjectList(
            projects = sampleProjects.toImmutableList(),
            selectedProjectId = "1",
            currentView = ViewType.PROJECT,
            onViewChange = { _, _ -> },
            onAddProject = { _, _ -> },
            onDeleteProject = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun ProjectListDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 3),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 2),
            Project("3", "1", "프로젝트 3", "#10B981", "2024-01-03", 0)
        )

        ProjectList(
            projects = sampleProjects.toImmutableList(),
            selectedProjectId = "1",
            currentView = ViewType.PROJECT,
            onViewChange = { _, _ -> },
            onAddProject = { _, _ -> },
            onDeleteProject = {}
        )
    }
}
