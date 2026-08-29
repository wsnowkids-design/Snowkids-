package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.ChatEntity
import com.example.data.entity.ChatWithContact
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageEntity
import com.example.data.entity.MessageWithChatAndContact
import com.example.data.model.MediaType
import com.example.data.model.MessageStatus
import com.example.data.repository.ChatRepository
import com.example.scheduler.MessageDeliveryEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ChatFilterType {
    ALL,
    UNREAD,
    SCHEDULED,
    GROUPS
}

enum class MainTab {
    CHATS,
    SCHEDULED_QUEUE,
    STATUS,
    CALLS
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = ChatRepository(database, viewModelScope)
    private val deliveryEngine = MessageDeliveryEngine(repository, viewModelScope)

    val isOnline: StateFlow<Boolean> = deliveryEngine.isOnline

    private val _selectedTab = MutableStateFlow(MainTab.CHATS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _filterType = MutableStateFlow(ChatFilterType.ALL)
    val filterType: StateFlow<ChatFilterType> = _filterType.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeChatId = MutableStateFlow<Long?>(null)
    val activeChatId: StateFlow<Long?> = _activeChatId.asStateFlow()

    private val _showScheduleDialog = MutableStateFlow(false)
    val showScheduleDialog: StateFlow<Boolean> = _showScheduleDialog.asStateFlow()

    private val _editingScheduledMessage = MutableStateFlow<MessageEntity?>(null)
    val editingScheduledMessage: StateFlow<MessageEntity?> = _editingScheduledMessage.asStateFlow()

    private val _showNewChatDialog = MutableStateFlow(false)
    val showNewChatDialog: StateFlow<Boolean> = _showNewChatDialog.asStateFlow()

    val allContacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allScheduledMessages: StateFlow<List<MessageWithChatAndContact>> = repository.allScheduledMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Raw chats list from DB
    private val rawChats: StateFlow<List<ChatWithContact>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered chats based on tab/chip filters & search query
    val filteredChats: StateFlow<List<ChatWithContact>> = combine(
        rawChats,
        _filterType,
        _searchQuery
    ) { chats, filter, query ->
        var list = chats

        // Apply tab filter
        list = when (filter) {
            ChatFilterType.ALL -> list
            ChatFilterType.UNREAD -> list.filter { it.chat.unreadCount > 0 }
            ChatFilterType.SCHEDULED -> list.filter { it.chat.hasScheduledMessages }
            ChatFilterType.GROUPS -> list.filter { it.contact.name.contains("Group") || it.contact.name.contains("Team") }
        }

        // Apply search query
        if (query.isNotBlank()) {
            list = list.filter {
                it.contact.name.contains(query, ignoreCase = true) ||
                        it.chat.lastMessageText.contains(query, ignoreCase = true)
            }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Messages for current active chat
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId == null) flowOf(emptyList())
            else repository.getMessagesForChat(chatId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatWithContact: StateFlow<ChatWithContact?> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId == null) flowOf(null)
            else repository.getChatWithContact(chatId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun setFilterType(filter: ChatFilterType) {
        _filterType.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleOnlineMode(online: Boolean) {
        deliveryEngine.setOnlineMode(online)
    }

    fun openChat(chatId: Long) {
        _activeChatId.value = chatId
        viewModelScope.launch(Dispatchers.IO) {
            repository.markChatAsRead(chatId)
        }
    }

    fun closeChat() {
        _activeChatId.value = null
    }

    fun setShowScheduleDialog(show: Boolean) {
        _showScheduleDialog.value = show
    }

    fun setEditingScheduledMessage(message: MessageEntity?) {
        _editingScheduledMessage.value = message
    }

    fun setShowNewChatDialog(show: Boolean) {
        _showNewChatDialog.value = show
    }

    fun sendTextMessage(text: String) {
        val chatId = _activeChatId.value ?: return
        val currentChat = activeChatWithContact.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            repository.sendMessage(
                chatId = chatId,
                contactId = currentChat.contact.id,
                text = text.trim(),
                isOnline = isOnline.value
            )
        }
    }

    fun scheduleMessage(text: String, scheduledTimestamp: Long, note: String?) {
        val chatId = _activeChatId.value ?: return
        val currentChat = activeChatWithContact.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            repository.scheduleMessage(
                chatId = chatId,
                contactId = currentChat.contact.id,
                text = text.trim(),
                scheduledTimestamp = scheduledTimestamp,
                note = note
            )
            _showScheduleDialog.value = false
        }
    }

    fun rescheduleMessage(messageId: Long, newText: String, newTimestamp: Long, note: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.rescheduleMessage(messageId, newTimestamp, newText, note)
            _editingScheduledMessage.value = null
        }
    }

    fun sendScheduledMessageNow(messageId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.sendScheduledMessageNow(messageId, isOnline.value)
            _editingScheduledMessage.value = null
        }
    }

    fun sendScheduledNow(messageId: Long) {
        sendScheduledMessageNow(messageId)
    }


    fun cancelScheduledMessage(messageId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.cancelScheduledMessage(messageId)
            _editingScheduledMessage.value = null
        }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMessage(messageId)
        }
    }

    fun toggleReaction(messageId: Long, emoji: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleReaction(messageId, emoji)
        }
    }

    fun setChatPinned(chatId: Long, isPinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setChatPinned(chatId, isPinned)
        }
    }

    fun deleteChat(chatId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteChat(chatId)
            if (_activeChatId.value == chatId) {
                _activeChatId.value = null
            }
        }
    }

    fun openChatForContact(contact: ContactEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val chatId = repository.getOrCreateChatForContact(contact)
            _showNewChatDialog.value = false
            _activeChatId.value = chatId
        }
    }

    fun createNewContactAndChat(name: String, phone: String, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val contactId = repository.createNewContact(name, phone, status)
            val contact = ContactEntity(id = contactId, name = name, phone = phone)
            val chatId = repository.getOrCreateChatForContact(contact)
            _showNewChatDialog.value = false
            _activeChatId.value = chatId
        }
    }

    fun sendMediaDemo(type: MediaType, caption: String? = null, voiceSeconds: Int = 0) {
        val chatId = _activeChatId.value ?: return
        val currentChat = activeChatWithContact.value ?: return

        val text = when (type) {
            MediaType.IMAGE -> caption ?: "Photo attachment"
            MediaType.VOICE_NOTE -> "Voice message (${voiceSeconds}s)"
            MediaType.DOCUMENT -> "Project_Specification_v2.pdf"
            MediaType.LOCATION -> "Shared Live Location 📍"
            else -> "Media item"
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.sendMessage(
                chatId = chatId,
                contactId = currentChat.contact.id,
                text = text,
                isOnline = isOnline.value,
                mediaType = type,
                mediaCaption = caption,
                voiceDurationSeconds = voiceSeconds
            )
        }
    }
}
