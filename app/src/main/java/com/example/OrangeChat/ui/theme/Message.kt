package com.example.OrangeChat.ui.theme


data class Message(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    val status: MessageStatus = MessageStatus.SENT,
    val seenTime: Long = 0L,
    val reactions: Map<String, String> = emptyMap(), // key: userId, value: emoji
    val deletedBy: String? = null
)