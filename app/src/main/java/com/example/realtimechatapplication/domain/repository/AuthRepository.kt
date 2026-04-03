package com.example.realtimechatapplication.domain.repository

import com.example.realtimechatapplication.domain.model.User

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<User>
      suspend fun requestOtp(email: String): Result<Unit>
    suspend fun verifyOtp(email: String, otp: String): Result<Unit>

    suspend fun logout(): Result<Unit>
    suspend fun logoutAll(): Result<Unit>
}

