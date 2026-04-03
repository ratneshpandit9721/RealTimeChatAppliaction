package com.example.realtimechatapplication.domain.repository

import com.example.realtimechatapplication.domain.model.ChatSummary
import com.example.realtimechatapplication.domain.model.Message
import com.example.realtimechatapplication.domain.model.User
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun observeChatList(): Flow<List<ChatSummary>>
    fun observeMessages(chatId: String): Flow<List<Message>>
    fun observeTyping(chatId: String): Flow<Boolean>
    fun observeUserOnline(userId: String): Flow<Boolean>
    suspend fun sendMessage(chatId: String, receiverId: String, text: String): Result<Unit>

    suspend fun connect()
    suspend fun disconnect()

    suspend fun joinConversation(conversationId: String)
    suspend fun setConversationPeer(chatId: String, peer: User)
    suspend fun clearChatLocal(chatId: String)
    suspend fun deleteMessageLocal(chatId: String, messageId: String)

    suspend fun setTyping(chatId: String, isTyping: Boolean)
    suspend fun markSeen(chatId: String, messageId: String)


}

