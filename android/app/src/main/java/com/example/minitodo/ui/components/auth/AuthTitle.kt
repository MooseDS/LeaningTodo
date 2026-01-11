package com.example.minitodo.ui.components.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.minitodo.ui.theme.MiniTodoTheme
import com.example.minitodo.ui.theme.Neutral500

enum class AuthMode {
    SignIn,
    SignUp
}

@Composable
fun AuthTitle(
    mode: AuthMode,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (mode == AuthMode.SignIn) "로그인" else "회원가입",
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}

@Composable
fun AuthSubtitle(
    mode: AuthMode,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (mode == AuthMode.SignIn) {
            "할 일 관리를 시작하세요"
        } else {
            "새 계정을 만들어 시작하세요"
        },
        style = MaterialTheme.typography.bodyMedium,
        color = Neutral500,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun AuthTitleSignInPreview() {
    MiniTodoTheme {
        AuthTitle(mode = AuthMode.SignIn)
    }
}

@Preview(showBackground = true)
@Composable
fun AuthTitleSignUpPreview() {
    MiniTodoTheme {
        AuthTitle(mode = AuthMode.SignUp)
    }
}

@Preview(showBackground = true)
@Composable
fun AuthSubtitleSignInPreview() {
    MiniTodoTheme {
        AuthSubtitle(mode = AuthMode.SignIn)
    }
}

@Preview(showBackground = true)
@Composable
fun AuthSubtitleSignUpPreview() {
    MiniTodoTheme {
        AuthSubtitle(mode = AuthMode.SignUp)
    }
}




