package com.example.realtimechatapplication.data.remote.api

import com.example.realtimechatapplication.data.remote.api.dto.UserListResponse
import retrofit2.http.GET

interface UserApi {
    @GET("api/users")
    suspend fun listUsers(): UserListResponse
}

