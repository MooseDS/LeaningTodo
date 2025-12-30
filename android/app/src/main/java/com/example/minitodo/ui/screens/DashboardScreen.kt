package com.example.minitodo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.*
import com.example.minitodo.ui.components.*
import com.example.minitodo.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: User?,
    todos: List<Todo>,
    projects: List<Project>,
    currentView: ViewType,
    selectedProjectId: String,
    onViewChange: (ViewType, String?) -> Unit,
    onAddTodo: (CreateTodoInput) -> Unit,
    onUpdateTodo: (String, Todo) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onAddProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onShowStats: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSidebarOpen by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }

    val filteredTodos = remember(todos, currentView, selectedProjectId) {
        val today = getTodayDate()
        when (currentView) {
            ViewType.TODAY -> todos.filter { 
                !it.completed && (it.dueDate == today || it.dueDate == null)
            }
            ViewType.ALL -> todos.filter { !it.completed }
            ViewType.PROJECT -> todos.filter { 
                it.projectId == selectedProjectId && !it.completed 
            }
        }
    }

    val viewTitle = remember(currentView, selectedProjectId, projects) {
        when (currentView) {
            ViewType.TODAY -> "오늘"
            ViewType.ALL -> "전체"
            ViewType.PROJECT -> projects.find { it.id == selectedProjectId }?.name ?: "프로젝트"
        }
    }

    val completedCount = todos.count { it.completed }

    Sidebar(
        user = user,
        projects = projects,
        currentView = currentView,
        selectedProjectId = selectedProjectId,
        completedCount = completedCount,
        totalCount = todos.size,
        onViewChange = { view, projectId ->
            onViewChange(view, projectId)
            isSidebarOpen = false
        },
        onAddProject = onAddProject,
        onDeleteProject = onDeleteProject,
        onShowStats = {
            showStats = true
            isSidebarOpen = false
        },
        onSignOut = onSignOut,
        isOpen = isSidebarOpen,
        onClose = { isSidebarOpen = false },
        content = {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                topBar = {
                    TopAppBar(
                        title = { Text(viewTitle) },
                        navigationIcon = {
                            IconButton(onClick = { isSidebarOpen = true }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "메뉴"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White
                        )
                    )
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    TodoList(
                        todos = filteredTodos,
                        projects = projects,
                        onToggle = onToggleTodo,
                        onUpdate = onUpdateTodo,
                        onDelete = onDeleteTodo,
                        modifier = Modifier.weight(1f)
                    )

                    TodoForm(
                        projects = projects,
                        defaultProjectId = if (currentView == ViewType.PROJECT) {
                            selectedProjectId
                        } else {
                            projects.firstOrNull()?.id ?: ""
                        },
                        onAdd = onAddTodo
                    )
                }

                // Stats Panel
                if (showStats) {
                    StatsPanel(
                        todos = todos,
                        projects = projects,
                        onClose = { showStats = false }
                    )
                }
            }
        }
    )
}

private fun getTodayDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MiniTodoTheme {
        val sampleUser = User(
            id = "1",
            email = "user@example.com",
            username = "user",
            displayName = "홍길동"
        )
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
            )
        )
        val sampleTodos = listOf(
            Todo(
                id = "1",
                userId = "1",
                title = "할 일 1",
                description = "설명",
                projectId = "1",
                priority = 1,
                completed = false,
                dueDate = "2024-01-15",
                createdAt = "2024-01-01"
            ),
            Todo(
                id = "2",
                userId = "1",
                title = "할 일 2",
                projectId = "1",
                priority = 2,
                completed = true,
                createdAt = "2024-01-02"
            )
        )
        
        DashboardScreen(
            user = sampleUser,
            todos = sampleTodos,
            projects = sampleProjects,
            currentView = ViewType.TODAY,
            selectedProjectId = "1",
            onViewChange = { _, _ -> },
            onAddTodo = {},
            onUpdateTodo = { _, _ -> },
            onDeleteTodo = {},
            onToggleTodo = {},
            onAddProject = { _, _ -> },
            onDeleteProject = {},
            onShowStats = {},
            onSignOut = {}
        )
    }
}

