package com.example.minitodo.ui.components.auth

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Red600

@Immutable
data class AuthModeToggleUiState(
    val mode: AuthMode
)

@Composable
fun AuthModeToggle(
    uiState: AuthModeToggleUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = if (uiState.mode == AuthMode.SignIn) {
                "계정이 없으신가요? 회원가입"
            } else {
                "이미 계정이 있으신가요? 로그인"
            },
            color = Red600
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthModeToggleSignInPreview() {
    MiniTodoTheme {
        AuthModeToggle(
            uiState = AuthModeToggleUiState(mode = AuthMode.SignIn),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthModeToggleSignUpPreview() {
    MiniTodoTheme {
        AuthModeToggle(
            uiState = AuthModeToggleUiState(mode = AuthMode.SignUp),
            onClick = {}
        )
    }
}


