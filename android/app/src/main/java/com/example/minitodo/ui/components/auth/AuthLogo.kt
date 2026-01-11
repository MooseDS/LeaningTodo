package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.Red500
import com.example.minitodo.ui.theme.MiniTodoTheme
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun AuthLogo(
    modifier: Modifier = Modifier,
    iconColor: Color = Color.White,
    backgroundColor: Color = Red500,
    iconSize: androidx.compose.ui.unit.Dp = 32.dp,
    containerSize: androidx.compose.ui.unit.Dp = 64.dp
) {
    Box(
        modifier = modifier
            .size(containerSize)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "로고",
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthLogoPreview() {
    MiniTodoTheme {
        AuthLogo()
    }
}




