package com.example.realtimechatapplication.domain.usecase

import com.example.realtimechatapplication.domain.repository.ChatRepository

class SendMessageUseCase(
    private val chatRepository: ChatRepository,
) {
    suspend operator fun invoke(chatId: String, receiverId: String, text: String) =
        chatRepository.sendMessage(chatId = chatId, receiverId = receiverId, text = text)
}

