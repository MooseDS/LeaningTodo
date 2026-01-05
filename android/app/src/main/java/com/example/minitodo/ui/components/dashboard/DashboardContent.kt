package com.example.minitodo.ui.components.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.*
import com.example.minitodo.ui.components.TodoForm
import com.example.minitodo.ui.components.TodoList
import com.example.minitodo.ui.theme.MiniTodoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    title: String,
    todos: List<Todo>,
    projects: List<Project>,
    defaultProjectId: String,
    onMenuClick: () -> Unit,
    onToggleTodo: (String) -> Unit,
    onUpdateTodo: (String, Todo) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onAddTodo: (CreateTodoInput) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            DashboardTopBar(
                title = title,
                onMenuClick = onMenuClick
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
                todos = todos,
                projects = projects,
                onToggle = onToggleTodo,
                onUpdate = onUpdateTodo,
                onDelete = onDeleteTodo,
                modifier = Modifier.weight(1f)
            )

            TodoForm(
                projects = projects,
                defaultProjectId = defaultProjectId,
                onAdd = onAddTodo
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardContentPreview() {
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
                completed = false,
                createdAt = "2024-01-02"
            )
        )

        DashboardContent(
            title = "오늘",
            todos = sampleTodos,
            projects = sampleProjects,
            defaultProjectId = "1",
            onMenuClick = {},
            onToggleTodo = {},
            onUpdateTodo = { _, _ -> },
            onDeleteTodo = {},
            onAddTodo = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardContentEmptyPreview() {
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

        DashboardContent(
            title = "전체",
            todos = emptyList(),
            projects = sampleProjects,
            defaultProjectId = "1",
            onMenuClick = {},
            onToggleTodo = {},
            onUpdateTodo = { _, _ -> },
            onDeleteTodo = {},
            onAddTodo = {}
        )
    }
}

