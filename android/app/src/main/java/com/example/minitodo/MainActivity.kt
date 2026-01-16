package com.example.minitodo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.minitodo.data.model.Todo
import com.example.minitodo.data.model.UpdateTodoInput
import com.example.minitodo.ui.screens.AuthScreen
import com.example.minitodo.ui.screens.DashboardActions
import com.example.minitodo.ui.screens.DashboardScreen
import com.example.minitodo.ui.screens.DashboardUiState
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiniTodoTheme {
                MiniTodoApp(viewModel)
            }
        }
    }
}

@Composable
fun MiniTodoApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading && uiState.user == null) {
        // Show a loading screen only on initial startup
    } else if (uiState.user == null) {
        AuthScreen(
            onSignIn = viewModel::signIn,
            onSignUp = viewModel::signUp,
            onGoogleSignIn = { /* TODO */ }
        )
    } else {
        val dashboardUiState =
            remember(uiState.user, uiState.todos, uiState.projects, uiState.currentView, uiState.selectedProjectId) {
                DashboardUiState(
                    user = uiState.user,
                    todos = uiState.todos,
                    projects = uiState.projects,
                    currentView = uiState.currentView,
                    selectedProjectId = uiState.selectedProjectId
                )
            }

        // 2. 액션 객체를 remember로 최적화 (viewModel은 고정이므로 1회만 생성)
        val dashboardActions = remember(viewModel) {
            DashboardActions(
                onViewChange = viewModel::onViewChange,
                onAddTodo = { todoInput ->
                    // 람다 내부에서 최신 uiState를 참조하도록 함
                    viewModel.uiState.value.user?.id?.let {
                        viewModel.addTodo(todoInput.copy(userId = it))
                    }
                },
                onUpdateTodo = { id, todo ->
                    viewModel.updateTodo(id, todo.toUpdateInput())
                },
                onDeleteTodo = viewModel::deleteTodo,
                onToggleTodo = { id ->
                    val todo = viewModel.uiState.value.todos.find { it.id == id }
                    if (todo != null) {
                        viewModel.toggleTodo(id, !todo.completed)
                    }
                },
                onAddProject = viewModel::addProject,
                onDeleteProject = viewModel::deleteProject,
                onShowStats = { /* TODO */ },
                onSignOut = viewModel::signOut
            )
        }
        DashboardScreen(
            uiState = dashboardUiState,
            actions = dashboardActions
        )
    }
}

fun Todo.toUpdateInput() = UpdateTodoInput(
    title = title,
    description = description,
    projectId = projectId,
    priority = priority,
    completed = completed,
    dueDate = dueDate
)