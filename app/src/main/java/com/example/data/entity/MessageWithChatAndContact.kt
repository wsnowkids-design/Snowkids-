package com.example.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MessageWithChatAndContact(
    @Embedded
    val message: MessageEntity,
    @Relation(
        parentColumn = "contactId",
        entityColumn = "id"
    )
    val contact: ContactEntity
)
