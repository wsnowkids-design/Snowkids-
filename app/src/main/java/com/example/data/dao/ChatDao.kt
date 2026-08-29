package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.entity.ChatEntity
import com.example.data.entity.ChatWithContact
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Transaction
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTimestamp DESC")
    fun getAllChatsWithContact(): Flow<List<ChatWithContact>>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun getChatById(chatId: Long): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE contactId = :contactId LIMIT 1")
    suspend fun getChatByContactId(contactId: Long): ChatEntity?

    @Transaction
    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun getChatWithContactById(chatId: Long): Flow<ChatWithContact?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity): Long

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("UPDATE chats SET isPinned = :isPinned WHERE id = :chatId")
    suspend fun updatePinned(chatId: Long, isPinned: Boolean)

    @Query("UPDATE chats SET unreadCount = 0 WHERE id = :chatId")
    suspend fun markChatAsRead(chatId: Long)

    @Query("UPDATE chats SET draftText = :draft WHERE id = :chatId")
    suspend fun updateDraft(chatId: Long, draft: String)

    @Query("UPDATE chats SET hasScheduledMessages = :hasScheduled WHERE id = :chatId")
    suspend fun updateScheduledStatus(chatId: Long, hasScheduled: Boolean)

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChatById(chatId: Long)
}
