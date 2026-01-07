package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme

@Immutable
data class AuthUiState(
    val mode: AuthMode = AuthMode.SignIn,
    val email: String = "",
    val password: String = "",
    val nickname: String = "",
    val isLoading: Boolean = false
)

@Immutable
data class AuthActions(
    val onEmailChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val onNicknameChange: (String) -> Unit,
    val onSignIn: () -> Unit,
    val onSignUp: () -> Unit,
    val onGoogleSignIn: () -> Unit,
    val onModeToggle: () -> Unit
)

@Composable
fun AuthCard(
    uiState: AuthUiState,
    actions: AuthActions,
    modifier: Modifier = Modifier
) {
    val isFormValid = uiState.email.isNotEmpty() && uiState.password.isNotEmpty() &&
            (uiState.mode == AuthMode.SignIn || uiState.nickname.isNotEmpty())

    val submitAction = remember(uiState.mode, actions) {
        if (uiState.mode == AuthMode.SignUp) {
            {
                if (uiState.nickname.trim().isNotEmpty()) {
                    actions.onSignUp()
                }
            }
        } else {
            actions.onSignIn
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = MaterialTheme.colorScheme.background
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
                containerColor = MaterialTheme.colorScheme.surface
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

                AuthTitle(mode = uiState.mode)
                AuthSubtitle(mode = uiState.mode)

                GoogleSignInButton(
                    uiState = GoogleSignInButtonUiState(enabled = !uiState.isLoading),
                    onClick = actions.onGoogleSignIn
                )

                HorizontalDivider()

                AuthForm(
                    uiState = AuthFormUiState(
                        email = uiState.email,
                        password = uiState.password,
                        nickname = uiState.nickname,
                        mode = uiState.mode
                    ),
                    callbacks = AuthFormCallbacks(
                        onEmailChange = actions.onEmailChange,
                        onPasswordChange = actions.onPasswordChange,
                        onNicknameChange = actions.onNicknameChange
                    )
                )

                AuthSubmitButton(
                    uiState = AuthSubmitButtonUiState(
                        mode = uiState.mode,
                        enabled = isFormValid,
                        isLoading = uiState.isLoading
                    ),
                    onClick = submitAction
                )

                AuthModeToggle(
                    uiState = AuthModeToggleUiState(mode = uiState.mode),
                    onClick = actions.onModeToggle
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign In")
@Composable
fun AuthCardSignInPreview() {
    MiniTodoTheme {
        AuthCard(
            uiState = AuthUiState(
                mode = AuthMode.SignIn
            ),
            actions = AuthActions(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {},
                onSignIn = {}, 
                onSignUp = {}, 
                onGoogleSignIn = {},
                onModeToggle = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign In")
@Composable
fun AuthCardSignInDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthCard(
            uiState = AuthUiState(
                mode = AuthMode.SignIn
            ),
            actions = AuthActions(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {},
                onSignIn = {}, 
                onSignUp = {}, 
                onGoogleSignIn = {},
                onModeToggle = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Light Mode - Sign Up")
@Composable
fun AuthCardSignUpPreview() {
    MiniTodoTheme {
        AuthCard(
            uiState = AuthUiState(
                mode = AuthMode.SignUp
            ),
            actions = AuthActions(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {},
                onSignIn = {}, 
                onSignUp = {}, 
                onGoogleSignIn = {},
                onModeToggle = {}
            )
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode - Sign Up")
@Composable
fun AuthCardSignUpDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        AuthCard(
            uiState = AuthUiState(
                mode = AuthMode.SignUp
            ),
            actions = AuthActions(
                onEmailChange = {},
                onPasswordChange = {},
                onNicknameChange = {},
                onSignIn = {}, 
                onSignUp = {}, 
                onGoogleSignIn = {},
                onModeToggle = {}
            )
        )
    }
}
