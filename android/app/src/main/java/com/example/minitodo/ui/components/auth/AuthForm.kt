package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme

@Immutable
data class AuthFormUiState(
    val email: String,
    val password: String,
    val nickname: String,
    val mode: AuthMode
)

@Immutable
data class AuthFormCallbacks(
    val onEmailChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val onNicknameChange: (String) -> Unit
)

@Composable
fun AuthForm(
    uiState: AuthFormUiState,
    callbacks: AuthFormCallbacks,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.email,
            onValueChange = callbacks.onEmailChange,
            label = { Text("이메일") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("name@example.com") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null
                )
            }
        )

        OutlinedTextField(
            value = uiState.password,
            onValueChange = callbacks.onPasswordChange,
            label = { Text("비밀번호") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("••••••••") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null
                )
            }
        )

        if (uiState.mode == AuthMode.SignUp) {
            OutlinedTextField(
                value = uiState.nickname,
                onValueChange = callbacks.onNicknameChange,
                label = { Text("사용자명") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("홍길동") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign In")
@Composable
fun AuthFormSignInPreview() {
    MiniTodoTheme {
        AuthForm(
            uiState = AuthFormUiState(
                email = "",
                password = "",
                nickname = "",
                mode = AuthMode.SignIn
            ),
            callbacks = AuthFormCallbacks(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign In")
@Composable
fun AuthFormSignInDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthForm(
            uiState = AuthFormUiState(
                email = "",
                password = "",
                nickname = "",
                mode = AuthMode.SignIn
            ),
            callbacks = AuthFormCallbacks(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign Up")
@Composable
fun AuthFormSignUpPreview() {
    MiniTodoTheme {
        AuthForm(
            uiState = AuthFormUiState(
                email = "",
                password = "",
                nickname = "",
                mode = AuthMode.SignUp
            ),
            callbacks = AuthFormCallbacks(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign Up")
@Composable
fun AuthFormSignUpDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthForm(
            uiState = AuthFormUiState(
                email = "",
                password = "",
                nickname = "",
                mode = AuthMode.SignUp
            ),
            callbacks = AuthFormCallbacks(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {}
            )
        )
    }
}
