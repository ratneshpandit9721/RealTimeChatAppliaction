package com.example.realtimechatapplication.presentation.screens.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.realtimechatapplication.presentation.screens.auth.AuthScaffold
import com.example.realtimechatapplication.presentation.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: (email: String) -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val fieldTextColor = MaterialTheme.colorScheme.onSurface
    val fieldLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val fieldFocusedBorderColor = MaterialTheme.colorScheme.primary
    val fieldUnfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant

    AuthScaffold(
        title = "Create account",
        subtitle = "Start chatting in seconds",
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name", color = fieldLabelColor) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = fieldTextColor),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = fieldTextColor,
                unfocusedTextColor = fieldTextColor,
                focusedLabelColor = fieldFocusedBorderColor,
                unfocusedLabelColor = fieldLabelColor,
                focusedBorderColor = fieldFocusedBorderColor,
                unfocusedBorderColor = fieldUnfocusedBorderColor,
                cursorColor = fieldFocusedBorderColor,
            ),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email", color = fieldLabelColor) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = fieldTextColor),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = fieldTextColor,
                unfocusedTextColor = fieldTextColor,
                focusedLabelColor = fieldFocusedBorderColor,
                unfocusedLabelColor = fieldLabelColor,
                focusedBorderColor = fieldFocusedBorderColor,
                unfocusedBorderColor = fieldUnfocusedBorderColor,
                cursorColor = fieldFocusedBorderColor,
            ),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = fieldLabelColor) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = fieldTextColor),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = fieldTextColor,
                unfocusedTextColor = fieldTextColor,
                focusedLabelColor = fieldFocusedBorderColor,
                unfocusedLabelColor = fieldLabelColor,
                focusedBorderColor = fieldFocusedBorderColor,
                unfocusedBorderColor = fieldUnfocusedBorderColor,
                cursorColor = fieldFocusedBorderColor,
            ),
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                vm.register(name.trim(), email.trim(), password) {
                    onRegistered(email.trim())
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading && name.isNotBlank() && email.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Register")
            }
        }

        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))

        FilledTonalButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Back to login") }
    }
}

