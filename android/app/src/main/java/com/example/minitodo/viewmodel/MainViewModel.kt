package com.example.minitodo.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minitodo.data.model.CreateTodoInput
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.data.model.UpdateTodoCompleted
import com.example.minitodo.data.model.UpdateTodoInput
import com.example.minitodo.data.model.User
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.di.SupabaseModule
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import jakarta.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val user: User? = null,
    val todos: ImmutableList<Todo> = persistentListOf(),
    val projects: ImmutableList<Project> = persistentListOf(),
    val currentView: ViewType = ViewType.TODAY,
    val selectedProjectId: String = "",
    val isLoading: Boolean = true,
    val authError: String? = null,
    val dataError: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val supabase: SupabaseClient
) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            // sessionStatus Flow를 구독하여 로그인 상태 변화를 감지
            supabase.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        val userId = status.session.user?.id
                        if (userId != null) {
                            fetchUserDataAndInitialize(userId)
                        }
                    }
                    is SessionStatus.NotAuthenticated -> {
                        _uiState.update { it.copy(user = null, isLoading = false) }
                    }
                    else -> {}
                }
            }
        }
    }

    private fun fetchUserDataAndInitialize(userId: String) {
        viewModelScope.launch {
            try {
                val user = supabase.postgrest.from("profiles").select {
                    filter { eq("id", userId) }
                }.decodeSingleOrNull<User>()

                _uiState.update { it.copy(user = user) }
                if (user != null) {
                    getTodos()
                    getProjects()
                }
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = "데이터 로딩 실패: ${e.message}", isLoading = false) }
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            try {
                supabase.auth.signInWith(Email) { this.email = email; this.password = password }
            } catch (e: Exception) {
                _uiState.update { it.copy(authError = e.message, isLoading = false) }
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            try {
                supabase.auth.signUpWith(Email) { this.email = email; this.password = password }
            } catch (e: Exception) {
                _uiState.update { it.copy(authError = e.message, isLoading = false) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            supabase.auth.signOut()
            _uiState.value = MainUiState(isLoading = false)
        }
    }

    fun onViewChange(viewType: ViewType, projectId: String?) {
        _uiState.update { it.copy(currentView = viewType, selectedProjectId = projectId ?: "") }
    }

    fun getTodos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val todos = supabase.postgrest.from("todos").select().decodeList<Todo>()
                _uiState.update { it.copy(todos = todos.toImmutableList(), isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message, isLoading = false) }
            }
        }
    }

    fun getProjects() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val projects = supabase.postgrest.from("projects").select().decodeList<Project>()
                _uiState.update { it.copy(projects = projects.toImmutableList(), isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message, isLoading = false) }
            }
        }
    }

    fun addTodo(input: CreateTodoInput) {
        viewModelScope.launch {
            try {
                val newTodo = supabase.postgrest.from("todos").insert(input){select()}.decodeSingle<Todo>()
                _uiState.update { it.copy(todos = (it.todos + newTodo).toImmutableList()) }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message) }
            }
        }
    }

    fun updateTodo(id: String, input: UpdateTodoInput) {
        viewModelScope.launch {
            try {
                val updatedTodo = supabase.postgrest.from("todos").update(input) {
                    filter { eq("id", id) }
                    select()
                }.decodeSingle<Todo>()
                _uiState.update { state ->
                    val newTodos = state.todos.map { if (it.id == id) updatedTodo else it }
                    state.copy(todos = newTodos.toImmutableList())
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message) }
            }
        }
    }

    fun deleteTodo(id: String) {
        viewModelScope.launch {
            try {
                supabase.postgrest.from("todos").delete {
                    filter { eq("id", id) }
                }
                _uiState.update { state ->
                    val newTodos = state.todos.filter { it.id != id }
                    state.copy(todos = newTodos.toImmutableList())
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message) }
            }
        }
    }

    fun toggleTodo(id: String, completed: Boolean) {
        viewModelScope.launch {
            try {
                val updatedTodo = supabase.postgrest.from("todos")
                    .update(UpdateTodoCompleted(completed)) {
                    filter { eq("id", id) }
                    select()
                }.decodeSingle<Todo>()
                _uiState.update { state ->
                    val newTodos = state.todos.map { if (it.id == id) updatedTodo else it }
                    state.copy(todos = newTodos.toImmutableList())
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message) }
            }
        }
    }

    fun addProject(name: String, color: String) {
        viewModelScope.launch {
            _uiState.value.user?.id?.let {
                try {
                    val newProject = supabase.postgrest.from("projects").insert(mapOf(
                        "name" to name,
                        "color" to color,
                        "user_id" to it
                    )){
                        select()
                    }.decodeSingle<Project>()
                    _uiState.update { state ->
                        state.copy(projects = (state.projects + newProject).toImmutableList())
                    }
                } catch (e: Exception) {
                    _uiState.update { state -> state.copy(dataError = e.message) }
                }
            }
        }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            try {
                supabase.postgrest.from("projects").delete { filter { eq("id", id) } }
                _uiState.update { state ->
                    val newProjects = state.projects.filter { it.id != id }
                    if (state.selectedProjectId == id) {
                        state.copy(projects = newProjects.toImmutableList(), currentView = ViewType.ALL)
                    } else {
                        state.copy(projects = newProjects.toImmutableList())
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.message) }
            }
        }
    }
}
