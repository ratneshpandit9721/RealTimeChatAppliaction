package com.example.realtimechatapplication.data.remote.socket

import com.example.realtimechatapplication.data.remote.socket.dto.IncomingMessageNewDto
import kotlinx.coroutines.flow.Flow

interface ChatSocket {
    val incomingMessages: Flow<IncomingMessageNewDto>
    val typingEvents: Flow<Pair<String, Boolean>> // conversationId to isTyping
    val seenEvents: Flow<Pair<String, String>> // conversationId to messageId
    val presenceEvents: Flow<Pair<String, Boolean>> // userId to online

    fun connect()
    fun disconnect()

    fun joinConversation(conversationId: String)

    fun sendMessage(conversationId: String, text: String)
    fun setTyping(conversationId: String, isTyping: Boolean)
    fun markSeen(messageId: String)
}

