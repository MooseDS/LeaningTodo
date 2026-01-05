package com.example.minitodo.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.data.model.*
import com.example.minitodo.ui.components.Sidebar
import com.example.minitodo.ui.components.StatsPanel
import com.example.minitodo.ui.components.dashboard.DashboardContent
import com.example.minitodo.ui.theme.MiniTodoTheme
import java.text.SimpleDateFormat
import java.util.*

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

    val defaultProjectId = remember(currentView, selectedProjectId, projects) {
        if (currentView == ViewType.PROJECT) {
            selectedProjectId
        } else {
            projects.firstOrNull()?.id ?: ""
        }
    }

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
            DashboardContent(
                title = viewTitle,
                todos = filteredTodos,
                projects = projects,
                defaultProjectId = defaultProjectId,
                onMenuClick = { isSidebarOpen = true },
                onToggleTodo = onToggleTodo,
                onUpdateTodo = onUpdateTodo,
                onDeleteTodo = onDeleteTodo,
                onAddTodo = onAddTodo,
                modifier = modifier
            )

            // Stats Panel
            if (showStats) {
                StatsPanel(
                    todos = todos,
                    projects = projects,
                    onClose = { showStats = false }
                )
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

