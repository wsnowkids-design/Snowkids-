package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ChatDao
import com.example.data.dao.ContactDao
import com.example.data.dao.MessageDao
import com.example.data.entity.ChatEntity
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageEntity
import com.example.data.model.MediaType
import com.example.data.model.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ContactEntity::class,
        ChatEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "whatschat_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(database: AppDatabase) {
            val contactDao = database.contactDao()
            val chatDao = database.chatDao()
            val messageDao = database.messageDao()

            val now = System.currentTimeMillis()
            val oneMinute = 60 * 1000L
            val oneHour = 60 * oneMinute
            val oneDay = 24 * oneHour

            // Sample Contacts
            val contact1 = ContactEntity(
                id = 1,
                name = "Sarah Jenkins",
                phone = "+1 (555) 234-5678",
                statusMessage = "At the gym 🏋️‍♂️ | Offline until evening",
                avatarColorHex = 0xFF008069,
                isOnline = true,
                isTyping = false,
                lastSeen = "online"
            )

            val contact2 = ContactEntity(
                id = 2,
                name = "Project Team 🚀",
                phone = "+1 (555) 987-6543",
                statusMessage = "Sprint planning at 10 AM",
                avatarColorHex = 0xFF128C7E,
                isOnline = false,
                isTyping = false,
                lastSeen = "today at 11:42 AM"
            )

            val contact3 = ContactEntity(
                id = 3,
                name = "Mom ❤️",
                phone = "+1 (555) 345-6789",
                statusMessage = "Family first 🌸",
                avatarColorHex = 0xFFE91E63,
                isOnline = true,
                isTyping = false,
                lastSeen = "online"
            )

            val contact4 = ContactEntity(
                id = 4,
                name = "David Chen",
                phone = "+1 (555) 456-7890",
                statusMessage = "Coding late nights ☕",
                avatarColorHex = 0xFF3F51B5,
                isOnline = false,
                isTyping = false,
                lastSeen = "yesterday at 9:15 PM"
            )

            val contact5 = ContactEntity(
                id = 5,
                name = "Elena Rostova",
                phone = "+1 (555) 567-8901",
                statusMessage = "Exploring new places ✈️",
                avatarColorHex = 0xFF9C27B0,
                isOnline = false,
                isTyping = false,
                lastSeen = "2 hours ago"
            )

            val contact6 = ContactEntity(
                id = 6,
                name = "Liam Walker",
                phone = "+1 (555) 678-9012",
                statusMessage = "Available for urgent calls only",
                avatarColorHex = 0xFFFF5722,
                isOnline = false,
                isTyping = false,
                lastSeen = "today at 08:30 AM"
            )

            contactDao.insertContacts(listOf(contact1, contact2, contact3, contact4, contact5, contact6))

            // Sample Chats
            val chat1 = ChatEntity(
                id = 1,
                contactId = 1,
                isPinned = true,
                unreadCount = 0,
                lastMessageText = "Don't forget tomorrow's meeting slides!",
                lastMessageTimestamp = now - 15 * oneMinute,
                lastMessageStatus = MessageStatus.READ,
                hasScheduledMessages = true
            )

            val chat2 = ChatEntity(
                id = 2,
                contactId = 2,
                isPinned = true,
                unreadCount = 2,
                lastMessageText = "Alex: I've updated the sprint backlog.",
                lastMessageTimestamp = now - 45 * oneMinute,
                lastMessageStatus = MessageStatus.DELIVERED,
                hasScheduledMessages = true
            )

            val chat3 = ChatEntity(
                id = 3,
                contactId = 3,
                isPinned = false,
                unreadCount = 0,
                lastMessageText = "Love you! See you for dinner on Sunday 🍲",
                lastMessageTimestamp = now - 2 * oneHour,
                lastMessageStatus = MessageStatus.READ,
                hasScheduledMessages = false
            )

            val chat4 = ChatEntity(
                id = 4,
                contactId = 4,
                isPinned = false,
                unreadCount = 0,
                lastMessageText = "Can you send the API documentation link?",
                lastMessageTimestamp = now - 5 * oneHour,
                lastMessageStatus = MessageStatus.READ,
                hasScheduledMessages = false
            )

            val chat5 = ChatEntity(
                id = 5,
                contactId = 5,
                isPinned = false,
                unreadCount = 1,
                lastMessageText = "Here are the photos from our hike!",
                lastMessageTimestamp = now - 1 * oneDay,
                lastMessageStatus = MessageStatus.SENT,
                hasScheduledMessages = false
            )

            chatDao.insertChat(chat1)
            chatDao.insertChat(chat2)
            chatDao.insertChat(chat3)
            chatDao.insertChat(chat4)
            chatDao.insertChat(chat5)

            // Sample Messages for Chat 1 (Sarah Jenkins)
            messageDao.insertMessage(
                MessageEntity(
                    id = 101,
                    chatId = 1,
                    contactId = 1,
                    text = "Hey! Did you get a chance to review the offline architecture draft?",
                    timestamp = now - 3 * oneHour,
                    isOutgoing = false,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 102,
                    chatId = 1,
                    contactId = 1,
                    text = "Yes, reviewed it! The local database cache and scheduling queue look super solid.",
                    timestamp = now - 2 * oneHour,
                    isOutgoing = true,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 103,
                    chatId = 1,
                    contactId = 1,
                    text = "Awesome. What time will you send the summary to the client?",
                    timestamp = now - 1 * oneHour,
                    isOutgoing = false,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 104,
                    chatId = 1,
                    contactId = 1,
                    text = "Don't forget tomorrow's meeting slides!",
                    timestamp = now - 15 * oneMinute,
                    isOutgoing = true,
                    status = MessageStatus.READ
                )
            )

            // Scheduled Message in Chat 1 (Due in 5 minutes for demo!)
            messageDao.insertMessage(
                MessageEntity(
                    id = 105,
                    chatId = 1,
                    contactId = 1,
                    text = "Hey Sarah, here is the scheduled project update report. Everything is running ahead of schedule!",
                    timestamp = now - 5 * oneMinute,
                    scheduledTimestamp = now + 5 * oneMinute,
                    isScheduled = true,
                    isOutgoing = true,
                    status = MessageStatus.SCHEDULED,
                    scheduleNote = "Scheduled for 5 mins later"
                )
            )

            // Sample Messages for Chat 2 (Project Team)
            messageDao.insertMessage(
                MessageEntity(
                    id = 201,
                    chatId = 2,
                    contactId = 2,
                    text = "Good morning team! Please submit your end-of-week task updates.",
                    timestamp = now - 3 * oneHour,
                    isOutgoing = false,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 202,
                    chatId = 2,
                    contactId = 2,
                    text = "Working on the scheduled message delivery worker right now. Works 100% offline!",
                    timestamp = now - 2 * oneHour,
                    isOutgoing = true,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 203,
                    chatId = 2,
                    contactId = 2,
                    text = "Alex: I've updated the sprint backlog.",
                    timestamp = now - 45 * oneMinute,
                    isOutgoing = false,
                    status = MessageStatus.DELIVERED
                )
            )

            // Scheduled Message in Chat 2 (Due in 20 minutes)
            messageDao.insertMessage(
                MessageEntity(
                    id = 204,
                    chatId = 2,
                    contactId = 2,
                    text = "Reminder: Team standup sync begins in 10 minutes on Meet.",
                    timestamp = now - 2 * oneMinute,
                    scheduledTimestamp = now + 20 * oneMinute,
                    isScheduled = true,
                    isOutgoing = true,
                    status = MessageStatus.SCHEDULED,
                    scheduleNote = "Standup reminder"
                )
            )

            // Sample Messages for Chat 3 (Mom)
            messageDao.insertMessage(
                MessageEntity(
                    id = 301,
                    chatId = 3,
                    contactId = 3,
                    text = "Hi sweetie, will you come over this weekend?",
                    timestamp = now - 4 * oneHour,
                    isOutgoing = false,
                    status = MessageStatus.READ
                )
            )
            messageDao.insertMessage(
                MessageEntity(
                    id = 302,
                    chatId = 3,
                    contactId = 3,
                    text = "Love you! See you for dinner on Sunday 🍲",
                    timestamp = now - 2 * oneHour,
                    isOutgoing = true,
                    status = MessageStatus.READ
                )
            )
        }
    }
}
