package com.example.minitodo.ui.components.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.data.model.Project
import com.example.minitodo.ui.theme.*
import androidx.core.graphics.toColorInt

data class ProjectStats(
    val project: Project,
    val completed: Int,
    val active: Int,
    val total: Int
)

@Composable
fun ProjectStatItem(
    stats: ProjectStats,
    modifier: Modifier = Modifier
) {
    val progress = if (stats.total > 0) {
        stats.completed.toFloat() / stats.total.toFloat()
    } else {
        0f
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Neutral50
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = Color(stats.project.color.toColorInt()),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = stats.project.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral900
                    )
                }
                Text(
                    text = "${stats.completed}/${stats.total}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral600
                )
            }

            if (stats.total > 0) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color(stats.project.color.toColorInt()),
                    trackColor = Neutral200,
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProjectStatItemPreview() {
    MiniTodoTheme {
        val sampleProject = Project(
            id = "1",
            userId = "1",
            name = "프로젝트 1",
            color = "#EF4444",
            createdAt = "2024-01-01",
            todoCount = 5
        )
        ProjectStatItem(
            stats = ProjectStats(
                project = sampleProject,
                completed = 3,
                active = 2,
                total = 5
            )
        )
    }
}




