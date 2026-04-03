package com.example.realtimechatapplication.domain.usecase

import com.example.realtimechatapplication.domain.repository.ChatRepository

class ObserveChatListUseCase(
    private val chatRepository: ChatRepository,
) {
    operator fun invoke() = chatRepository.observeChatList()
}

