package com.example.realtimechatapplication.domain.usecase

import com.example.realtimechatapplication.domain.repository.AuthRepository

class RegisterUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String) =
        repo.register(name, email, password)
}

class LoginUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(email: String, password: String) = repo.login(email, password)
}

class RequestOtpUseCase(private val repo: AuthRepository) {
   suspend operator fun invoke(email: String) = repo.requestOtp(email)
}

class VerifyOtpUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(email: String, otp: String) = repo.verifyOtp(email, otp)
}

