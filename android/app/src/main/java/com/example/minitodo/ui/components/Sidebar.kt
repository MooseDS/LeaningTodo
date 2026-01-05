package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.data.model.User
import com.example.minitodo.ui.components.sidebar.NavigationItem
import com.example.minitodo.ui.components.sidebar.SidebarHeader
import com.example.minitodo.ui.components.sidebar.StatsButton
import com.example.minitodo.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sidebar(
    user: User?,
    projects: List<Project>,
    currentView: ViewType,
    selectedProjectId: String,
    completedCount: Int,
    totalCount: Int,
    onViewChange: (ViewType, String?) -> Unit,
    onAddProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onShowStats: () -> Unit,
    onSignOut: () -> Unit,
    isOpen: Boolean,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(
        initialValue = if (isOpen) DrawerValue.Open else DrawerValue.Closed
    )
    
    LaunchedEffect(isOpen) {
        if (isOpen) {
            drawerState.open()
        } else {
            drawerState.close()
        }
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = modifier.width(320.dp),
                drawerContainerColor = Neutral100,
                drawerContentColor = Neutral900
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(24.dp)
                ) {
                    SidebarHeader(
                        user = user,
                        onClose = onClose
                    )

                    // Navigation
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NavigationItem(
                            icon = Icons.Default.CalendarToday,
                            label = "오늘",
                            isSelected = currentView == ViewType.TODAY,
                            onClick = { onViewChange(ViewType.TODAY, null) }
                        )
                        NavigationItem(
                            icon = Icons.Default.Inbox,
                            label = "전체",
                            isSelected = currentView == ViewType.ALL,
                            onClick = { onViewChange(ViewType.ALL, null) }
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Project List
                    ProjectList(
                        projects = projects,
                        selectedProjectId = selectedProjectId,
                        currentView = currentView,
                        onViewChange = onViewChange,
                        onAddProject = onAddProject,
                        onDeleteProject = onDeleteProject,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Stats Button
                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                    StatsButton(
                        completedCount = completedCount,
                        totalCount = totalCount,
                        onClick = onShowStats
                    )
                }
            }
        }
    ) {
        content()
    }
}



