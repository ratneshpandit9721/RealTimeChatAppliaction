package com.example.realtimechatapplication.data.remote.socket

/**
 * Keep this file aligned with your Node.js Socket.IO server events.
 * If your backend uses different names, change them here only.
 */
object SocketEvents {
    const val CONNECT = "connect"
    const val DISCONNECT = "disconnect"

    const val CONVERSATION_JOIN = "conversation:join"
    const val CONVERSATION_PRESENCE = "conversation:presence"
    const val PRESENCE_ME = "presence:me"
    const val PRESENCE_UPDATE = "presence:update"

    const val MESSAGE_SEND = "message:send"
    const val MESSAGE_NEW = "message:new"
    const val MESSAGE_SEEN = "message:seen"

    const val TYPING_START = "typing:start"
    const val TYPING_STOP = "typing:stop"
    const val TYPING_UPDATE = "typing:update"
}

