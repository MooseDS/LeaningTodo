package com.example.minitodo.ui.components.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.minitodo.ui.theme.MiniTodoTheme

@Immutable
data class GoogleSignInButtonUiState(
    val enabled: Boolean = true
)

@Composable
fun GoogleSignInButton(
    uiState: GoogleSignInButtonUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = uiState.enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text("G", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.width(8.dp))
        Text("구글로 계속하기")
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun GoogleSignInButtonPreview() {
    MiniTodoTheme {
        GoogleSignInButton(
            uiState = GoogleSignInButtonUiState(enabled = true),
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun GoogleSignInButtonDarkPreview() {
    MiniTodoTheme(darkTheme = true) {
        Surface {
            GoogleSignInButton(
                uiState = GoogleSignInButtonUiState(enabled = true),
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
