package com.example.realtimechatapplication.domain.model

data class ChatSummary(
    val chatId: String,
    val peer: User,
    val lastMessage: MessagePreview? = null,
    val unreadCount: Int = 0,
)

data class MessagePreview(
    val text: String,
    val createdAtEpochMs: Long,
)

