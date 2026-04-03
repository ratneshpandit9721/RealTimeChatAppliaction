package com.example.realtimechatapplication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.realtimechatapplication.domain.model.Message
import com.example.realtimechatapplication.domain.model.User
import com.example.realtimechatapplication.domain.repository.ChatRepository
import com.example.realtimechatapplication.domain.usecase.ObserveMessagesUseCase
import com.example.realtimechatapplication.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messageText: String = "",
    val sendingError: String? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val observeMessages: ObserveMessagesUseCase,
    private val sendMessage: SendMessageUseCase,
    private val chatRepository: ChatRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun messages(chatId: String): StateFlow<List<Message>> =
        observeMessages(chatId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun typing(chatId: String): StateFlow<Boolean> =
        chatRepository.observeTyping(chatId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun online(userId: String): StateFlow<Boolean> =
        chatRepository.observeUserOnline(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun joinConversation(conversationId: String) {
        viewModelScope.launch {
            chatRepository.joinConversation(conversationId)
        }
    }

    fun bindPeer(chatId: String, peerId: String, peerName: String) {
        viewModelScope.launch {
            chatRepository.setConversationPeer(
                chatId = chatId,
                peer = User(id = peerId, name = peerName, email = ""),
            )
        }
    }

    fun onMessageTextChange(chatId: String, value: String) {
        _uiState.value = _uiState.value.copy(messageText = value, sendingError = null)
        viewModelScope.launch {
            chatRepository.setTyping(chatId = chatId, isTyping = value.isNotBlank())
        }
    }

    fun send(chatId: String, peerId: String) {
        val text = uiState.value.messageText.trim()
        if (text.isBlank()) return

        _uiState.value = _uiState.value.copy(messageText = "", sendingError = null)

        viewModelScope.launch {
            val res = sendMessage(chatId = chatId, receiverId = peerId, text = text)
            if (res.isFailure) {
                _uiState.value = _uiState.value.copy(sendingError = res.exceptionOrNull()?.message ?: "Send failed")
            }
            chatRepository.setTyping(chatId = chatId, isTyping = false)
        }
    }

    fun clearChat(chatId: String) {
        viewModelScope.launch { chatRepository.clearChatLocal(chatId) }
    }

    fun deleteMessage(chatId: String, messageId: String) {
        viewModelScope.launch { chatRepository.deleteMessageLocal(chatId, messageId) }
    }


}

