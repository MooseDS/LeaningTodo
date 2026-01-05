package com.example.minitodo.ui.components.dashboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.ui.theme.MiniTodoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(
    title: String,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "메뉴"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        ),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun DashboardTopBarPreview() {
    MiniTodoTheme {
        DashboardTopBar(
            title = "오늘",
            onMenuClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardTopBarProjectPreview() {
    MiniTodoTheme {
        DashboardTopBar(
            title = "프로젝트 1",
            onMenuClick = {}
        )
    }
}


