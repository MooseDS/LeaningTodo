package com.example.minitodo.ui.components.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.*
import com.example.minitodo.utils.Constants

@Composable
fun AddProjectForm(
    onAdd: (String, String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var newProjectName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(Constants.PROJECT_COLORS[0]) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = newProjectName,
                onValueChange = { newProjectName = it },
                label = { Text("프로젝트 이름") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("프로젝트 이름") }
            )

            // Color Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Constants.PROJECT_COLORS.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(color = color, shape = CircleShape)
                            .clickable { selectedColor = color }
                            .then(
                                if (selectedColor == color) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (newProjectName.trim().isNotEmpty()) {
                            onAdd(
                                newProjectName.trim(),
                                Constants.colorToHex(selectedColor)
                            )
                            newProjectName = ""
                            selectedColor = Constants.PROJECT_COLORS[0]
                        }
                    },
                    enabled = newProjectName.trim().isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red500
                    )
                ) {
                    Text("추가")
                }
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("취소")
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun AddProjectFormPreview() {
    MiniTodoTheme {
        AddProjectForm(
            onAdd = {_, _ -> },
            onCancel = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun AddProjectFormDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AddProjectForm(
            onAdd = {_, _ -> },
            onCancel = {}
        )
    }
}


