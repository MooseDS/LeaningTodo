package com.example.minitodo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.ViewType
import com.example.minitodo.data.model.User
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
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (user != null) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        color = Red500,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = user.displayName ?: user.username ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "닫기",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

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
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onShowStats),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Neutral700
                            )
                            Text(
                                text = "통계",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Neutral700
                            )
                        }
                        Text(
                            text = "$completedCount/$totalCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                }
            }
            }
        }
    ) {
        content()
    }
}

@Composable
private fun NavigationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Red50 else Color.Transparent,
        contentColor = if (isSelected) Red600 else Neutral700
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun SidebarContentPreview() {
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
        
        ModalDrawerSheet(
            modifier = Modifier.width(320.dp),
            drawerContainerColor = Neutral100,
            drawerContentColor = Neutral900
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = Red500,
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = sampleUser.displayName ?: sampleUser.username ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    IconButton(
                        onClick = {},
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "닫기",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NavigationItem(
                        icon = Icons.Default.CalendarToday,
                        label = "오늘",
                        isSelected = true,
                        onClick = {}
                    )
                    NavigationItem(
                        icon = Icons.Default.Inbox,
                        label = "전체",
                        isSelected = false,
                        onClick = {}
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                ProjectList(
                    projects = sampleProjects,
                    selectedProjectId = "1",
                    currentView = ViewType.PROJECT,
                    onViewChange = { _, _ -> },
                    onAddProject = { _, _ -> },
                    onDeleteProject = {},
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))

                Divider(modifier = Modifier.padding(vertical = 16.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {}),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Neutral700
                            )
                            Text(
                                text = "통계",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Neutral700
                            )
                        }
                        Text(
                            text = "5/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NavigationItemPreview() {
    MiniTodoTheme {
        NavigationItem(
            icon = Icons.Default.CalendarToday,
            label = "오늘",
            isSelected = true,
            onClick = {}
        )
    }
}

