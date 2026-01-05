package com.example.minitodo.ui.screens

import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
    // 1. 상태를 하나의 data class 인스턴스로 관리
    var authState by remember { mutableStateOf(AuthUiState()) }

    // 2. 이벤트 핸들러(람다)들을 remember로 감싸서 불필요한 재생성을 방지
    //    onSignIn, onSignUp 등 외부에서 받은 람다가 변경될 때만 actions 재생성
    val actions = remember(onSignIn, onSignUp, onGoogleSignIn) {
        AuthActions(
            onEmailChange = { authState = authState.copy(email = it) },
            onPasswordChange = { authState = authState.copy(password = it) },
            onNicknameChange = { authState = authState.copy(nickname = it) },
            onSignIn = {
                authState = authState.copy(isLoading = true)
                // authState에서 최신 값을 가져와 사용
                onSignIn(authState.email, authState.password)
                // 실제 API 호출 후 콜백에서 isLoading을 false로 변경하는 것이 더 이상적
                // 여기서는 예시로 즉시 변경
                authState = authState.copy(isLoading = false)
            },
            onSignUp = {
                authState = authState.copy(isLoading = true)
                onSignUp(authState.email, authState.password, authState.nickname)
                authState = authState.copy(isLoading = false)
            },
            onGoogleSignIn = onGoogleSignIn,
            onModeToggle = {
                val newMode = if (authState.mode == AuthMode.SignIn) AuthMode.SignUp else AuthMode.SignIn
                // 모드 전환 시 입력 필드 초기화
                authState =
                    AuthUiState(mode = newMode)
            }
        )
    }

    AuthCard(
        uiState = authState,
        actions = actions,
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
        var authState by remember { mutableStateOf(AuthUiState()) }
        val actions = remember {
            AuthActions(
                onEmailChange = { authState = authState.copy(email = it) },
                onPasswordChange = { authState = authState.copy(password = it) },
                onNicknameChange = { authState = authState.copy(nickname = it) },
                onSignIn = {},
                onSignUp = {},
                onGoogleSignIn = {},
                onModeToggle = {
                    val newMode = if (authState.mode == AuthMode.SignIn) AuthMode.SignUp else AuthMode.SignIn
                    // 모드 전환 시 입력 필드 초기화
                    authState =
                        AuthUiState(mode = newMode)
                }
            )
        }

        AuthCard(
            uiState = authState,
            actions = actions
        )
    }
}


