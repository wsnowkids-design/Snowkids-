package com.example.data.repository

import com.example.data.database.AppDatabase
import com.example.data.entity.ChatEntity
import com.example.data.entity.ChatWithContact
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageEntity
import com.example.data.entity.MessageWithChatAndContact
import com.example.data.model.MediaType
import com.example.data.model.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatRepository(
    private val database: AppDatabase,
    private val scope: CoroutineScope
) {
    private val contactDao = database.contactDao()
    private val chatDao = database.chatDao()
    private val messageDao = database.messageDao()

    val allChats: Flow<List<ChatWithContact>> = chatDao.getAllChatsWithContact()
    val allScheduledMessages: Flow<List<MessageWithChatAndContact>> = messageDao.getAllScheduledMessages()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()

    fun getMessagesForChat(chatId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChat(chatId)
    }

    fun getChatWithContact(chatId: Long): Flow<ChatWithContact?> {
        return chatDao.getChatWithContactById(chatId)
    }

    fun searchMessages(query: String): Flow<List<MessageEntity>> {
        return messageDao.searchMessages(query)
    }

    suspend fun getOrCreateChatForContact(contact: ContactEntity): Long = withContext(Dispatchers.IO) {
        val existingChat = chatDao.getChatByContactId(contact.id)
        if (existingChat != null) {
            existingChat.id
        } else {
            val newChat = ChatEntity(
                contactId = contact.id,
                lastMessageText = "",
                lastMessageTimestamp = System.currentTimeMillis(),
                lastMessageStatus = MessageStatus.READ
            )
            chatDao.insertChat(newChat)
        }
    }

    suspend fun createNewContact(name: String, phone: String, status: String): Long = withContext(Dispatchers.IO) {
        val randomColors = listOf(
            0xFF008069, 0xFF128C7E, 0xFFE91E63, 0xFF3F51B5, 0xFF9C27B0,
            0xFFFF5722, 0xFF009688, 0xFF673AB7, 0xFF4CAF50, 0xFF2196F3
        )
        val contact = ContactEntity(
            name = name.trim(),
            phone = phone.trim(),
            statusMessage = if (status.isNotBlank()) status.trim() else "Hey there! I am using WhatsChat.",
            avatarColorHex = randomColors.random(),
            isOnline = true,
            lastSeen = "online"
        )
        val contactId = contactDao.insertContact(contact)
        val chat = ChatEntity(
            contactId = contactId,
            lastMessageText = "Tap here to start chatting",
            lastMessageTimestamp = System.currentTimeMillis(),
            lastMessageStatus = MessageStatus.READ
        )
        chatDao.insertChat(chat)
        contactId
    }

    suspend fun sendMessage(
        chatId: Long,
        contactId: Long,
        text: String,
        isOnline: Boolean,
        mediaType: MediaType = MediaType.NONE,
        mediaUri: String? = null,
        mediaCaption: String? = null,
        voiceDurationSeconds: Int = 0
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val initialStatus = if (isOnline) MessageStatus.SENT else MessageStatus.PENDING_OFFLINE

        val message = MessageEntity(
            chatId = chatId,
            contactId = contactId,
            text = text,
            timestamp = now,
            isOutgoing = true,
            status = initialStatus,
            mediaType = mediaType,
            mediaUri = mediaUri,
            mediaCaption = mediaCaption,
            voiceDurationSeconds = voiceDurationSeconds
        )

        val messageId = messageDao.insertMessage(message)

        val previewText = when (mediaType) {
            MediaType.IMAGE -> "📷 Photo${if (!mediaCaption.isNullOrBlank()) ": $mediaCaption" else ""}"
            MediaType.VOICE_NOTE -> "🎤 Voice message ($voiceDurationSeconds s)"
            MediaType.DOCUMENT -> "📄 Document"
            MediaType.LOCATION -> "📍 Location"
            MediaType.NONE -> text
        }

        updateChatLastMessage(chatId, previewText, now, initialStatus)

        // If online, simulate network delivery pipeline: SENT -> DELIVERED -> READ -> Auto Reply
        if (isOnline) {
            scope.launch(Dispatchers.IO) {
                simulateDeliveryAndReply(messageId, chatId, contactId, text)
            }
        }

        messageId
    }

    suspend fun scheduleMessage(
        chatId: Long,
        contactId: Long,
        text: String,
        scheduledTimestamp: Long,
        note: String? = null
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            chatId = chatId,
            contactId = contactId,
            text = text,
            timestamp = now,
            scheduledTimestamp = scheduledTimestamp,
            isScheduled = true,
            isOutgoing = true,
            status = MessageStatus.SCHEDULED,
            scheduleNote = note
        )

        val messageId = messageDao.insertMessage(message)
        chatDao.updateScheduledStatus(chatId, true)

        updateChatLastMessage(
            chatId = chatId,
            lastText = "🕒 Scheduled: $text",
            timestamp = now,
            status = MessageStatus.SCHEDULED
        )

        messageId
    }

    suspend fun rescheduleMessage(
        messageId: Long,
        newTimestamp: Long,
        newText: String,
        note: String?
    ) = withContext(Dispatchers.IO) {
        messageDao.rescheduleMessage(messageId, newText, newTimestamp, note)
    }

    suspend fun sendScheduledMessageNow(
        messageId: Long,
        isOnline: Boolean
    ) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId) ?: return@withContext
        val now = System.currentTimeMillis()
        val targetStatus = if (isOnline) MessageStatus.SENT else MessageStatus.PENDING_OFFLINE

        val updated = msg.copy(
            isScheduled = false,
            timestamp = now,
            status = targetStatus
        )
        messageDao.updateMessage(updated)

        updateChatLastMessage(msg.chatId, msg.text, now, targetStatus)
        refreshChatScheduledStatus(msg.chatId)

        if (isOnline) {
            scope.launch(Dispatchers.IO) {
                simulateDeliveryAndReply(messageId, msg.chatId, msg.contactId, msg.text)
            }
        }
    }

    suspend fun cancelScheduledMessage(messageId: Long) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId) ?: return@withContext
        messageDao.deleteMessageById(messageId)
        refreshChatScheduledStatus(msg.chatId)
    }

    suspend fun deleteMessage(messageId: Long) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId) ?: return@withContext
        messageDao.deleteMessageById(messageId)
        refreshChatScheduledStatus(msg.chatId)
    }

    suspend fun setChatPinned(chatId: Long, isPinned: Boolean) = withContext(Dispatchers.IO) {
        chatDao.updatePinned(chatId, isPinned)
    }

    suspend fun markChatAsRead(chatId: Long) = withContext(Dispatchers.IO) {
        chatDao.markChatAsRead(chatId)
    }

    suspend fun deleteChat(chatId: Long) = withContext(Dispatchers.IO) {
        chatDao.deleteChatById(chatId)
    }

    suspend fun toggleReaction(messageId: Long, emoji: String) = withContext(Dispatchers.IO) {
        val msg = messageDao.getMessageById(messageId) ?: return@withContext
        val newReaction = if (msg.reaction == emoji) null else emoji
        messageDao.updateMessage(msg.copy(reaction = newReaction))
    }

    suspend fun processDueScheduledMessages(currentTime: Long, isOnline: Boolean) = withContext(Dispatchers.IO) {
        val dueMessages = messageDao.getDueScheduledMessages(currentTime)
        for (msg in dueMessages) {
            val targetStatus = if (isOnline) MessageStatus.SENT else MessageStatus.PENDING_OFFLINE
            val updated = msg.copy(
                isScheduled = false,
                timestamp = System.currentTimeMillis(),
                status = targetStatus
            )
            messageDao.updateMessage(updated)
            updateChatLastMessage(msg.chatId, msg.text, updated.timestamp, targetStatus)
            refreshChatScheduledStatus(msg.chatId)

            if (isOnline) {
                scope.launch(Dispatchers.IO) {
                    simulateDeliveryAndReply(msg.id, msg.chatId, msg.contactId, msg.text)
                }
            }
        }
    }

    suspend fun flushOfflineMessages() = withContext(Dispatchers.IO) {
        val pending = messageDao.getPendingOfflineMessages()
        for (msg in pending) {
            val now = System.currentTimeMillis()
            messageDao.updateMessageStatus(msg.id, MessageStatus.SENT)
            updateChatLastMessage(msg.chatId, msg.text, now, MessageStatus.SENT)
            scope.launch(Dispatchers.IO) {
                simulateDeliveryAndReply(msg.id, msg.chatId, msg.contactId, msg.text)
            }
        }
    }

    private suspend fun refreshChatScheduledStatus(chatId: Long) {
        val count = messageDao.countScheduledForChat(chatId)
        chatDao.updateScheduledStatus(chatId, count > 0)
    }

    private suspend fun updateChatLastMessage(
        chatId: Long,
        lastText: String,
        timestamp: Long,
        status: MessageStatus
    ) {
        val chat = chatDao.getChatByContactId(chatId) // Note: get chat by ID check
        // Or update directly via SQL or fetch chat:
        val existing = database.openHelper.writableDatabase
        existing.execSQL(
            "UPDATE chats SET lastMessageText = ?, lastMessageTimestamp = ?, lastMessageStatus = ? WHERE id = ?",
            arrayOf(lastText, timestamp, status.name, chatId)
        )
    }

    private suspend fun simulateDeliveryAndReply(
        messageId: Long,
        chatId: Long,
        contactId: Long,
        sentText: String
    ) {
        // Step 1: Deliver after 800ms
        delay(800)
        messageDao.updateMessageStatus(messageId, MessageStatus.DELIVERED)
        database.openHelper.writableDatabase.execSQL(
            "UPDATE chats SET lastMessageStatus = 'DELIVERED' WHERE id = ?",
            arrayOf(chatId)
        )

        // Step 2: Read after 1200ms
        delay(1200)
        messageDao.updateMessageStatus(messageId, MessageStatus.READ)
        database.openHelper.writableDatabase.execSQL(
            "UPDATE chats SET lastMessageStatus = 'READ' WHERE id = ?",
            arrayOf(chatId)
        )

        // Step 3: Contact typing indicator & automated reply
        val contact = contactDao.getContactByIdDirect(contactId) ?: return
        delay(1000)
        contactDao.updateTypingStatus(contactId, true)

        delay(2000)
        contactDao.updateTypingStatus(contactId, false)

        val replyText = generateContextualReply(sentText, contact.name)
        val incomingMessage = MessageEntity(
            chatId = chatId,
            contactId = contactId,
            text = replyText,
            timestamp = System.currentTimeMillis(),
            isOutgoing = false,
            status = MessageStatus.READ
        )
        messageDao.insertMessage(incomingMessage)

        database.openHelper.writableDatabase.execSQL(
            "UPDATE chats SET lastMessageText = ?, lastMessageTimestamp = ?, lastMessageStatus = 'READ' WHERE id = ?",
            arrayOf(replyText, incomingMessage.timestamp, chatId)
        )
    }

    private fun generateContextualReply(userMessage: String, contactName: String): String {
        val lower = userMessage.lowercase()
        return when {
            lower.contains("schedule") || lower.contains("later") || lower.contains("time") ->
                "Received your scheduled note! Thanks for queuing this up."
            lower.contains("report") || lower.contains("update") || lower.contains("project") ->
                "Got the report! Looking through it right away 👍"
            lower.contains("meeting") || lower.contains("standup") || lower.contains("call") ->
                "I'll be there! Setting a reminder on my calendar."
            lower.contains("hello") || lower.contains("hey") || lower.contains("hi") ->
                "Hey! Good to hear from you. How are things going?"
            lower.contains("dinner") || lower.contains("lunch") || lower.contains("food") ->
                "Sounds delicious! Can't wait! 😋"
            lower.contains("test") || lower.contains("offline") ->
                "Test received loud and clear! The offline & scheduling pipeline works seamlessly."
            else ->
                "Thanks for the message! Got it on my end."
        }
    }
}
