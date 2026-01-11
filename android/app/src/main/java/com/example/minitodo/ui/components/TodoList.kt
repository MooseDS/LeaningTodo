package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Neutral400
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun TodoList(
    todos: ImmutableList<Todo>,
    projects: ImmutableList<Project>,
    onToggle: (String) -> Unit,
    onUpdate: (String, Todo) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (todos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "할 일이 없습니다",
                color = Neutral400
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            todos.forEach { todo ->
                TodoItem(
                    todo = todo,
                    projects = projects,
                    onToggle = onToggle,
                    onUpdate = onUpdate,
                    onDelete = onDelete
                )
            }
        }
    }
}

@Preview
@Composable
fun TodoListPreview() {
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
    MiniTodoTheme {
        TodoList(sampleTodos.toImmutableList(), sampleProjects.toImmutableList(), {}, {_,_ -> }, {})
    }
}






