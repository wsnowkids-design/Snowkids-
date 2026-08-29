package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.OfflineStatusControl
import com.example.ui.dialogs.EditScheduledMessageDialog
import com.example.ui.dialogs.NewChatDialog
import com.example.ui.dialogs.ScheduleMessageDialog
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusScheduledAmber
import com.example.ui.theme.UnreadBadgeGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppTealDark
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.MainTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
    val activeChatWithContact by viewModel.activeChatWithContact.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val filterType by viewModel.filterType.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val filteredChats by viewModel.filteredChats.collectAsStateWithLifecycle()
    val scheduledMessages by viewModel.allScheduledMessages.collectAsStateWithLifecycle()
    val allContacts by viewModel.allContacts.collectAsStateWithLifecycle()

    val showScheduleDialog by viewModel.showScheduleDialog.collectAsStateWithLifecycle()
    val editingScheduledMessage by viewModel.editingScheduledMessage.collectAsStateWithLifecycle()
    val showNewChatDialog by viewModel.showNewChatDialog.collectAsStateWithLifecycle()

    var isSearchActive by remember { mutableStateOf(false) }
    var showTopMenu by remember { mutableStateOf(false) }

    // If an active chat is selected, show the full chat screen
    if (activeChatId != null && activeChatWithContact != null) {
        ChatDetailScreen(
            chatWithContact = activeChatWithContact!!,
            messages = activeChatMessages,
            isOnline = isOnline,
            onBack = { viewModel.closeChat() },
            onSendMessage = { text -> viewModel.sendTextMessage(text) },
            onOpenScheduleDialog = { viewModel.setShowScheduleDialog(true) },
            onEditScheduledMessage = { msg -> viewModel.setEditingScheduledMessage(msg) },
            onSendScheduledNow = { msgId -> viewModel.sendScheduledNow(msgId) },
            onCancelScheduledMessage = { msgId -> viewModel.cancelScheduledMessage(msgId) },
            onDeleteMessage = { msgId -> viewModel.deleteMessage(msgId) },
            onToggleReaction = { msgId, emoji -> viewModel.toggleReaction(msgId, emoji) },
            onSendMediaDemo = { type, caption, voiceSec -> viewModel.sendMediaDemo(type, caption, voiceSec) }
        )

        // Dialogs in chat detail context
        if (showScheduleDialog) {
            ScheduleMessageDialog(
                recipientName = activeChatWithContact!!.contact.name,
                onDismiss = { viewModel.setShowScheduleDialog(false) },
                onScheduleConfirmed = { text, timestamp, note ->
                    viewModel.scheduleMessage(text, timestamp, note)
                }
            )
        }

        if (editingScheduledMessage != null) {
            EditScheduledMessageDialog(
                message = editingScheduledMessage!!,
                recipientName = activeChatWithContact!!.contact.name,
                onDismiss = { viewModel.setEditingScheduledMessage(null) },
                onSendNow = { msgId -> viewModel.sendScheduledNow(msgId) },
                onCancelSchedule = { msgId -> viewModel.cancelScheduledMessage(msgId) },
                onSaveEdits = { msgId, newText, newTime, note ->
                    viewModel.rescheduleMessage(msgId, newText, newTime, note)
                }
            )
        }
        return
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(WhatsAppTealDark)) {
                TopAppBar(
                    title = {
                        if (isSearchActive) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text("Search messages, contacts...", color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("main_search_input")
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "WhatsChat",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                // Live status badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isOnline) Color(0x3325D366) else Color(0x33EF4444))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                                            contentDescription = null,
                                            tint = if (isOnline) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = if (isOnline) "Online" else "Offline",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOnline) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        if (isSearchActive) {
                            IconButton(
                                onClick = {
                                    isSearchActive = false
                                    viewModel.setSearchQuery("")
                                },
                                modifier = Modifier.testTag("close_search_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close search", tint = Color.White)
                            }
                        } else {
                            IconButton(
                                onClick = { isSearchActive = true },
                                modifier = Modifier.testTag("open_search_button")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                            }

                            Box {
                                IconButton(
                                    onClick = { showTopMenu = true },
                                    modifier = Modifier.testTag("main_more_options_button")
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Color.White)
                                }

                                DropdownMenu(
                                    expanded = showTopMenu,
                                    onDismissRequest = { showTopMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("New Contact / Chat") },
                                        leadingIcon = { Icon(Icons.Default.Chat, contentDescription = null) },
                                        onClick = {
                                            showTopMenu = false
                                            viewModel.setShowNewChatDialog(true)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Scheduled Queue (${scheduledMessages.size})") },
                                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = StatusScheduledAmber) },
                                        onClick = {
                                            showTopMenu = false
                                            viewModel.selectTab(MainTab.SCHEDULED_QUEUE)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (isOnline) "Switch to Offline Mode" else "Switch to Online Mode") },
                                        leadingIcon = {
                                            Icon(
                                                if (isOnline) Icons.Default.WifiOff else Icons.Default.Wifi,
                                                contentDescription = null,
                                                tint = if (isOnline) StatusOfflineRed else WhatsAppGreen
                                            )
                                        },
                                        onClick = {
                                            showTopMenu = false
                                            viewModel.toggleOnlineMode(!isOnline)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = WhatsAppTealDark
                    )
                )

                // Tab Row: Chats, Scheduled Queue, Status, Calls
                PrimaryTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = WhatsAppTealDark,
                    contentColor = Color.White,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTab.ordinal),
                            color = Color.White,
                            width = 60.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == MainTab.CHATS,
                        onClick = { viewModel.selectTab(MainTab.CHATS) },
                        text = {
                            Text(
                                text = "CHATS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selectedTab == MainTab.CHATS) Color.White else Color.White.copy(alpha = 0.7f)
                            )
                        },
                        modifier = Modifier.testTag("tab_chats")
                    )

                    Tab(
                        selected = selectedTab == MainTab.SCHEDULED_QUEUE,
                        onClick = { viewModel.selectTab(MainTab.SCHEDULED_QUEUE) },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "SCHEDULED",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == MainTab.SCHEDULED_QUEUE) Color.White else Color.White.copy(alpha = 0.7f)
                                )
                                if (scheduledMessages.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(StatusScheduledAmber)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = scheduledMessages.size.toString(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("tab_scheduled_queue")
                    )

                    Tab(
                        selected = selectedTab == MainTab.STATUS,
                        onClick = { viewModel.selectTab(MainTab.STATUS) },
                        text = {
                            Text(
                                text = "STATUS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selectedTab == MainTab.STATUS) Color.White else Color.White.copy(alpha = 0.7f)
                            )
                        },
                        modifier = Modifier.testTag("tab_status")
                    )

                    Tab(
                        selected = selectedTab == MainTab.CALLS,
                        onClick = { viewModel.selectTab(MainTab.CALLS) },
                        text = {
                            Text(
                                text = "CALLS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selectedTab == MainTab.CALLS) Color.White else Color.White.copy(alpha = 0.7f)
                            )
                        },
                        modifier = Modifier.testTag("tab_calls")
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.setShowNewChatDialog(true) },
                containerColor = WhatsAppGreen,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("new_chat_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "New Chat",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Offline Status Quick Toggle Bar
            OfflineStatusControl(
                isOnline = isOnline,
                onToggleOnline = { viewModel.toggleOnlineMode(it) }
            )

            // Active Tab Content
            when (selectedTab) {
                MainTab.CHATS -> {
                    ChatListScreen(
                        chats = filteredChats,
                        filterType = filterType,
                        onFilterChanged = { viewModel.setFilterType(it) },
                        onChatClick = { chatId -> viewModel.openChat(chatId) },
                        onTogglePin = { chatId, isPinned -> viewModel.setChatPinned(chatId, isPinned) },
                        onDeleteChat = { chatId -> viewModel.deleteChat(chatId) },
                        onOpenScheduledTab = { viewModel.selectTab(MainTab.SCHEDULED_QUEUE) }
                    )
                }
                MainTab.SCHEDULED_QUEUE -> {
                    ScheduledQueueScreen(
                        scheduledMessages = scheduledMessages,
                        isOnline = isOnline,
                        onOpenChat = { chatId -> viewModel.openChat(chatId) },
                        onEditScheduledMessage = { msg -> viewModel.setEditingScheduledMessage(msg) },
                        onSendNow = { msgId -> viewModel.sendScheduledNow(msgId) },
                        onCancelSchedule = { msgId -> viewModel.cancelScheduledMessage(msgId) }
                    )
                }
                MainTab.STATUS -> {
                    StatusTabScreen(contacts = allContacts)
                }
                MainTab.CALLS -> {
                    CallsTabScreen(contacts = allContacts)
                }
            }
        }
    }

    // Global New Chat / Contacts Dialog
    if (showNewChatDialog) {
        NewChatDialog(
            contacts = allContacts,
            onDismiss = { viewModel.setShowNewChatDialog(false) },
            onSelectContact = { contact -> viewModel.openChatForContact(contact) },
            onCreateNewContact = { name, phone, status ->
                viewModel.createNewContactAndChat(name, phone, status)
            }
        )
    }

    // Global Edit Scheduled Message Dialog
    if (editingScheduledMessage != null) {
        val targetContact = allContacts.find { it.id == editingScheduledMessage!!.contactId }
        EditScheduledMessageDialog(
            message = editingScheduledMessage!!,
            recipientName = targetContact?.name ?: "Contact",
            onDismiss = { viewModel.setEditingScheduledMessage(null) },
            onSendNow = { msgId -> viewModel.sendScheduledNow(msgId) },
            onCancelSchedule = { msgId -> viewModel.cancelScheduledMessage(msgId) },
            onSaveEdits = { msgId, newText, newTime, note ->
                viewModel.rescheduleMessage(msgId, newText, newTime, note)
            }
        )
    }
}
