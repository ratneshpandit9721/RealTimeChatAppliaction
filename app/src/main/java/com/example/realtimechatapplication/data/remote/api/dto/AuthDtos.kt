package com.example.realtimechatapplication.data.remote.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
)

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
)



@Serializable
data class OtpRequest(
    @SerialName("email") val email: String,
//    @SerialName("otp") val otp: String? = null,
)

@Serializable
data class LoginResponse(
    @SerialName("token") val token: String,
    @SerialName("user") val user: UserDto,
)

//@Serializable
//data class UserDto(
//    @SerialName("_id") val id: String,
//    @SerialName("name") val name: String,
//    @SerialName("email") val email: String,
//    @SerialName("avatarUrl") val avatarUrl: String? = null,
//)


@Serializable
data class UserDto(
    @SerialName("_id") val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null // ✅ optional, safe
)

@Serializable
data class SimpleResponse(
    val message: String
)

@Serializable
data class VerifyOtp(
    val email: String,
    val otp: String
)

@Serializable
data class UserListResponse(
    val users: List<ApiUserDto> = emptyList(),
)

@Serializable
data class ApiUserDto(
    @SerialName("_id") val id: String,
    @SerialName("username") val username: String,
    val email: String,
)
