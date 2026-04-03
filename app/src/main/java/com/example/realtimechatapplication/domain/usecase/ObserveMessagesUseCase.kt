package com.example.realtimechatapplication.domain.usecase

import com.example.realtimechatapplication.domain.repository.ChatRepository

class ObserveMessagesUseCase(
    private val chatRepository: ChatRepository,
) {
    operator fun invoke(chatId: String) = chatRepository.observeMessages(chatId)
}

