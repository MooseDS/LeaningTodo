package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Red500

@Composable
fun AuthSubmitButton(
    mode: AuthMode,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Red500
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White
            )
        } else {
            Text(if (mode == AuthMode.SignIn) "로그인" else "회원가입")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthSubmitButtonSignInPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            mode = AuthMode.SignIn,
            onClick = {},
            enabled = true,
            isLoading = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthSubmitButtonSignUpPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            mode = AuthMode.SignUp,
            onClick = {},
            enabled = true,
            isLoading = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthSubmitButtonLoadingPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            mode = AuthMode.SignIn,
            onClick = {},
            enabled = true,
            isLoading = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}


