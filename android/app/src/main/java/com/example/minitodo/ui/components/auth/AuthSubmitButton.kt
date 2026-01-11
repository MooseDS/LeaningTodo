package com.example.minitodo.ui.components.auth

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Red500

@Immutable
data class AuthSubmitButtonUiState(
    val mode: AuthMode,
    val enabled: Boolean = true,
    val isLoading: Boolean = false
)

@Composable
fun AuthSubmitButton(
    uiState: AuthSubmitButtonUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = {
            onClick()
        },
        enabled = uiState.enabled && !uiState.isLoading,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Red500
        )
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White
            )
        } else {
            Text(if (uiState.mode == AuthMode.SignIn) "로그인" else "회원가입")
        }
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign In")
@Composable
fun AuthSubmitButtonSignInPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignIn,
                enabled = true,
                isLoading = false
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign In")
@Composable
fun AuthSubmitButtonSignInDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignIn,
                enabled = true,
                isLoading = false
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign Up")
@Composable
fun AuthSubmitButtonSignUpPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignUp,
                enabled = true,
                isLoading = false
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign Up")
@Composable
fun AuthSubmitButtonSignUpDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignUp,
                enabled = true,
                isLoading = false
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Light Mode - Loading")
@Composable
fun AuthSubmitButtonLoadingPreview() {
    MiniTodoTheme {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignIn,
                enabled = true,
                isLoading = true
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Loading")
@Composable
fun AuthSubmitButtonLoadingDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthSubmitButton(
            uiState = AuthSubmitButtonUiState(
                mode = AuthMode.SignIn,
                enabled = true,
                isLoading = true
            ),
            onClick = {}
        )
    }
}
