package com.example.minitodo.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.data.model.CreateTodoInput
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.data.model.User
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.ui.components.Sidebar
import com.example.minitodo.ui.components.SidebarActions
import com.example.minitodo.ui.components.SidebarUiState
import com.example.minitodo.ui.components.StatsPanel
import com.example.minitodo.ui.components.StatsPanelActions
import com.example.minitodo.ui.components.StatsPanelUiState
import com.example.minitodo.ui.components.dashboard.DashboardContent
import com.example.minitodo.ui.components.dashboard.DashboardContentActions
import com.example.minitodo.ui.components.dashboard.DashboardContentUiState
import com.example.minitodo.ui.theme.MiniTodoTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class DashboardUiState(
    val user: User?,
    val todos: ImmutableList<Todo>,
    val projects: ImmutableList<Project>,
    val currentView: ViewType,
    val selectedProjectId: String
)

@Immutable
data class DashboardActions(
    val onViewChange: (ViewType, String?) -> Unit,
    val onAddTodo: (CreateTodoInput) -> Unit,
    val onUpdateTodo: (String, Todo) -> Unit,
    val onDeleteTodo: (String) -> Unit,
    val onToggleTodo: (String) -> Unit,
    val onAddProject: (String, String) -> Unit,
    val onDeleteProject: (String) -> Unit,
    val onShowStats: () -> Unit,
    val onSignOut: () -> Unit
)

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    actions: DashboardActions,
    modifier: Modifier = Modifier
) {
    // Local UI state
    var isSidebarOpen by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }

    // Derived states with remember for recomposition optimization
    val filteredTodos = remember(uiState.todos, uiState.currentView, uiState.selectedProjectId) {
        val today = getTodayDate()
        when (uiState.currentView) {
            ViewType.TODAY -> uiState.todos.filter {
                !it.completed && (it.dueDate == today || it.dueDate == null)
            }.toImmutableList()
            ViewType.ALL -> uiState.todos.filter { !it.completed }.toImmutableList()
            ViewType.PROJECT -> uiState.todos.filter {
                it.projectId == uiState.selectedProjectId && !it.completed
            }.toImmutableList()
        }
    }

    val viewTitle = remember(uiState.currentView, uiState.selectedProjectId, uiState.projects) {
        when (uiState.currentView) {
            ViewType.TODAY -> "오늘"
            ViewType.ALL -> "전체"
            ViewType.PROJECT -> uiState.projects.find { it.id == uiState.selectedProjectId }?.name ?: "프로젝트"
        }
    }

    val completedCount = remember(uiState.todos) {
        uiState.todos.count { it.completed }
    }

    val defaultProjectId = remember(uiState.currentView, uiState.selectedProjectId, uiState.projects) {
        if (uiState.currentView == ViewType.PROJECT) {
            uiState.selectedProjectId
        } else {
            uiState.projects.firstOrNull()?.id ?: ""
        }
    }

    // Sidebar UiState and Actions
    val sidebarUiState = remember(
        uiState.user,
        uiState.projects,
        uiState.currentView,
        uiState.selectedProjectId,
        completedCount,
        uiState.todos.size
    ) {
        SidebarUiState(
            user = uiState.user,
            projects = uiState.projects,
            currentView = uiState.currentView,
            selectedProjectId = uiState.selectedProjectId,
            completedCount = completedCount,
            totalCount = uiState.todos.size
        )
    }

    val sidebarActions = remember(actions) {
        SidebarActions(
            onViewChange = { view, projectId ->
                actions.onViewChange(view, projectId)
                isSidebarOpen = false
            },
            onAddProject = actions.onAddProject,
            onDeleteProject = actions.onDeleteProject,
            onShowStats = {
                showStats = true
                isSidebarOpen = false
            },
            onSignOut = actions.onSignOut,
            onClose = { isSidebarOpen = false }
        )
    }

    // DashboardContent UiState and Actions
    val dashboardContentUiState = remember(
        viewTitle,
        filteredTodos,
        uiState.projects,
        defaultProjectId
    ) {
        DashboardContentUiState(
            title = viewTitle,
            todos = filteredTodos,
            projects = uiState.projects,
            defaultProjectId = defaultProjectId
        )
    }

    val dashboardContentActions = remember(actions) {
        DashboardContentActions(
            onMenuClick = { isSidebarOpen = true },
            onToggleTodo = actions.onToggleTodo,
            onUpdateTodo = actions.onUpdateTodo,
            onDeleteTodo = actions.onDeleteTodo,
            onAddTodo = actions.onAddTodo
        )
    }

    // StatsPanel UiState
    val statsPanelUiState = remember(uiState.todos, uiState.projects) {
        StatsPanelUiState(
            todos = uiState.todos,
            projects = uiState.projects
        )
    }

    val statsPanelActions = remember {
        StatsPanelActions(
            onClose = { showStats = false }
        )
    }

    Sidebar(
        uiState = sidebarUiState,
        actions = sidebarActions,
        isOpen = isSidebarOpen,
        content = {
            DashboardContent(
                uiState = dashboardContentUiState,
                actions = dashboardContentActions,
                modifier = modifier
            )

            // Stats Panel
            if (showStats) {
                StatsPanel(
                    uiState = statsPanelUiState,
                    actions = statsPanelActions
                )
            }
        }
    )
}

private fun getTodayDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}

@Preview(showBackground = true, name = "Light Mode")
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
            uiState = DashboardUiState(
                user = sampleUser,
                todos = sampleTodos.toImmutableList(),
                projects = sampleProjects.toImmutableList(),
                currentView = ViewType.TODAY,
                selectedProjectId = "1"
            ),
            actions = DashboardActions(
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
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun DashboardScreenDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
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
            uiState = DashboardUiState(
                user = sampleUser,
                todos = sampleTodos.toImmutableList(),
                projects = sampleProjects.toImmutableList(),
                currentView = ViewType.TODAY,
                selectedProjectId = "1"
            ),
            actions = DashboardActions(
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
        )
    }
}
