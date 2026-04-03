package com.example.realtimechatapplication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.realtimechatapplication.domain.usecase.LoginUseCase
import com.example.realtimechatapplication.domain.usecase.RegisterUseCase
import com.example.realtimechatapplication.domain.usecase.RequestOtpUseCase
import com.example.realtimechatapplication.domain.usecase.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val register: RegisterUseCase,
    private val login: LoginUseCase,
   private val requestOtp: RequestOtpUseCase,
    private val verifyOtp: VerifyOtpUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }

    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            val res = register.invoke(name, email, password)

            _state.value = if (res.isSuccess) {
                AuthUiState(successMessage = "Registered. Please verify OTP.")
            } else {
                val error = res.exceptionOrNull()

                val message = when {
                    error is HttpException && error.code() == 409 -> {
                        "User already exists. Try different Username or Email ."
                    }
                    error is HttpException && error.code() == 403 -> {
                        "Email not verified. Please check OTP."
                    }
                    else -> {
                        error?.message ?: "Registration failed"
                    }
                }

                AuthUiState(error = message)
            }

            if (res.isSuccess) onSuccess()
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            val res = login.invoke(email, password)
            _state.value = if (res.isSuccess) {
                AuthUiState(successMessage = "Logged in")
            } else {
                AuthUiState(error = res.exceptionOrNull()?.message ?: "Login failed")
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun requestOtp(email: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            val res = requestOtp.invoke(email)
            _state.value = if (res.isSuccess) {
                AuthUiState(successMessage = "OTP sent")
            } else {
                AuthUiState(error = res.exceptionOrNull()?.message ?: "OTP request failed")
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            val res = verifyOtp.invoke(email, otp)
            _state.value = if (res.isSuccess) {
                AuthUiState(successMessage = "Email verified")
            } else {
                AuthUiState(error = res.exceptionOrNull()?.message ?: "OTP verification failed")
            }
            if (res.isSuccess) onSuccess()
        }
    }
}

