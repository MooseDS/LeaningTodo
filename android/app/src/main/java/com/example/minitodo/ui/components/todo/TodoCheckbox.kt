package com.example.minitodo.ui.components.todo

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.*

@Composable
fun TodoCheckbox(
    isCompleted: Boolean,
    priorityColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(24.dp)
    ) {
        Icon(
            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = if (isCompleted) "완료됨" else "완료 안됨",
            tint = priorityColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TodoCheckboxCompletedPreview() {
    MiniTodoTheme {
        TodoCheckbox(
            isCompleted = true,
            priorityColor = Priority1,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TodoCheckboxUncompletedPreview() {
    MiniTodoTheme {
        TodoCheckbox(
            isCompleted = false,
            priorityColor = Priority2,
            onClick = {}
        )
    }
}




