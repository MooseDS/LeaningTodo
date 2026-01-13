package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.User
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.ui.components.sidebar.NavigationItem
import com.example.minitodo.ui.components.sidebar.SidebarHeader
import com.example.minitodo.ui.components.sidebar.StatsButton
import com.example.minitodo.ui.theme.MiniTodoTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Immutable
data class SidebarUiState(
    val user: User?,
    val projects: ImmutableList<Project>,
    val currentView: ViewType,
    val selectedProjectId: String,
    val completedCount: Int,
    val totalCount: Int
)

@Immutable
data class SidebarActions(
    val onViewChange: (ViewType, String?) -> Unit,
    val onAddProject: (String, String) -> Unit,
    val onDeleteProject: (String) -> Unit,
    val onShowStats: () -> Unit,
    val onSignOut: () -> Unit,
    val onClose: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sidebar(
    uiState: SidebarUiState,
    actions: SidebarActions,
    isOpen: Boolean,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. drawerState 설정에 confirmValueChange 추가
    val drawerState = rememberDrawerState(
        initialValue = if (isOpen) DrawerValue.Open else DrawerValue.Closed,
        confirmStateChange = { newValue ->
            // 드래그나 외부 클릭으로 닫히려고 할 때 (Closed 상태로 변할 때)
            if (newValue == DrawerValue.Closed) {
                actions.onClose() // 상위 상태를 false로 변경하도록 호출
            }
            true // 상태 변경을 허용함
        }
    )

    // 2. isOpen 값에 따라 사이드바를 강제로 열고 닫음
    LaunchedEffect(isOpen) {
        if (isOpen && drawerState.isClosed) {
            drawerState.open()
        } else if (!isOpen && drawerState.isOpen) {
            drawerState.close()
        }
    }


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = modifier.width(320.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(24.dp)
                ) {
                    SidebarHeader(
                        user = uiState.user,
                        onClose = actions.onClose
                    )

                    // Navigation
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NavigationItem(
                            icon = Icons.Default.CalendarToday,
                            label = "오늘",
                            isSelected = uiState.currentView == ViewType.TODAY,
                            onClick = { actions.onViewChange(ViewType.TODAY, null) }
                        )
                        NavigationItem(
                            icon = Icons.Default.Inbox,
                            label = "전체",
                            isSelected = uiState.currentView == ViewType.ALL,
                            onClick = { actions.onViewChange(ViewType.ALL, null) }
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Project List
                    ProjectList(
                        projects = uiState.projects,
                        selectedProjectId = uiState.selectedProjectId,
                        currentView = uiState.currentView,
                        onViewChange = actions.onViewChange,
                        onAddProject = actions.onAddProject,
                        onDeleteProject = actions.onDeleteProject,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Stats Button
                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                    StatsButton(
                        completedCount = uiState.completedCount,
                        totalCount = uiState.totalCount,
                        onClick = actions.onShowStats
                    )
                }
            }
        }
    ) {
        content()
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun SidebarPreview() {
    MiniTodoTheme {
        val sampleUser = User("1", "user@example.com", "User", "홍길동")
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 3),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 2)
        )
        Sidebar(
            uiState = SidebarUiState(
                user = sampleUser,
                projects = sampleProjects.toImmutableList(),
                currentView = ViewType.TODAY,
                selectedProjectId = "1",
                completedCount = 5,
                totalCount = 10
            ),
            actions = SidebarActions(
                onViewChange = { _, _ -> },
                onAddProject = { _, _ -> },
                onDeleteProject = {},
                onShowStats = {},
                onSignOut = {},
                onClose = {}
            ),
            isOpen = true,
            content = { Box(Modifier.fillMaxSize()) }
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun SidebarDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        val sampleUser = User("1", "user@example.com", "User", "홍길동")
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 3),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 2)
        )
        Sidebar(
            uiState = SidebarUiState(
                user = sampleUser,
                projects = sampleProjects.toImmutableList(),
                currentView = ViewType.TODAY,
                selectedProjectId = "1",
                completedCount = 5,
                totalCount = 10
            ),
            actions = SidebarActions(
                onViewChange = { _, _ -> },
                onAddProject = { _, _ -> },
                onDeleteProject = {},
                onShowStats = {},
                onSignOut = {},
                onClose = {}
            ),
            isOpen = true,
            content = { Box(Modifier.fillMaxSize()) }
        )
    }
}
