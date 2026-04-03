package com.example.realtimechatapplication.presentation.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP = "otp?email={email}"
    const val CHAT_LIST = "chat_list"
    const val CHAT = "chat?chatId={chatId}&peerId={peerId}&peerName={peerName}"

    fun otp(email: String) = "otp?email=$email"
    fun chat(chatId: String, peerId: String, peerName: String) =
        "chat?chatId=${Uri.encode(chatId)}&peerId=${Uri.encode(peerId)}&peerName=${Uri.encode(peerName)}"
}

