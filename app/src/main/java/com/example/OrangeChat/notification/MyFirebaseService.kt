package com.example.OrangeChat.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.OrangeChat.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        val title = message.notification?.title ?: "New Message"
        val body = message.notification?.body ?: ""

        val otherUid = message.data["senderId"] ?: return

        isMuted(otherUid) { muted ->
            if (!muted) {
                showNotification(title, body)
            }
        }
    }

    private fun isMuted(otherUid: String, onResult: (Boolean) -> Unit) {

        val myUid = com.google.firebase.auth.FirebaseAuth.getInstance().uid ?: return

        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users")
            .document(myUid)
            .collection("muted")
            .document(otherUid)
            .get()
            .addOnSuccessListener {
                onResult(it.exists())
            }
    }


    private fun showNotification(title: String, body: String) {
        val channelId = "chat_channel"

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Chat Messages",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}