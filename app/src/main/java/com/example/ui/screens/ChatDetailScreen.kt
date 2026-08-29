package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ChatWithContact
import com.example.data.entity.MessageEntity
import com.example.data.model.MediaType
import com.example.data.model.MessageStatus
import com.example.ui.components.AvatarView
import com.example.ui.components.DateHeaderChip
import com.example.ui.components.StatusTickIcon
import com.example.ui.components.WhatsAppDoodleCanvas
import com.example.ui.dialogs.AttachOptionsSheet
import com.example.ui.theme.BubbleIncomingLight
import com.example.ui.theme.BubbleOutgoingLight
import com.example.ui.theme.StatusScheduledAmber
import com.example.ui.theme.StatusScheduledBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppTeal
import com.example.ui.theme.WhatsAppTealDark
import com.example.ui.utils.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chatWithContact: ChatWithContact,
    messages: List<MessageEntity>,
    isOnline: Boolean,
    onBack: () -> Unit,
    onSendMessage: (text: String) -> Unit,
    onOpenScheduleDialog: () -> Unit,
    onEditScheduledMessage: (MessageEntity) -> Unit,
    onSendScheduledNow: (messageId: Long) -> Unit,
    onCancelScheduledMessage: (messageId: Long) -> Unit,
    onDeleteMessage: (messageId: Long) -> Unit,
    onToggleReaction: (messageId: Long, emoji: String) -> Unit,
    onSendMediaDemo: (type: MediaType, caption: String?, voiceSeconds: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Auto-scroll to bottom on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { /* open contact detail */ }
                            .padding(vertical = 4.dp)
                    ) {
                        AvatarView(
                            name = chatWithContact.contact.name,
                            avatarColorHex = chatWithContact.contact.avatarColorHex,
                            size = 38.dp,
                            showOnlineBadge = true,
                            isOnline = isOnline && chatWithContact.contact.isOnline
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = chatWithContact.contact.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (chatWithContact.contact.isTyping) {
                                    "typing..."
                                } else if (!isOnline) {
                                    "offline mode"
                                } else if (chatWithContact.contact.isOnline) {
                                    "online"
                                } else {
                                    "last seen ${chatWithContact.contact.lastSeen}"
                                },
                                fontSize = 11.5.sp,
                                color = if (chatWithContact.contact.isTyping) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Voice Call simulation */ }) {
                        Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = Color.White)
                    }
                    IconButton(onClick = { /* Video Call simulation */ }) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = Color.White)
                    }
                    Box {
                        IconButton(onClick = { showOptionsMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Schedule a Message 🕒") },
                                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = StatusScheduledAmber) },
                                onClick = {
                                    showOptionsMenu = false
                                    onOpenScheduleDialog()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Send Photo Demo 📷") },
                                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                                onClick = {
                                    showOptionsMenu = false
                                    onSendMediaDemo(MediaType.IMAGE, "Sunset view from the hills 🌄", 0)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Send Voice Note Demo 🎤") },
                                leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null) },
                                onClick = {
                                    showOptionsMenu = false
                                    onSendMediaDemo(MediaType.VOICE_NOTE, null, 14)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WhatsAppTealDark
                )
            )
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("chat_detail_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Background Canvas
            WhatsAppDoodleCanvas()

            Column(modifier = Modifier.fillMaxSize()) {
                // Messages list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 10.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DateHeaderChip(text = "TODAY")
                        }
                    }

                    items(messages, key = { it.id }) { message ->
                        MessageBubbleItem(
                            message = message,
                            onEditScheduled = { onEditScheduledMessage(message) },
                            onSendScheduledNow = { onSendScheduledNow(message.id) },
                            onCancelScheduled = { onCancelScheduledMessage(message.id) },
                            onDelete = { onDeleteMessage(message.id) },
                            onToggleReaction = { emoji -> onToggleReaction(message.id, emoji) }
                        )
                    }
                }

                // Bottom Input Bar
                ChatBottomInputBar(
                    text = inputText,
                    onTextChanged = { inputText = it },
                    onSend = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    onOpenSchedule = onOpenScheduleDialog,
                    onOpenAttachSheet = { showAttachSheet = true }
                )
            }
        }
    }

    if (showAttachSheet) {
        AttachOptionsSheet(
            onDismiss = { showAttachSheet = false },
            onScheduleSelected = onOpenScheduleDialog,
            onSendPhotoDemo = { onSendMediaDemo(MediaType.IMAGE, "Architecture diagram document", 0) },
            onSendVoiceNoteDemo = { onSendMediaDemo(MediaType.VOICE_NOTE, null, 24) },
            onSendDocDemo = { onSendMediaDemo(MediaType.DOCUMENT, "Project_Requirements.pdf", 0) },
            onSendLocationDemo = { onSendMediaDemo(MediaType.LOCATION, "Live Location Shared", 0) }
        )
    }
}

@Composable
private fun MessageBubbleItem(
    message: MessageEntity,
    onEditScheduled: () -> Unit,
    onSendScheduledNow: () -> Unit,
    onCancelScheduled: () -> Unit,
    onDelete: () -> Unit,
    onToggleReaction: (String) -> Unit
) {
    val isOutgoing = message.isOutgoing
    val isScheduled = message.isScheduled && message.status == MessageStatus.SCHEDULED

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = if (isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isOutgoing) 12.dp else 2.dp,
                bottomEnd = if (isOutgoing) 2.dp else 12.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isScheduled -> StatusScheduledBg
                    isOutgoing -> BubbleOutgoingLight
                    else -> BubbleIncomingLight
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .widthIn(min = 90.dp, max = 320.dp)
                .testTag("message_bubble_${message.id}")
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = if (isScheduled) 8.dp else 6.dp
                )
            ) {
                // Scheduled Banner inside bubble
                if (isScheduled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = StatusScheduledAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "SCHEDULED",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = Color(0xFFB45309)
                            )
                        }

                        Text(
                            text = DateTimeUtils.formatScheduledTimeRemaining(message.scheduledTimestamp ?: 0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB45309)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Media rendering if present
                when (message.mediaType) {
                    MediaType.IMAGE -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F766E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Photo Attachment",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    MediaType.VOICE_NOTE -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x15008069))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(WhatsAppTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = WhatsAppTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "0:${if (message.voiceDurationSeconds < 10) "0" else ""}${message.voiceDurationSeconds}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    MediaType.DOCUMENT -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x10000000))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = WhatsAppTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = message.text,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    else -> {}
                }

                // Text body
                if (message.mediaType != MediaType.DOCUMENT && message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        fontSize = 14.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp
                    )
                }

                // Schedule note if any
                if (!message.scheduleNote.isNullOrBlank()) {
                    Text(
                        text = "📌 Note: ${message.scheduleNote}",
                        fontSize = 11.5.sp,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Time + Delivery Status Ticks
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = DateTimeUtils.formatMessageTime(message.timestamp),
                        fontSize = 10.5.sp,
                        color = TextSecondary
                    )

                    if (isOutgoing) {
                        StatusTickIcon(
                            status = message.status,
                            size = 13.dp
                        )
                    }
                }

                // Scheduled Card Quick Actions
                if (isScheduled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onEditScheduled,
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Edit", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onSendScheduledNow,
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppTeal),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(32.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Send Now", fontSize = 11.sp)
                        }
                    }
                }

                // Emoji Reaction Badge
                if (!message.reaction.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { onToggleReaction(message.reaction) }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = message.reaction, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBottomInputBar(
    text: String,
    onTextChanged: (String) -> Unit,
    onSend: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenAttachSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left text pill
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                IconButton(
                    onClick = { /* Emoji picker toggle */ },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEmotions,
                        contentDescription = "Emoji",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextField(
                    value = text,
                    onValueChange = onTextChanged,
                    placeholder = { Text("Message", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() })
                )

                // Schedule Message Button right on bar!
                IconButton(
                    onClick = onOpenSchedule,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("schedule_message_quick_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Schedule for later",
                        tint = StatusScheduledAmber
                    )
                }

                // Attach button
                IconButton(
                    onClick = onOpenAttachSheet,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("attach_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Attach",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (text.isBlank()) {
                    IconButton(
                        onClick = onOpenAttachSheet,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Mic or Send Button
        FilledIconButton(
            onClick = {
                if (text.isNotBlank()) onSend()
                else onOpenAttachSheet()
            },
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = WhatsAppTeal
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag("chat_send_button")
        ) {
            Icon(
                imageVector = if (text.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                contentDescription = if (text.isNotBlank()) "Send" else "Voice Note",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
