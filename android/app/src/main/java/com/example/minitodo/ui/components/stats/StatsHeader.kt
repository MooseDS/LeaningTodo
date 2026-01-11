package com.example.minitodo.ui.components.stats

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.ui.theme.MiniTodoTheme

@Composable
fun StatsHeader(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "통계",
            style = MaterialTheme.typography.headlineMedium
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "닫기"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatsHeaderPreview() {
    MiniTodoTheme {
        StatsHeader(onClose = {})
    }
}




