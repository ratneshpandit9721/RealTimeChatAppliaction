package com.example.realtimechatapplication.data.remote.socket.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable



@Serializable
data class Attachment(
    val url: String,
    val type: String
)

@Serializable
data class SendMessagePayload(
    @SerialName("conversationId") val conversationId: String,
    @SerialName("text") val text: String,
    @SerialName("attachments") val attachments: List<Attachment> = emptyList()
)



@Serializable
data class IncomingMessageNewDto(
    @SerialName("conversationId") val conversationId: String,
    @SerialName("message") val message: IncomingMessageDto,
)

@Serializable
data class IncomingMessageDto(
    @SerialName("_id") val id: String,
    @SerialName("text") val text: String? = null,
    @SerialName("createdAt") val createdAtIso: String? = null,
    @SerialName("sender") val sender: SenderDto? = null,
)

@Serializable
data class SenderDto(
    @SerialName("_id") val id: String,
    @SerialName("username") val username: String? = null,
    @SerialName("email") val email: String? = null,
)

@Serializable
data class TypingPayload(
    @SerialName("conversationId") val conversationId: String,
)

@Serializable
data class SeenPayload(
    @SerialName("messageId") val messageId: String,
)

