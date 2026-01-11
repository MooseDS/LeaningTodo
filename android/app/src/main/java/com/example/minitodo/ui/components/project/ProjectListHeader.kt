package com.example.minitodo.ui.components.project

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.*

@Composable
fun ProjectListHeader(
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.clickable { onExpandToggle() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Neutral600
            )
            Text(
                text = "프로젝트",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral600
            )
        }
        IconButton(
            onClick = onAddClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "프로젝트 추가",
                modifier = Modifier.size(16.dp),
                tint = Neutral500
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProjectListHeaderExpandedPreview() {
    MiniTodoTheme {
        ProjectListHeader(
            isExpanded = true,
            onExpandToggle = {},
            onAddClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProjectListHeaderCollapsedPreview() {
    MiniTodoTheme {
        ProjectListHeader(
            isExpanded = false,
            onExpandToggle = {},
            onAddClick = {}
        )
    }
}




