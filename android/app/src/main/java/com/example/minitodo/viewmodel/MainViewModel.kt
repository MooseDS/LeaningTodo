package com.example.minitodo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minitodo.data.model.CreateTodoInput
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.data.model.UpdateTodoCompleted
import com.example.minitodo.data.model.UpdateTodoInput
import com.example.minitodo.data.model.User
import com.example.minitodo.data.model.ViewType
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
            _uiState.update { it.copy(isLoading = true, dataError = null) } // 로딩 시작 및 에러 초기화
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
            }
        }
    }

    fun refresh() {
        val userId = supabase.auth.currentSessionOrNull()?.user?.id
        if (userId != null) {
            _uiState.update { it.copy(dataError = null) } // 에러 상태 초기화
            fetchUserDataAndInitialize(userId)
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            try {
                supabase.auth.signInWith(Email) { this.email = email; this.password = password }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            try {
                supabase.auth.signUpWith(Email) { this.email = email; this.password = password }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
            }
        }
    }

    fun addTodo(input: CreateTodoInput) {
        viewModelScope.launch {
            try {
                val newTodo = supabase.postgrest.from("todos").insert(input){select()}.decodeSingle<Todo>()
                _uiState.update { it.copy(todos = (it.todos + newTodo).toImmutableList()) }
            } catch (e: Exception) {
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
            }
        }
    }

    fun toggleTodo(id: String, completed: Boolean) {
        viewModelScope.launch {
            // 1. 기존 상태 백업 (롤백용)
            val previousTodos = _uiState.value.todos

            // 2. 낙관적 업데이트: 서버 응답 전 UI 상태를 먼저 변경
            _uiState.update { state ->
                val updatedTodos = state.todos.map {
                    if (it.id == id) it.copy(completed = completed) else it
                }
                state.copy(todos = updatedTodos.toImmutableList())
            }
            try {
                // 3. 서버 업데이트 수행
                val updatedTodo = supabase.postgrest.from("todos")
                    .update(UpdateTodoCompleted(completed)) {
                    filter { eq("id", id) }
                    select()
                }.decodeSingleOrNull<Todo>()
                // 4. 서버 응답이 성공하면 최신 데이터로 다시 맞춤 (ID 등이 서버에서 바뀔 경우 대비)
                if (updatedTodo != null) {
                    _uiState.update { state ->
                        val finalTodos = state.todos.map { if (it.id == id) updatedTodo else it }
                        state.copy(todos = finalTodos.toImmutableList())
                    }
                }
            } catch (e: Exception) {
                // 5. 실패 시 롤백: 이전 상태로 되돌리고 에러 메시지 표시
                _uiState.update { state ->
                    state.copy(
                        todos = previousTodos,
                        dataError = e.toUserFriendlyMessage(),
                        isLoading = false
                    )
                }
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
                    _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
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
                _uiState.update { it.copy(dataError = e.toUserFriendlyMessage(), isLoading = false) }
            }
        }
    }

    private fun Exception.toUserFriendlyMessage(): String {
        return when (this) {
            // 1. 네트워크 및 연결 관련 에러
            is io.ktor.client.network.sockets.ConnectTimeoutException,
            is java.net.UnknownHostException,
            is io.ktor.client.plugins.HttpRequestTimeoutException ->
                "네트워크 연결이 원활하지 않습니다. 인터넷 설정을 확인해주세요."

            // 2. Supabase Auth 관련 에러 (로그인 실패, 토큰 만료 등)
            is io.github.jan.supabase.exceptions.HttpRequestException ->
                "서버와의 통신이 원활하지 않습니다."

            // 4. HTTP 상태 코드별 처리 (더 세밀한 제어가 필요한 경우)
            is io.ktor.client.plugins.ResponseException -> {
                when (this.response.status.value) {
                    401 -> "인증 세션이 만료되었습니다."
                    403 -> "해당 작업에 대한 권한이 없습니다."
                    429 -> "너무 많은 요청이 발생했습니다. 잠시 후 다시 시도해주세요."
                    500, 503 -> "서버 점검 중입니다. 이용에 불편을 드려 죄송합니다."
                    else -> "서버 응답 오류가 발생했습니다 (${this.response.status.value})."
                }
            }

            // 5. 기타 예외
            else -> "알 수 없는 오류가 발생했습니다. 잠시 후 다시 시도해주세요."
        }
    }
}
