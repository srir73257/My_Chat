package com.example.OrangeChat.ui.theme

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val text: String,
    val fileUrl: String,
    val fileType: String,
    val timestamp: Long,
    val status: String,
    val seenTime: Long = 0L
)