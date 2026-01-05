package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.ui.components.stats.PriorityStatItem
import com.example.minitodo.ui.components.stats.ProjectStatItem
import com.example.minitodo.ui.components.stats.ProjectStats
import com.example.minitodo.ui.components.stats.StatCard
import com.example.minitodo.ui.components.stats.StatsHeader
import com.example.minitodo.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsPanel(
    todos: List<Todo>,
    projects: List<Project>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalTodos = todos.size
    val completedTodos = todos.count { it.completed }
    val activeTodos = totalTodos - completedTodos
    val completionRate = if (totalTodos > 0) {
        (completedTodos * 100 / totalTodos)
    } else {
        0
    }

    val priorityStats = mapOf(
        1 to todos.count { !it.completed && it.priority == 1 },
        2 to todos.count { !it.completed && it.priority == 2 },
        3 to todos.count { !it.completed && it.priority == 3 }
    )

    val projectStats = projects.map { project ->
        val projectTodos = todos.filter { it.projectId == project.id }
        ProjectStats(
            project = project,
            completed = projectTodos.count { it.completed },
            active = projectTodos.count { !it.completed },
            total = projectTodos.size
        )
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatsHeader(onClose = onClose)

            // Overview Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "완료된 할 일",
                    value = completedTodos.toString(),
                    gradientColors = listOf(Red50, Color(0xFFFEE2E2)),
                    iconColor = Red600,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.RadioButtonUnchecked,
                    label = "진행 중인 할 일",
                    value = activeTodos.toString(),
                    gradientColors = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE)),
                    iconColor = Blue600,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = "완료율",
                    value = "$completionRate%",
                    gradientColors = listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7)),
                    iconColor = Color(0xFF22C55E),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "전체 할 일",
                    value = totalTodos.toString(),
                    gradientColors = listOf(Color(0xFFFAF5FF), Color(0xFFF3E8FF)),
                    iconColor = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )
            }

            // Priority Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "우선순위별 할 일",
                    style = MaterialTheme.typography.titleMedium
                )
                PriorityStatItem(
                    priority = 1,
                    label = "Priority 1 (높음)",
                    count = priorityStats[1] ?: 0,
                    color = Priority1,
                    backgroundColor = Red50
                )
                PriorityStatItem(
                    priority = 2,
                    label = "Priority 2 (중간)",
                    count = priorityStats[2] ?: 0,
                    color = Priority2,
                    backgroundColor = Color(0xFFFFEDE5)
                )
                PriorityStatItem(
                    priority = 3,
                    label = "Priority 3 (낮음)",
                    count = priorityStats[3] ?: 0,
                    color = Priority3,
                    backgroundColor = Color(0xFFEFF6FF)
                )
            }

            // Project Stats
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "프로젝트별 할 일",
                    style = MaterialTheme.typography.titleMedium
                )
                projectStats.forEach { stats ->
                    ProjectStatItem(stats = stats)
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun StatsPanelPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project(
                id = "1",
                userId = "1",
                name = "프로젝트 1",
                color = "#EF4444",
                createdAt = "2024-01-01",
                todoCount = 5
            ),
            Project(
                id = "2",
                userId = "1",
                name = "프로젝트 2",
                color = "#2563EB",
                createdAt = "2024-01-02",
                todoCount = 3
            )
        )
        val sampleTodos = listOf(
            Todo(
                id = "1",
                userId = "1",
                title = "할 일 1",
                projectId = "1",
                priority = 1,
                completed = true,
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
            ),
            Todo(
                id = "3",
                userId = "1",
                title = "할 일 3",
                projectId = "1",
                priority = 1,
                completed = false,
                createdAt = "2024-01-03"
            ),
            Todo(
                id = "4",
                userId = "1",
                title = "할 일 4",
                projectId = "2",
                priority = 3,
                completed = false,
                createdAt = "2024-01-04"
            )
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatsHeader(onClose = {})

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "완료된 할 일",
                    value = "2",
                    gradientColors = listOf(Red50, Color(0xFFFEE2E2)),
                    iconColor = Red600,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.RadioButtonUnchecked,
                    label = "진행 중인 할 일",
                    value = "2",
                    gradientColors = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE)),
                    iconColor = Blue600,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = "완료율",
                    value = "50%",
                    gradientColors = listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7)),
                    iconColor = Color(0xFF22C55E),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "전체 할 일",
                    value = "4",
                    gradientColors = listOf(Color(0xFFFAF5FF), Color(0xFFF3E8FF)),
                    iconColor = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "우선순위별 할 일",
                    style = MaterialTheme.typography.titleMedium
                )
                PriorityStatItem(
                    priority = 1,
                    label = "Priority 1 (높음)",
                    count = 1,
                    color = Priority1,
                    backgroundColor = Red50
                )
                PriorityStatItem(
                    priority = 2,
                    label = "Priority 2 (중간)",
                    count = 1,
                    color = Priority2,
                    backgroundColor = Color(0xFFFFEDE5)
                )
                PriorityStatItem(
                    priority = 3,
                    label = "Priority 3 (낮음)",
                    count = 1,
                    color = Priority3,
                    backgroundColor = Color(0xFFEFF6FF)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "프로젝트별 할 일",
                    style = MaterialTheme.typography.titleMedium
                )
                ProjectStatItem(
                    stats = ProjectStats(
                        project = sampleProjects[0],
                        completed = 2,
                        active = 1,
                        total = 3
                    )
                )
                ProjectStatItem(
                    stats = ProjectStats(
                        project = sampleProjects[1],
                        completed = 0,
                        active = 1,
                        total = 1
                    )
                )
            }
        }
    }
}


