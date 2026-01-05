package com.example.minitodo.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.ui.components.auth.*
import com.example.minitodo.ui.theme.MiniTodoTheme

@Composable
fun AuthScreen(
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthMode.SignIn) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    AuthCard(
        mode = mode,
        email = email,
        password = password,
        nickname = nickname,
        isLoading = isLoading,
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onNicknameChange = { nickname = it },
        onSignIn = { emailValue, passwordValue ->
            isLoading = true
            onSignIn(emailValue, passwordValue)
            isLoading = false
        },
        onSignUp = { emailValue, passwordValue, nicknameValue ->
            isLoading = true
            onSignUp(emailValue, passwordValue, nicknameValue)
            isLoading = false
        },
        onGoogleSignIn = onGoogleSignIn,
        onModeToggle = {
            mode = if (mode == AuthMode.SignIn) AuthMode.SignUp else AuthMode.SignIn
            email = ""
            password = ""
            nickname = ""
        },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun AuthScreenSignInPreview() {
    MiniTodoTheme {
        AuthScreen(
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGoogleSignIn = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenSignUpPreview() {
    MiniTodoTheme {
        var mode by remember { mutableStateOf(AuthMode.SignUp) }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var nickname by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }

        AuthCard(
            mode = mode,
            email = email,
            password = password,
            nickname = nickname,
            isLoading = isLoading,
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onNicknameChange = { nickname = it },
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGoogleSignIn = {},
            onModeToggle = {
                mode = if (mode == AuthMode.SignIn) AuthMode.SignUp else AuthMode.SignIn
            }
        )
    }
}


