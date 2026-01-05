package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Neutral100
import com.example.minitodo.ui.theme.Red50

@Composable
fun AuthCard(
    mode: AuthMode,
    email: String,
    password: String,
    nickname: String,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onModeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFormValid = email.isNotEmpty() && password.isNotEmpty() &&
            (mode == AuthMode.SignIn || nickname.isNotEmpty())

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Red50, Neutral100)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 400.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                AuthLogo()

                AuthTitle(mode = mode)
                AuthSubtitle(mode = mode)

                GoogleSignInButton(
                    onClick = onGoogleSignIn,
                    enabled = !isLoading
                )

                HorizontalDivider()

                AuthForm(
                    email = email,
                    password = password,
                    nickname = nickname,
                    onEmailChange = onEmailChange,
                    onPasswordChange = onPasswordChange,
                    onNicknameChange = onNicknameChange,
                    mode = mode
                )

                AuthSubmitButton(
                    mode = mode,
                    onClick = {
                        if (mode == AuthMode.SignUp) {
                            if (nickname.trim().isNotEmpty()) {
                                onSignUp(email, password, nickname)
                            }
                        } else {
                            onSignIn(email, password)
                        }
                    },
                    enabled = isFormValid,
                    isLoading = isLoading
                )

                AuthModeToggle(
                    mode = mode,
                    onClick = onModeToggle
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthCardSignInPreview() {
    MiniTodoTheme {
        AuthCard(
            mode = AuthMode.SignIn,
            email = "",
            password = "",
            nickname = "",
            isLoading = false,
            onEmailChange = {},
            onPasswordChange = {},
            onNicknameChange = {},
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGoogleSignIn = {},
            onModeToggle = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthCardSignUpPreview() {
    MiniTodoTheme {
        AuthCard(
            mode = AuthMode.SignUp,
            email = "",
            password = "",
            nickname = "",
            isLoading = false,
            onEmailChange = {},
            onPasswordChange = {},
            onNicknameChange = {},
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGoogleSignIn = {},
            onModeToggle = {}
        )
    }
}


