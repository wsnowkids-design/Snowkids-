package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.MediaType
import com.example.data.model.MessageStatus

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["chatId"]),
        Index(value = ["status"]),
        Index(value = ["scheduledTimestamp"])
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val chatId: Long,
    val contactId: Long,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val scheduledTimestamp: Long? = null,
    val isScheduled: Boolean = false,
    val isOutgoing: Boolean = true,
    val status: MessageStatus = MessageStatus.SENT,
    val mediaType: MediaType = MediaType.NONE,
    val mediaUri: String? = null,
    val mediaCaption: String? = null,
    val voiceDurationSeconds: Int = 0,
    val scheduleNote: String? = null,
    val reaction: String? = null
)
