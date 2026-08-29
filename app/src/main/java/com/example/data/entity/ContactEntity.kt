package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val statusMessage: String = "Hey there! I am using WhatsChat.",
    val avatarColorHex: Long = 0xFF008069,
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val lastSeen: String = "online"
)
