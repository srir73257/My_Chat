package com.example.OrangeChat.ui.theme

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

import androidx.core.app.NotificationCompat
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore

object NotificationHelper {
    private const val CHANNEL_ID = "chat_messages"

    fun showNotification(context: Context, title: String, message: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(CHANNEL_ID, "Messages", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // ✅ ADDED: This opens the app when the notification is clicked
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent) // Set the click action
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private var lastMessageId: String? = null
    var currentActiveChatId: String? = null

    fun listenForNotifications(context: Context, myUid: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("chats")
            .whereArrayContains("participants", myUid)
            .addSnapshotListener { snapshots, _ ->
                snapshots?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.MODIFIED) {
                        val data = change.document.data
                        val msgId = data["lastMessageId"] as? String ?: "" // Ensure you save this ID when sending
                        val senderId = data["lastMessageSenderId"] as? String
                        val text = data["lastMessage"] as? String ?: ""
                        val chatId = data["chatId"] as? String ?: ""

                        // ✅ ONLY show notification if it's a NEW message ID and NOT from me
                        if (senderId != myUid && msgId != lastMessageId &&
                            chatId != currentActiveChatId) {
                            lastMessageId = msgId
                            showNotification(context, "New Message", text)
                        }
                    }
                }
            }
    }
}