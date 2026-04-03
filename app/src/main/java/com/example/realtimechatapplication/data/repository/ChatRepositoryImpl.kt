package com.example.realtimechatapplication.data.repository

import com.example.realtimechatapplication.data.local.TokenStore
import com.example.realtimechatapplication.data.remote.api.ChatApi
import com.example.realtimechatapplication.data.remote.socket.ChatSocket
import com.example.realtimechatapplication.domain.model.ChatSummary
import com.example.realtimechatapplication.domain.model.Message
import com.example.realtimechatapplication.domain.model.MessagePreview
import com.example.realtimechatapplication.domain.model.MessageStatus
import com.example.realtimechatapplication.domain.model.User
import com.example.realtimechatapplication.domain.repository.ChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton



@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val socket: ChatSocket,
    private val chatApi: ChatApi,
    private val tokenStore: TokenStore,
    private val appScope: CoroutineScope,
) : ChatRepository {

    private val messagesByChat = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    private val typingByChat = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val onlineByUser = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val peerByChat = MutableStateFlow<Map<String, User>>(emptyMap())

    private val currentUserId = tokenStore.userId
        .map { it.orEmpty() }
        .distinctUntilChanged()
        .stateIn(appScope, SharingStarted.Eagerly, "")

    init {
        appScope.launch {
            socket.incomingMessages.collect { dto ->
                val msg = Message(
                    id = dto.message.id,
                    chatId = dto.conversationId,
                    senderId = dto.message.sender?.id.orEmpty(),
                    receiverId = "",
                    text = dto.message.text.orEmpty(),
                    createdAtEpochMs = dto.message.createdAtIso?.let(::parseIsoToEpochMs) ?: System.currentTimeMillis(),
                    status = MessageStatus.Sent,
                )
                upsertMessage(msg)
            }
        }

        appScope.launch {
            socket.typingEvents.collect { (chatId, isTyping) ->
                typingByChat.value = typingByChat.value.toMutableMap().apply { put(chatId, isTyping) }
            }
        }

        appScope.launch {
            socket.seenEvents.collect { (chatId, messageId) ->
                markSeenLocal(chatId = chatId, messageId = messageId)
            }
        }

        appScope.launch {
            socket.presenceEvents.collect { (userId, isOnline) ->
                val updated = onlineByUser.value.toMutableMap()
                updated[userId] = isOnline
                onlineByUser.value = updated
            }
        }
    }

    override fun observeChatList(): Flow<List<ChatSummary>> {
        return combine(messagesByChat, typingByChat, peerByChat) { byChat, _, peers ->
            byChat.entries
                .sortedByDescending { (_, msgs) -> msgs.lastOrNull()?.createdAtEpochMs ?: 0L }
                .map { (chatId, msgs) ->
                    val last = msgs.lastOrNull()
                    val peer = peers[chatId] ?: run {
                        val me = currentUserId.value
                        val peerId = last?.let { if (it.senderId == me) it.receiverId else it.senderId } ?: "unknown"
                        User(id = peerId, name = "User $peerId", email = "")
                    }

                    ChatSummary(
                        chatId = chatId,
                        peer = peer,
                        lastMessage = last?.let { MessagePreview(text = it.text, createdAtEpochMs = it.createdAtEpochMs) },
                        unreadCount = 0,
                    )
                }
        }
    }

    override fun observeMessages(chatId: String): Flow<List<Message>> {
        return messagesByChat.map { it[chatId].orEmpty() }.distinctUntilChanged()
    }

    override fun observeTyping(chatId: String): Flow<Boolean> {
        return typingByChat
            .map { it[chatId] ?: false }
            .distinctUntilChanged()
    }

    override fun observeUserOnline(userId: String): Flow<Boolean> {
        return onlineByUser
            .map { it[userId] ?: false }
            .distinctUntilChanged()
    }

    override suspend fun sendMessage(chatId: String, receiverId: String, text: String): Result<Unit> {
        val me = currentUserId.value
        if (me.isBlank()) return Result.failure(IllegalStateException("Not logged in"))

        val optimistic = Message(
            id = "local-${UUID.randomUUID()}",
            chatId = chatId,
            senderId = me,
            receiverId = receiverId,
            text = text,
            createdAtEpochMs = System.currentTimeMillis(),
            status = MessageStatus.Sending,
        )
        upsertMessage(optimistic)

        return runCatching {
            socket.sendMessage(conversationId = chatId, text = text)
        }.onFailure {
            updateMessageStatus(chatId = chatId, messageId = optimistic.id, status = MessageStatus.Failed)
        }
    }

    override suspend fun connect() {
        socket.connect()
    }

    override suspend fun disconnect() {
        socket.disconnect()
    }

    override suspend fun joinConversation(conversationId: String) {
        socket.joinConversation(conversationId)
        // Hydrate local cache with persisted history so relogin users can read old messages.
        val remote = runCatching { chatApi.listMessages(conversationId = conversationId) }.getOrNull() ?: return
        val mapped = remote.messages.map { m ->
            Message(
                id = m.id,
                chatId = conversationId,
                senderId = m.sender?.id.orEmpty(),
                receiverId = "",
                text = m.text.orEmpty(),
                createdAtEpochMs = m.createdAt?.let(::parseIsoToEpochMs) ?: System.currentTimeMillis(),
                status = MessageStatus.Sent,
            )
        }
        val updated = messagesByChat.value.toMutableMap()
        updated[conversationId] = mapped.sortedBy { it.createdAtEpochMs }
        messagesByChat.value = updated
    }

    override suspend fun setConversationPeer(chatId: String, peer: User) {
        val updated = peerByChat.value.toMutableMap()
        updated[chatId] = peer
        peerByChat.value = updated
    }

    override suspend fun clearChatLocal(chatId: String) {
        val map = messagesByChat.value.toMutableMap()
        map.remove(chatId)
        messagesByChat.value = map
    }

    override suspend fun deleteMessageLocal(chatId: String, messageId: String) {
        val map = messagesByChat.value.toMutableMap()
        val existing = map[chatId].orEmpty()
        map[chatId] = existing.filterNot { it.id == messageId }
        messagesByChat.value = map
    }

    override suspend fun setTyping(chatId: String, isTyping: Boolean) {
        socket.setTyping(conversationId = chatId, isTyping = isTyping)
    }

    override suspend fun markSeen(chatId: String, messageId: String) {
        socket.markSeen(messageId = messageId)
        markSeenLocal(chatId = chatId, messageId = messageId)
    }



    private fun upsertMessage(message: Message) {
        val map = messagesByChat.value.toMutableMap()
        val existing = map[message.chatId].orEmpty()

        val updated = if (existing.any { it.id == message.id }) {
            existing.map { if (it.id == message.id) message else it }
        } else {
            // Avoid duplicate bubble when optimistic local message gets server echo.
            // If same sender+text and pending status exists in recent window, replace it.
            val me = currentUserId.value
            val pendingLocal = existing.lastOrNull {
                it.id.startsWith("local-") &&
                    it.senderId == me &&
                    it.text == message.text &&
                    kotlin.math.abs(it.createdAtEpochMs - message.createdAtEpochMs) < 30_000L
            }

            if (pendingLocal != null) {
                existing.map { if (it.id == pendingLocal.id) message else it }.sortedBy { it.createdAtEpochMs }
            } else {
                (existing + message).sortedBy { it.createdAtEpochMs }
            }
        }

        map[message.chatId] = updated
        messagesByChat.value = map
    }

    private fun updateMessageStatus(chatId: String, messageId: String, status: MessageStatus) {
        val map = messagesByChat.value.toMutableMap()
        val existing = map[chatId].orEmpty()
        val updated = existing.map { if (it.id == messageId) it.copy(status = status) else it }
        map[chatId] = updated
        messagesByChat.value = map
    }

    private fun markSeenLocal(chatId: String, messageId: String) {
        val map = messagesByChat.value.toMutableMap()
        val existing = map[chatId].orEmpty()
        val updated = existing.map { msg ->
            if (msg.id == messageId) msg.copy(status = MessageStatus.Seen) else msg
        }
        map[chatId] = updated
        messagesByChat.value = map
    }

    private fun parseIsoToEpochMs(iso: String): Long {
        // Backend sends ISO string (e.g. "2026-04-02T10:20:30.000Z")
        return runCatching { java.time.Instant.parse(iso).toEpochMilli() }.getOrDefault(System.currentTimeMillis())
    }
}



