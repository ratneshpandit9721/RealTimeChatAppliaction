package com.example.realtimechatapplication.domain.model

data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val createdAtEpochMs: Long,
    val status: MessageStatus = MessageStatus.Sent,
)

