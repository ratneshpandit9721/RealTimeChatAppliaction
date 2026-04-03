package com.example.realtimechatapplication.presentation.screens.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.realtimechatapplication.domain.model.Message
import com.example.realtimechatapplication.domain.model.MessageStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(
    message: Message,
    isMine: Boolean,
    onLongPress: () -> Unit = {},
) {
    val mineContainer = MaterialTheme.colorScheme.primaryContainer
    val mineText = MaterialTheme.colorScheme.onPrimaryContainer
    val otherContainer = MaterialTheme.colorScheme.surfaceVariant
    val otherText = MaterialTheme.colorScheme.onSurfaceVariant
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 8.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 20.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        if (isMine) {
            Spacer(Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .clip(bubbleShape)
                .background(if (isMine) mineContainer else otherContainer)
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongPress,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .widthIn(max = 300.dp),
        ) {
            Text(
                text = message.text,
                color = if (isMine) mineText else otherText,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${formatTime(message.createdAtEpochMs)} ${statusLabel(isMine, message.status)}",
                style = MaterialTheme.typography.labelSmall,
                color = (if (isMine) mineText else otherText).copy(alpha = 0.75f),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (!isMine) {
            Spacer(Modifier.weight(1f))
        }
    }
}

private fun statusLabel(isMine: Boolean, status: MessageStatus): String {
    if (!isMine) return ""
    return when (status) {
        MessageStatus.Sending -> "•"
        MessageStatus.Sent -> "✓"
        MessageStatus.Delivered -> "✓✓"
        MessageStatus.Seen -> "Seen"
        MessageStatus.Failed -> "Failed"
    }
}

private fun formatTime(epochMs: Long): String {
    val df = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return df.format(Date(epochMs))
}

