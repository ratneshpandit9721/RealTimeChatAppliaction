package com.example.realtimechatapplication.data.remote.api

import com.example.realtimechatapplication.data.remote.api.dto.LoginRequest
import com.example.realtimechatapplication.data.remote.api.dto.LoginResponse
import com.example.realtimechatapplication.data.remote.api.dto.OtpRequest
import com.example.realtimechatapplication.data.remote.api.dto.RegisterRequest
import com.example.realtimechatapplication.data.remote.api.dto.SimpleResponse
import com.example.realtimechatapplication.data.remote.api.dto.UserDto
import com.example.realtimechatapplication.data.remote.api.dto.VerifyOtp
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

//interface AuthApi {
//
//    @POST("auth/register")
//    suspend fun register(@Body body: RegisterRequest): SimpleResponse
//
//    @POST("auth/login")
//    suspend fun login(@Body body: LoginRequest): LoginResponse
//
//    @POST("auth/request-otp")
//    suspend fun requestOtp(@Body body: OtpRequest): SimpleResponse
//
//    @POST("auth/verify-otp")
//    suspend fun verifyOtp(@Body body: OtpRequest): SimpleResponse
//
//
//    @POST("register")
//    suspend fun registerDirect(@Body body: RegisterRequest): SimpleResponse
//
//    @POST("login")
//    suspend fun loginDirect(@Body body: LoginRequest): LoginResponse
//}


interface AuthApi {

    // ✅ REGISTER
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): SimpleResponse

    // ✅ LOGIN
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // ✅ GET CURRENT USER
    @GET("api/auth/get-me")
    suspend fun getMe(): UserDto

    // ✅ REFRESH TOKEN
    @POST("api/auth/refresh-token")
    suspend fun refreshToken(): LoginResponse

    // ✅ LOGOUT
    @POST("api/auth/logout")
    suspend fun logout(): SimpleResponse

    // ✅ LOGOUT ALL
    @POST("api/auth/logout-all")
    suspend fun logoutAll(): SimpleResponse

    @POST("api/auth/request-otp")
    suspend fun requestOtp(
        @Body request: OtpRequest
    ): SimpleResponse

    @POST("api/auth/verify-email")
    suspend fun verifyOtp(
        @Body request: VerifyOtp
    ): SimpleResponse

}