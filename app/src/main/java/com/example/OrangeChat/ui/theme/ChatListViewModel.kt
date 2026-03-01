package com.example.OrangeChat.ui.theme

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatListViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    // ✅ Removed the fixed 'val uid' to allow manual UID synchronization
    private val _chats = MutableStateFlow<List<ChatEntity>>(emptyList())
    val chats = _chats.asStateFlow()

    private val messageListeners = mutableMapOf<String, com.google.firebase.firestore.ListenerRegistration>()

    // ✅ Renamed and added parameter to match AppNav call
    fun listenForChats(myUid: String) {
        if (myUid.isBlank()) return

        db.collection("chats")
            .whereArrayContains("participants", myUid)
            .addSnapshotListener { snap, _ ->
                snap?.documents?.forEach { doc ->
                    val chatId = doc.id
                    val lastMsg = doc.getString("lastMessage") ?: ""
                    val time = doc.getLong("lastMessageTime") ?: 0L
                    val lastStatus = doc.getString("lastMessageStatus") ?: "SENT"
                    val lastSeenTime = doc.getLong("lastMessageSeenTime") ?: 0L
                    val lastSenderId = doc.getString("lastMessageSenderId") ?: ""

                    val users = doc.get("participants") as? List<String> ?: emptyList()
                    val otherUid = users.firstOrNull { it != myUid } ?: return@forEach

                    // ✅ Step 1: Fetch Profile from 'users' collection
                    db.collection("users").document(otherUid).get().addOnSuccessListener { userDoc ->
                        val realName = userDoc.getString("username") ?: "User"
                        val realPhone = userDoc.getString("phone") ?: userDoc.getString("phoneNumber") ?: ""
                        val existingChat = _chats.value.find { it.chatId == chatId }

                        val updatedEntity = if (existingChat != null) {
                            // Update metadata but keep the fresh Name/Phone we just fetched
                            existingChat.copy(
                                otherUsername = realName,
                                phoneNumber = realPhone,
                                lastMessage = lastMsg,
                                lastMessageTime = time,
                                lastMessageStatus = lastStatus,
                                lastMessageSeenTime = lastSeenTime,
                                lastMessageSenderId = lastSenderId
                            )
                        } else {
                            // Create brand new entity
                            ChatEntity(
                                chatId = chatId,
                                otherUserId = otherUid,
                                otherUsername = realName,
                                phoneNumber = realPhone,
                                lastMessage = lastMsg,
                                lastMessageTime = time,
                                unreadCount = 0,
                                lastMessageStatus = lastStatus,
                                lastMessageSeenTime = lastSeenTime,
                                lastMessageSenderId = lastSenderId
                            )
                        }

                        updateChatInList(updatedEntity)

                        // ✅ Step 3: Handle Unread Listener (Status Badge)
                        if (!messageListeners.containsKey(chatId)) {
                            val listener = db.collection("chats").document(chatId)
                                .collection("messages")
                                .whereNotEqualTo("senderId", myUid)
                                .addSnapshotListener { msgSnap, _ ->
                                    val unread = msgSnap?.documents?.count {
                                        it.getString("status") != "SEEN"
                                    } ?: 0

                                    // Only update unread count, keep Name/Phone intact
                                    _chats.value.find { it.chatId == chatId }?.let { current ->
                                        updateChatInList(current.copy(unreadCount = unread))
                                    }
                                }
                            messageListeners[chatId] = listener
                        }
                    }
                }
            }
    }

    private fun updateChatInList(updatedChat: ChatEntity) {
        val currentList = _chats.value.toMutableList()
        val index = currentList.indexOfFirst { it.chatId == updatedChat.chatId }

        if (index != -1) {
            currentList[index] = updatedChat
        } else {
            currentList.add(updatedChat)
        }
        _chats.value = currentList.sortedByDescending { it.lastMessageTime }
    }

    override fun onCleared() {
        super.onCleared()
        messageListeners.values.forEach { it.remove() }
    }
}