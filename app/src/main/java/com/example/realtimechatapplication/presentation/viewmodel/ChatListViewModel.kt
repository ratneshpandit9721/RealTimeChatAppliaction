package com.example.realtimechatapplication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.realtimechatapplication.data.remote.api.ChatApi
import com.example.realtimechatapplication.data.remote.api.UserApi
import com.example.realtimechatapplication.domain.model.ChatSummary
import com.example.realtimechatapplication.domain.model.User
import com.example.realtimechatapplication.domain.repository.AuthRepository
import com.example.realtimechatapplication.domain.repository.ChatRepository
import com.example.realtimechatapplication.domain.usecase.ObserveChatListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    observeChatList: ObserveChatListUseCase,
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
    private val userApi: UserApi,
    private val chatApi: ChatApi,
) : ViewModel() {

    val chats: StateFlow<List<ChatSummary>> =
        observeChatList()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    init {
        viewModelScope.launch { chatRepository.connect() }
        refreshUsers()
    }

    fun refreshUsers() {
        viewModelScope.launch {
            val res = runCatching { userApi.listUsers() }.getOrNull()
            _users.value = res?.users.orEmpty().map {
                User(
                    id = it.id,
                    name = it.username,
                    email = it.email,
                    avatarUrl = null,
                    isOnline = false,
                    lastSeenEpochMs = null,
                )
            }
        }
    }

    fun openOrCreateDirectChat(
        peer: User,
        onOpenChat: (conversationId: String, peerId: String, peerName: String) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val convoId = runCatching {
                chatApi.createOrGetDirectConversation(
                    body = com.example.realtimechatapplication.data.remote.api.dto.CreateDirectConversationRequest(
                        userId = peer.id,
                    ),
                ).conversation.id
            }.getOrNull()

            if (convoId.isNullOrBlank()) {
                _actionError.value = "Unable to open chat. Please try again."
                _isBusy.value = false
                return@launch
            }

            chatRepository.setConversationPeer(
                chatId = convoId,
                peer = User(id = peer.id, name = peer.name, email = peer.email, avatarUrl = peer.avatarUrl),
            )
            chatRepository.joinConversation(convoId)
            onOpenChat(convoId, peer.id, peer.name)
            _isBusy.value = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val res = authRepository.logout()
            _isBusy.value = false
            if (res.isSuccess) onDone() else _actionError.value = res.exceptionOrNull()?.message ?: "Logout failed"
        }
    }

    fun logoutAll(onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val res = authRepository.logoutAll()
            _isBusy.value = false
            if (res.isSuccess) onDone() else _actionError.value = res.exceptionOrNull()?.message ?: "Logout all failed"
        }
    }

    fun clearActionError() {
        _actionError.value = null
    }

    fun resetChatState() {
        _users.value = emptyList()
        _isBusy.value = false
        _actionError.value = null
    }
}

