package com.example.realtimechatapplication.presentation.screens.otp


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.realtimechatapplication.presentation.screens.auth.AuthScaffold
import com.example.realtimechatapplication.presentation.viewmodel.AuthViewModel

@Composable
fun OtpScreen(
    email: String,
    onBack: () -> Unit,
    onVerified: () -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    var otp by remember { mutableStateOf("") }

    val fieldTextColor = MaterialTheme.colorScheme.onSurface
    val fieldLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val fieldFocusedBorderColor = MaterialTheme.colorScheme.primary
    val fieldUnfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant

    AuthScaffold(
        title = "Verify OTP",
        subtitle = "We sent a code to $email",
    ) {
        OutlinedTextField(
            value = otp,
            onValueChange = { otp = it.take(6).filter(Char::isDigit) },
            label = { Text("6-digit code", color = fieldLabelColor) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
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
            onClick = { vm.verifyOtp(email = email, otp = otp, onSuccess = onVerified) },
            enabled = !state.isLoading && otp.length == 6,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Verify")
            }
        }

        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            FilledTonalButton(onClick = onBack) { Text("Back") }
            TextButton(
                onClick = { vm.requestOtp(email) },
                enabled = !state.isLoading && email.isNotBlank(),
            ) { Text("Resend OTP") }
        }
    }
}

