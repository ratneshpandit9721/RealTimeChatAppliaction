package com.example.realtimechatapplication.presentation.screens.chatlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.realtimechatapplication.domain.model.ChatSummary
import com.example.realtimechatapplication.domain.model.User
import com.example.realtimechatapplication.presentation.viewmodel.ChatListViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun ChatListScreen(
    onOpenChat: (chatId: String, peerId: String, peerName: String) -> Unit,
    onLoggedOut: () -> Unit,
    vm: ChatListViewModel = hiltViewModel(),
) {
    val chats by vm.chats.collectAsState()
    val users by vm.users.collectAsState()
    val isBusy by vm.isBusy.collectAsState()
    val actionError by vm.actionError.collectAsState()
    var showNewChat by remember { mutableStateOf(false) }
    var showAccountSheet by remember { mutableStateOf(false) }
    var showLogoutAllConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                            )
                        )
                    ),
            ) {
                CenterAlignedTopAppBar(
                    title = { Text("Messages", color = Color.White) },
                    actions = {
                        IconButton(onClick = { vm.refreshUsers() }) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Refresh users",
                                tint = Color.White,
                            )
                        }
                    },
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewChat = true }) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "New chat")
            }
        },
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tonalElevation = 6.dp,
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (chats.isNotEmpty()) {
                items(chats, key = { it.chatId }) { chat ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 2.dp,
                        shadowElevation = 2.dp,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        ChatRow(
                            chat = chat,
                            onClick = { onOpenChat(chat.chatId, chat.peer.id, chat.peer.name) },
                        )
                    }
                }
            }

            item {
                if (chats.isEmpty()) {
                    if (users.isEmpty()) {
                        EmptyState()
                    } else {
                        OnlineUsersPicker(
                            users = users,
                            onPickUser = { user ->
                                vm.openOrCreateDirectChat(user) { conversationId, peerId, peerName ->
                                    onOpenChat(conversationId, peerId, peerName)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, bottom = 44.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        FilledTonalButton(onClick = { showAccountSheet = true }) {
            Icon(imageVector = Icons.Rounded.AccountCircle, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Account")
        }
    }

    if (showNewChat) {
        AlertDialog(
            onDismissRequest = { showNewChat = false },
            title = { Text("New chat") },
            text = {
                Box(
                    modifier = Modifier
                        .height(420.dp)
                        .fillMaxWidth()
                ) {
                    LazyColumn {
                        items(users, key = { it.id }) { user ->
                            OnlineUserRow(
                                user = user,
                                onClick = {
                                    vm.openOrCreateDirectChat(user) { conversationId, peerId, peerName ->
                                        onOpenChat(conversationId, peerId, peerName)
                                    }
                                    showNewChat = false
                                },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNewChat = false }) { Text("Close") }
            },
        )
    }

    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text("Session", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))

                FilledTonalButton(
                    onClick = {
                        vm.logout {
                            vm.resetChatState()
                            showAccountSheet = false
                            onLoggedOut()
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(imageVector = Icons.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Logout")
                }

                Spacer(Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = {
                        showLogoutAllConfirm = true
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(imageVector = Icons.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Logout all")
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (actionError != null) {
        AlertDialog(
            onDismissRequest = { vm.clearActionError() },
            title = { Text("Action failed") },
            text = { Text(actionError.orEmpty()) },
            confirmButton = {
                TextButton(onClick = { vm.clearActionError() }) { Text("OK") }
            },
        )
    }

    if (showLogoutAllConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutAllConfirm = false },
            title = { Text("Logout from all devices?") },
            text = { Text("This will sign you out from every logged-in session.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutAllConfirm = false
                    vm.logoutAll {
                        vm.resetChatState()
                        showAccountSheet = false
                        onLoggedOut()
                    }
                }) { Text("Logout all") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutAllConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (isBusy) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun ChatRow(
    chat: ChatSummary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(url = chat.peer.avatarUrl, fallback = chat.peer.name)

        Spacer(Modifier.size(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chat.peer.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = chat.lastMessage?.text ?: "Say hi 👋",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = chat.lastMessage?.createdAtEpochMs?.let(::formatTime).orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            if (chat.unreadCount > 0) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) { Text(chat.unreadCount.toString()) }
            }
        }
    }
}

@Composable
private fun Avatar(url: String?, fallback: String) {
    val bg = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    Box(
        modifier = Modifier.size(48.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            if (!url.isNullOrBlank()) {
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = fallback.trim().take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(12.dp)
                .clip(CircleShape)
                .background(Color(0xFF22C55E)),
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("No chats yet", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Start a new chat using the + button.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnlineUsersPicker(
    users: List<User>,
    onPickUser: (User) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = "People",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        )
        users.forEach { user ->
            OnlineUserRow(
                user = user,
                onClick = { onPickUser(user) },
            )
        }
    }
}

@Composable
private fun OnlineUserRow(
    user: User,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(url = user.avatarUrl, fallback = user.name)
        Spacer(Modifier.size(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private fun formatTime(epochMs: Long): String {
    val df = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return df.format(Date(epochMs))
}

