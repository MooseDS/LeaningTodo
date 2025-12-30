package com.example.minitodo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.data.model.*
import com.example.minitodo.ui.screens.AuthScreen
import com.example.minitodo.ui.screens.DashboardScreen
import com.example.minitodo.ui.theme.MiniTodoTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiniTodoTheme {
                MiniTodoApp()
            }
        }
    }
}

@Composable
fun MiniTodoApp() {
    // 임시 상태 관리 (나중에 ViewModel로 이동)
    var user by remember { mutableStateOf<User?>(null) }
    var todos by remember { mutableStateOf<List<Todo>>(emptyList()) }
    var projects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var currentView by remember { mutableStateOf<ViewType>(ViewType.TODAY) }
    var selectedProjectId by remember { mutableStateOf<String>("") }
    var isLoading by remember { mutableStateOf(true) }

    // 초기화
    LaunchedEffect(Unit) {
        // TODO: 실제 인증 및 데이터 로드
        isLoading = false
    }

    if (isLoading) {
        // Loading screen
    } else if (user == null) {
        AuthScreen(
            onSignIn = { email, password ->
                // TODO: 실제 로그인 로직
                user = User(
                    id = "temp",
                    email = email,
                    username = "User"
                )
            },
            onSignUp = { email, password, nickname ->
                // TODO: 실제 회원가입 로직
                user = User(
                    id = "temp",
                    email = email,
                    username = nickname
                )
            },
            onGoogleSignIn = {
                // TODO: 구글 로그인 로직
            }
        )
    } else {
        DashboardScreen(
            user = user,
            todos = todos,
            projects = projects,
            currentView = currentView,
            selectedProjectId = selectedProjectId,
            onViewChange = { view, projectId ->
                currentView = view
                if (projectId != null) {
                    selectedProjectId = projectId
                }
            },
            onAddTodo = { todoInput ->
                // TODO: 실제 추가 로직
                val newTodo = Todo(
                    id = UUID.randomUUID().toString(),
                    userId = user?.id ?: "",
                    title = todoInput.title,
                    description = todoInput.description,
                    projectId = todoInput.projectId,
                    priority = todoInput.priority,
                    completed = todoInput.completed,
                    dueDate = todoInput.dueDate,
                    createdAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                )
                todos = todos + newTodo
            },
            onUpdateTodo = { id, updatedTodo ->
                // TODO: 실제 업데이트 로직
                todos = todos.map { if (it.id == id) updatedTodo else it }
            },
            onDeleteTodo = { id ->
                // TODO: 실제 삭제 로직
                todos = todos.filter { it.id != id }
            },
            onToggleTodo = { id ->
                // TODO: 실제 토글 로직
                todos = todos.map { 
                    if (it.id == id) it.copy(completed = !it.completed) else it 
                }
            },
            onAddProject = { name, color ->
                // TODO: 실제 프로젝트 추가 로직
                val newProject = Project(
                    id = UUID.randomUUID().toString(),
                    userId = user?.id ?: "",
                    name = name,
                    color = color,
                    createdAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                    todoCount = 0
                )
                projects = projects + newProject
            },
            onDeleteProject = { id ->
                // TODO: 실제 프로젝트 삭제 로직
                projects = projects.filter { it.id != id }
                if (selectedProjectId == id) {
                    selectedProjectId = ""
                    currentView = ViewType.ALL
                }
            },
            onShowStats = {
                // Stats panel은 DashboardScreen 내부에서 처리
            },
            onSignOut = {
                user = null
                todos = emptyList()
                projects = emptyList()
                currentView = ViewType.TODAY
                selectedProjectId = ""
            }
        )
    }
}

@Preview
@Composable
fun MiniTodoAppPreview() {
    MiniTodoTheme {
        MiniTodoApp()
    }
}