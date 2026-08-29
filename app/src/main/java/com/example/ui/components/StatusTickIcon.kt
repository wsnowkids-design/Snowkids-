package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.MessageStatus
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusScheduledAmber
import com.example.ui.theme.TickBlue
import com.example.ui.theme.TickGray

@Composable
fun StatusTickIcon(
    status: MessageStatus,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.testTag("status_tick_${status.name.lowercase()}")
    ) {
        when (status) {
            MessageStatus.SCHEDULED -> {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Scheduled",
                    tint = StatusScheduledAmber,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.PENDING_OFFLINE -> {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = "Pending Offline",
                    tint = TickGray,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.SENT -> {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Sent",
                    tint = TickGray,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.DELIVERED -> {
                Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Delivered",
                    tint = TickGray,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.READ -> {
                Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Read",
                    tint = TickBlue,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.FAILED -> {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Failed",
                    tint = StatusOfflineRed,
                    modifier = Modifier.size(size)
                )
            }
            MessageStatus.CANCELLED -> {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Cancelled",
                    tint = TickGray,
                    modifier = Modifier.size(size)
                )
            }
        }
    }
}
