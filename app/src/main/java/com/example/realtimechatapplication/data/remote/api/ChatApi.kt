package com.example.realtimechatapplication.data.remote.api

import com.example.realtimechatapplication.data.remote.api.dto.CreateDirectConversationRequest
import com.example.realtimechatapplication.data.remote.api.dto.CreateDirectConversationResponse
import com.example.realtimechatapplication.data.remote.api.dto.MessageListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {
    @POST("api/chat/conversations/direct")
    suspend fun createOrGetDirectConversation(
        @Body body: CreateDirectConversationRequest,
    ): CreateDirectConversationResponse

    @GET("api/chat/conversations/{conversationId}/messages")
    suspend fun listMessages(
        @Path("conversationId") conversationId: String,
        @Query("limit") limit: Int = 50,
    ): MessageListResponse
}

