package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.entity.MessageEntity
import com.example.data.entity.MessageWithChatAndContact
import com.example.data.model.MessageStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: Long): Flow<List<MessageEntity>>

    @Transaction
    @Query("SELECT * FROM messages WHERE isScheduled = 1 AND status = 'SCHEDULED' ORDER BY scheduledTimestamp ASC")
    fun getAllScheduledMessages(): Flow<List<MessageWithChatAndContact>>

    @Query("SELECT * FROM messages WHERE isScheduled = 1 AND status = 'SCHEDULED' AND scheduledTimestamp <= :currentTime")
    suspend fun getDueScheduledMessages(currentTime: Long): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE status = 'PENDING_OFFLINE' ORDER BY timestamp ASC")
    suspend fun getPendingOfflineMessages(): List<MessageEntity>

    @Query("SELECT COUNT(*) FROM messages WHERE chatId = :chatId AND isScheduled = 1 AND status = 'SCHEDULED'")
    suspend fun countScheduledForChat(chatId: Long): Int

    @Query("SELECT * FROM messages WHERE id = :messageId LIMIT 1")
    suspend fun getMessageById(messageId: Long): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: Long, status: MessageStatus)

    @Query("UPDATE messages SET text = :text, scheduledTimestamp = :scheduledTimestamp, scheduleNote = :scheduleNote WHERE id = :messageId")
    suspend fun rescheduleMessage(messageId: Long, text: String, scheduledTimestamp: Long, scheduleNote: String?)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: Long)

    @Query("SELECT * FROM messages WHERE text LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchMessages(query: String): Flow<List<MessageEntity>>
}
