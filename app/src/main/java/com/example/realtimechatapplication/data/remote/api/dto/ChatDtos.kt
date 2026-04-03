package com.example.realtimechatapplication.data.remote.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateDirectConversationRequest(
    @SerialName("userId") val userId: String,
)

@Serializable
data class CreateDirectConversationResponse(
    val conversation: ConversationDto,
)

@Serializable
data class ConversationDto(
    @SerialName("_id") val id: String,
)

@Serializable
data class MessageListResponse(
    val messages: List<ApiMessageDto> = emptyList(),
)

@Serializable
data class ApiMessageDto(
    @SerialName("_id") val id: String,
    val text: String? = null,
    val createdAt: String? = null,
    val sender: ApiSenderDto? = null,
)

@Serializable
data class ApiSenderDto(
    @SerialName("_id") val id: String,
    val username: String? = null,
    val email: String? = null,
)

