package com.example.OrangeChat.ui.chat

import androidx.lifecycle.ViewModel
import com.example.OrangeChat.ui.theme.Message
import com.example.OrangeChat.ui.theme.MessageStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class ChatViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val uid get() = auth.uid

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _typing = MutableStateFlow(false)
    val typing = _typing.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline = _isOnline.asStateFlow()

    private val _lastSeen = MutableStateFlow(0L)
    val lastSeen = _lastSeen.asStateFlow()

    fun deleteMessage(chatId: String, messageId: String, username: String) {
        db.collection("chats").document(chatId)
            .collection("messages").document(messageId)
            .update(mapOf(
                "text" to "This message was deleted",
                "deletedBy" to username
            ))
    }

    fun reactToMessage(chatId: String, messageId: String, emoji: String, myUid: String) {
        if (myUid.isEmpty()) return

        val docRef = db.collection("chats").document(chatId)
            .collection("messages").document(messageId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val currentReactions = snapshot.get("reactions") as? Map<String, String> ?: emptyMap()
            val newReactions = currentReactions.toMutableMap()

            if (newReactions[myUid] == emoji) {
                newReactions.remove(myUid)
            } else {
                newReactions[myUid] = emoji
            }

            transaction.update(docRef, "reactions", newReactions)
        }
    }

    fun listenToPresence(otherUid: String) {
        db.collection("users").document(otherUid)
            .addSnapshotListener { snap, _ ->
                if (snap != null && snap.exists()) {
                    val isOnlineDB = snap.getBoolean("online") ?: false
                    val lastSeenDB = snap.getLong("lastSeen") ?: 0L

                    val currentTime = System.currentTimeMillis()
                    val isStale = (currentTime - lastSeenDB) > 60_000

                    _isOnline.value = isOnlineDB && !isStale
                    _lastSeen.value = lastSeenDB
                }
            }
    }

    fun listenMessages(chatId: String, myUid: String) {
        if (chatId.isEmpty() || myUid.isEmpty()) return

        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snap, error ->
                if (error != null) return@addSnapshotListener

                val list = snap?.documents?.mapNotNull { doc ->
                    val msg = doc.toObject(Message::class.java)

                    if (msg != null && msg.senderId != myUid && msg.status == MessageStatus.SENT) {
                        doc.reference.update("status", MessageStatus.DELIVERED)
                    }
                    msg
                } ?: emptyList()

                _messages.value = list
            }
    }

    // ✅ FIXED: Only mark as SEEN if messages were NOT sent by me
    fun markAllSeen(chatId: String, myUid: String) {
        if (chatId.isEmpty() || myUid.isEmpty()) return
        val currentTime = System.currentTimeMillis()

        db.collection("chats").document(chatId).get().addOnSuccessListener { doc ->
            val lastSenderId = doc.getString("lastMessageSenderId")

            // Only update top-level chat metadata if I am the receiver
            if (lastSenderId != null && lastSenderId != myUid) {
                db.collection("chats").document(chatId).update(
                    mapOf("lastMessageStatus" to "SEEN")
                )
            }
        }

        db.collection("chats").document(chatId).collection("messages")
            .whereNotEqualTo("senderId", myUid) // ✅ Don't mark my own messages as read
            .get()
            .addOnSuccessListener { snap ->
                val batch = db.batch()
                var hasUpdates = false
                for (doc in snap.documents) {
                    val currentStatus = doc.getString("status")
                    if (currentStatus != MessageStatus.SEEN.name) {
                        batch.update(doc.reference, "status", MessageStatus.SEEN)
                        batch.update(doc.reference, "seenTime", currentTime)
                        hasUpdates = true
                    }
                }
                if (hasUpdates) batch.commit()
            }
    }

    // ✅ FIXED: Added unique lastMessageId to stop duplicate notifications
    fun sendMessage(chatId: String, text: String, otherUid: String, senderId: String) {
        if (text.isBlank() || senderId.isEmpty()) return

        val msgId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val msg = Message(
            messageId = msgId,
            senderId = senderId,
            text = text,
            timestamp = now,
            status = MessageStatus.SENT,
            seenTime = 0L
        )

        val chatMetadata = mapOf(
            "lastMessage" to text,
            "lastMessageTime" to now,
            "lastMessageStatus" to "SENT",
            "lastMessageSenderId" to senderId,
            "lastMessageId" to msgId, // ✅ CRITICAL for duplicate fix
            "participants" to listOf(senderId, otherUid),
            "chatId" to chatId
        )

        db.collection("chats").document(chatId).set(chatMetadata, SetOptions.merge())
        db.collection("chats").document(chatId).collection("messages").document(msgId).set(msg)
    }

    fun listenTyping(chatId: String, otherUid: String) {
        db.collection("chats").document(chatId).collection("typing").document(otherUid)
            .addSnapshotListener { snap, _ ->
                _typing.value = snap?.getBoolean("typing") ?: false
            }
    }

    fun setTyping(chatId: String, isTyping: Boolean, myUid: String) {
        if (chatId.isEmpty() || myUid.isEmpty()) return
        db.collection("chats").document(chatId).collection("typing").document(myUid)
            .set(mapOf("typing" to isTyping))
    }
}