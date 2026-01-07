package com.example.minitodo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.data.model.Todo
import com.example.minitodo.ui.components.stats.PriorityStatItem
import com.example.minitodo.ui.components.stats.ProjectStatItem
import com.example.minitodo.ui.components.stats.ProjectStats
import com.example.minitodo.ui.components.stats.StatCard
import com.example.minitodo.ui.components.stats.StatsHeader
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Priority1
import com.example.minitodo.ui.theme.Priority2
import com.example.minitodo.ui.theme.Priority3
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Immutable
data class StatsPanelUiState(
    val todos: ImmutableList<Todo>,
    val projects: ImmutableList<Project>
) {
    val totalTodos: Int = todos.size
    val completedTodos: Int = todos.count { it.completed }
    val activeTodos: Int = totalTodos - completedTodos
    val completionRate: Int = if (totalTodos > 0) {
        (completedTodos * 100 / totalTodos)
    } else {
        0
    }

    val priorityStats: Map<Int, Int> = mapOf(
        1 to todos.count { !it.completed && it.priority == 1 },
        2 to todos.count { !it.completed && it.priority == 2 },
        3 to todos.count { !it.completed && it.priority == 3 }
    )

    val projectStats: ImmutableList<ProjectStats> = projects.map { project ->
        val projectTodos = todos.filter { it.projectId == project.id }
        ProjectStats(
            project = project,
            completed = projectTodos.count { it.completed },
            active = projectTodos.count { !it.completed },
            total = projectTodos.size
        )
    }.toImmutableList()
}

@Immutable
data class StatsPanelActions(
    val onClose: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsPanel(
    uiState: StatsPanelUiState,
    actions: StatsPanelActions,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = actions.onClose,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatsHeader(onClose = actions.onClose)

            // Overview Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "완료된 할 일",
                    value = uiState.completedTodos.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.RadioButtonUnchecked,
                    label = "진행 중인 할 일",
                    value = uiState.activeTodos.toString(),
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
                    value = "${uiState.completionRate}%",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    label = "전체 할 일",
                    value = uiState.totalTodos.toString(),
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
                    label = "Priority 1 (높음)",
                    count = uiState.priorityStats[1] ?: 0,
                    color = Priority1
                )
                PriorityStatItem(
                    label = "Priority 2 (중간)",
                    count = uiState.priorityStats[2] ?: 0,
                    color = Priority2
                )
                PriorityStatItem(
                    label = "Priority 3 (낮음)",
                    count = uiState.priorityStats[3] ?: 0,
                    color = Priority3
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
                uiState.projectStats.forEach { stats ->
                    ProjectStatItem(stats = stats)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun StatsPanelPreview() {
    MiniTodoTheme {
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 5),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 3)
        )
        val sampleTodos = listOf(
            Todo("1", "1", "할 일 1", projectId = "1", priority = 1, completed = true, createdAt = "2024-01-01"),
            Todo("2", "1", "할 일 2", projectId = "1", priority = 2, completed = true, createdAt = "2024-01-02"),
            Todo("3", "1", "할 일 3", projectId = "1", priority = 1, completed = false, createdAt = "2024-01-03"),
            Todo("4", "1", "할 일 4", projectId = "2", priority = 3, completed = false, createdAt = "2024-01-04")
        )

        StatsPanel(
            uiState = StatsPanelUiState(
                todos = sampleTodos.toImmutableList(),
                projects = sampleProjects.toImmutableList()
            ),
            actions = StatsPanelActions(onClose = {})
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun StatsPanelDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        val sampleProjects = listOf(
            Project("1", "1", "프로젝트 1", "#EF4444", "2024-01-01", 5),
            Project("2", "1", "프로젝트 2", "#2563EB", "2024-01-02", 3)
        )
        val sampleTodos = listOf(
            Todo("1", "1", "할 일 1", projectId = "1", priority = 1, completed = true, createdAt = "2024-01-01"),
            Todo("2", "1", "할 일 2", projectId = "1", priority = 2, completed = true, createdAt = "2024-01-02"),
            Todo("3", "1", "할 일 3", projectId = "1", priority = 1, completed = false, createdAt = "2024-01-03"),
            Todo("4", "1", "할 일 4", projectId = "2", priority = 3, completed = false, createdAt = "2024-01-04")
        )

        StatsPanel(
            uiState = StatsPanelUiState(
                todos = sampleTodos.toImmutableList(),
                projects = sampleProjects.toImmutableList()
            ),
            actions = StatsPanelActions(onClose = {})
        )
    }
}
