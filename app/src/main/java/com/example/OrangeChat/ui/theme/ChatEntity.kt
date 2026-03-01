package com.example.OrangeChat.ui.theme

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey
    val chatId: String = "",
    val otherUserId: String = "",
    val otherUsername: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val unreadCount: Int = 0,
    val lastMessageStatus: String = "SENT",
    val lastMessageSeenTime: Long = 0L,
    val phoneNumber: String = "",
    val lastMessageSenderId: String
)