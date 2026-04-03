package com.example.realtimechatapplication.presentation.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.realtimechatapplication.domain.model.Message
import com.example.realtimechatapplication.presentation.screens.chat.components.MessageBubble
import com.example.realtimechatapplication.presentation.screens.chat.components.MessageInputBox
import com.example.realtimechatapplication.presentation.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatId: String,
    peerId: String,
    peerName: String,
    onBack: () -> Unit,
    vm: ChatViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsState()
    val messages by vm.messages(chatId).collectAsState()
    val isTyping by vm.typing(chatId).collectAsState()
    val isOnline by vm.online(peerId).collectAsState()
    val clipboard = LocalClipboardManager.current
    var showTopMenu by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var longPressedMessage by remember { mutableStateOf<Message?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(chatId) {
        if (chatId.isNotBlank()) vm.joinConversation(chatId)
    }
    LaunchedEffect(chatId, peerId, peerName) {
        if (chatId.isNotBlank() && peerId.isNotBlank()) {
            vm.bindPeer(chatId = chatId, peerId = peerId, peerName = peerName)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    ),
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = peerName,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    isTyping -> "typing..."
                                    isOnline -> "online"
                                    else -> "offline"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showTopMenu = true }) {
                                Icon(imageVector = Icons.Rounded.MoreVert, contentDescription = "More options", tint = Color.White)
                            }
                            DropdownMenu(
                                expanded = showTopMenu,
                                onDismissRequest = { showTopMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Clear chat") },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                                    onClick = {
                                        showTopMenu = false
                                        showClearConfirm = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Close chat") },
                                    leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null) },
                                    onClick = {
                                        showTopMenu = false
                                        onBack()
                                    },
                                )
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                tonalElevation = 2.dp,
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                MessageInputBox(
                    modifier = Modifier.padding(8.dp),
                    text = uiState.messageText,
                    onTextChange = { vm.onMessageTextChange(chatId, it) },
                    onSend = { vm.send(chatId = chatId, peerId = peerId) },
                    error = uiState.sendingError,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId != peerId
                MessageBubble(
                    message = msg,
                    isMine = isMine,
                    onLongPress = { longPressedMessage = msg },
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear this chat?") },
            text = { Text("This will remove messages from this screen.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearChat(chatId)
                    showClearConfirm = false
                    onBack()
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            },
        )
    }

    longPressedMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { longPressedMessage = null },
            title = { Text("Message options") },
            text = { Text(message.text) },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(message.text))
                    longPressedMessage = null
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.deleteMessage(chatId, message.id)
                    longPressedMessage = null
                }) {
                    Icon(Icons.Rounded.Delete, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Delete")
                }
            },
        )
    }
}

