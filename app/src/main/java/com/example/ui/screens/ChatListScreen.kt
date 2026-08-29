package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChatWithContact
import com.example.ui.components.AvatarView
import com.example.ui.components.StatusTickIcon
import com.example.ui.theme.StatusScheduledAmber
import com.example.ui.theme.UnreadBadgeGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppTeal
import com.example.ui.utils.DateTimeUtils
import com.example.ui.viewmodel.ChatFilterType

@Composable
fun ChatListScreen(
    chats: List<ChatWithContact>,
    filterType: ChatFilterType,
    onFilterChanged: (ChatFilterType) -> Unit,
    onChatClick: (chatId: Long) -> Unit,
    onTogglePin: (chatId: Long, isPinned: Boolean) -> Unit,
    onDeleteChat: (chatId: Long) -> Unit,
    onOpenScheduledTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("chat_list_screen")
    ) {
        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterType == ChatFilterType.ALL,
                onClick = { onFilterChanged(ChatFilterType.ALL) },
                label = { Text("All", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WhatsAppTeal.copy(alpha = 0.15f),
                    selectedLabelColor = WhatsAppTeal
                ),
                modifier = Modifier.testTag("filter_all_chip")
            )

            FilterChip(
                selected = filterType == ChatFilterType.UNREAD,
                onClick = { onFilterChanged(ChatFilterType.UNREAD) },
                label = { Text("Unread", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WhatsAppTeal.copy(alpha = 0.15f),
                    selectedLabelColor = WhatsAppTeal
                ),
                modifier = Modifier.testTag("filter_unread_chip")
            )

            FilterChip(
                selected = filterType == ChatFilterType.SCHEDULED,
                onClick = { onFilterChanged(ChatFilterType.SCHEDULED) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (filterType == ChatFilterType.SCHEDULED) StatusScheduledAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = { Text("Scheduled", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFEF3C7),
                    selectedLabelColor = Color(0xFFB45309)
                ),
                modifier = Modifier.testTag("filter_scheduled_chip")
            )

            FilterChip(
                selected = filterType == ChatFilterType.GROUPS,
                onClick = { onFilterChanged(ChatFilterType.GROUPS) },
                label = { Text("Groups", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WhatsAppTeal.copy(alpha = 0.15f),
                    selectedLabelColor = WhatsAppTeal
                ),
                modifier = Modifier.testTag("filter_groups_chip")
            )
        }

        if (chats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(WhatsAppTeal.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = WhatsAppTeal,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (filterType == ChatFilterType.SCHEDULED) "No chats with scheduled messages" else "No chats found",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (filterType == ChatFilterType.SCHEDULED) {
                            "Schedule a message for any contact using the 🕒 button in chat"
                        } else {
                            "Tap the floating green action button to start a new chat"
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(chats, key = { it.chat.id }) { chatWithContact ->
                    ChatItemRow(
                        item = chatWithContact,
                        onClick = { onChatClick(chatWithContact.chat.id) },
                        onTogglePin = { onTogglePin(chatWithContact.chat.id, !chatWithContact.chat.isPinned) },
                        onDelete = { onDeleteChat(chatWithContact.chat.id) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatItemRow(
    item: ChatWithContact,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("chat_row_${item.chat.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contact Avatar
        AvatarView(
            name = item.contact.name,
            avatarColorHex = item.contact.avatarColorHex,
            size = 50.dp,
            showOnlineBadge = true,
            isOnline = item.contact.isOnline
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Center: Name & Last Message snippet
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Text(
                    text = DateTimeUtils.formatChatListTime(item.chat.lastMessageTimestamp),
                    fontSize = 11.5.sp,
                    color = if (item.chat.unreadCount > 0) UnreadBadgeGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (item.contact.isTyping) {
                        Text(
                            text = "typing...",
                            fontSize = 13.5.sp,
                            color = WhatsAppGreen,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        // Tick icon on last message
                        StatusTickIcon(
                            status = item.chat.lastMessageStatus,
                            modifier = Modifier.padding(end = 4.dp),
                            size = 14.dp
                        )

                        Text(
                            text = item.chat.lastMessageText.ifBlank { "Tap to start conversation" },
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.chat.hasScheduledMessages) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Scheduled queued",
                                    tint = StatusScheduledAmber,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Scheduled",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }

                    if (item.chat.isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    if (item.chat.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(UnreadBadgeGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.chat.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Long press dropdown menu
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (item.chat.isPinned) "Unpin Chat" else "Pin Chat") },
                leadingIcon = {
                    Icon(
                        if (item.chat.isPinned) Icons.Outlined.PushPin else Icons.Default.PushPin,
                        contentDescription = null
                    )
                },
                onClick = {
                    showMenu = false
                    onTogglePin()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete Chat", color = Color.Red) },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                },
                onClick = {
                    showMenu = false
                    onDelete()
                }
            )
        }
    }
}
