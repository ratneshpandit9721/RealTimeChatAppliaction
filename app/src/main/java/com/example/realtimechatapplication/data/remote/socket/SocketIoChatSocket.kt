package com.example.realtimechatapplication.data.remote.socket

import com.example.realtimechatapplication.BuildConfig
import com.example.realtimechatapplication.data.local.AuthTokenProvider
import com.example.realtimechatapplication.data.remote.socket.dto.IncomingMessageNewDto
import com.example.realtimechatapplication.data.remote.socket.dto.IncomingMessageDto
import com.example.realtimechatapplication.data.remote.socket.dto.SeenPayload
import com.example.realtimechatapplication.data.remote.socket.dto.SendMessagePayload
import com.example.realtimechatapplication.data.remote.socket.dto.TypingPayload
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.serialization.json.Json
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketIoChatSocket @Inject constructor(
    private val json: Json,
    private val tokenProvider: AuthTokenProvider,
) : ChatSocket {

    private var socket: Socket? = null
    private var socketToken: String? = null

    private val _incomingMessages = MutableSharedFlow<IncomingMessageNewDto>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val incomingMessages: Flow<IncomingMessageNewDto> = _incomingMessages

    private val _typingEvents = MutableSharedFlow<Pair<String, Boolean>>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val typingEvents: Flow<Pair<String, Boolean>> = _typingEvents

    private val _seenEvents = MutableSharedFlow<Pair<String, String>>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val seenEvents: Flow<Pair<String, String>> = _seenEvents

    private val _presenceEvents = MutableSharedFlow<Pair<String, Boolean>>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val presenceEvents: Flow<Pair<String, Boolean>> = _presenceEvents

    override fun connect() {
        val s = ensureSocket()
        if (!s.connected()) s.connect()
    }

    override fun disconnect() {
        socket?.disconnect()
        socket?.off()
    }

    override fun joinConversation(conversationId: String) {
        val payload = JSONObject().apply { put("conversationId", conversationId) }
        ensureSocket().emit(SocketEvents.CONVERSATION_JOIN, payload)
    }

    override fun sendMessage(conversationId: String, text: String) {
        val payload = SendMessagePayload(conversationId = conversationId, text = text)
        ensureSocket().emit(SocketEvents.MESSAGE_SEND, JSONObject(json.encodeToString(SendMessagePayload.serializer(), payload)))
    }

    override fun setTyping(conversationId: String, isTyping: Boolean) {
        val payload = TypingPayload(conversationId = conversationId)
        ensureSocket().emit(
            if (isTyping) SocketEvents.TYPING_START else SocketEvents.TYPING_STOP,
            JSONObject(json.encodeToString(TypingPayload.serializer(), payload)),
        )
    }

    override fun markSeen(messageId: String) {
        val payload = SeenPayload(messageId = messageId)
        ensureSocket().emit(SocketEvents.MESSAGE_SEEN, JSONObject(json.encodeToString(SeenPayload.serializer(), payload)))
    }

    private fun ensureSocket(): Socket {
        val token = tokenProvider.tokenOrNull().orEmpty()
        val shouldRecreate = socket == null || socketToken != token
        if (shouldRecreate) {
            socket?.disconnect()
            socket?.off()

            val opts = IO.Options.builder().apply {
                setAuth(mapOf("token" to token))
            }.build()
            val created = IO.socket(BuildConfig.SOCKET_URL, opts)
            registerListeners(created)
            socket = created
            socketToken = token
        }
        return socket!!
    }

    private fun registerListeners(s: Socket) {
        s.off()

        s.on(SocketEvents.MESSAGE_NEW) { args ->
            val raw = args.firstOrNull() ?: return@on
            val dto = runCatching {
                json.decodeFromString(IncomingMessageNewDto.serializer(), raw.toString())
            }.getOrNull() ?: return@on
            _incomingMessages.tryEmit(dto)
        }

        s.on(SocketEvents.TYPING_UPDATE) { args ->
            val obj = args.firstOrNull()?.toString() ?: return@on
            val jsonObj = runCatching { JSONObject(obj) }.getOrNull() ?: return@on
            val conversationId = jsonObj.optString("conversationId")
            val typing = jsonObj.optBoolean("typing", false)
            if (conversationId.isBlank()) return@on
            _typingEvents.tryEmit(conversationId to typing)
        }

        s.on(SocketEvents.MESSAGE_SEEN) { args ->
            val obj = args.firstOrNull()?.toString() ?: return@on
            val jsonObj = runCatching { JSONObject(obj) }.getOrNull() ?: return@on
            val conversationId = jsonObj.optString("conversationId")
            val messageId = jsonObj.optString("messageId")
            if (conversationId.isBlank() || messageId.isBlank()) return@on
            _seenEvents.tryEmit(conversationId to messageId)
        }

        s.on(SocketEvents.PRESENCE_UPDATE) { args ->
            val obj = args.firstOrNull()?.toString() ?: return@on
            val jsonObj = runCatching { JSONObject(obj) }.getOrNull() ?: return@on
            val userId = jsonObj.optString("userId")
            val status = jsonObj.optString("status")
            if (userId.isBlank()) return@on
            _presenceEvents.tryEmit(userId to (status == "online"))
        }
    }
}

