package com.example.minitodo.ui.components.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.*

@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    gradientColors: List<Color>,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = gradientColors[0]
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = iconColor
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral600
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = Neutral900
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatCardPreview() {
    MiniTodoTheme {
        StatCard(
            icon = androidx.compose.material.icons.Icons.Default.CheckCircle,
            label = "완료된 할 일",
            value = "5",
            gradientColors = listOf(Red50, Color(0xFFFEE2E2)),
            iconColor = Red600,
            modifier = Modifier.width(150.dp)
        )
    }
}


