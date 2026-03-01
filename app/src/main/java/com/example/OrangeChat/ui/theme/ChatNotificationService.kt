package com.example.OrangeChat.ui.theme

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class ChatNotificationService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val myUid = intent?.getStringExtra("uid") ?: return START_NOT_STICKY

        // 1. Create a Channel for the Service Notification
        val channelId = "service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Chat Service", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        // 2. Start as Foreground (makes the service "unkillable")
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Chat is active")
            .setContentText("Listening for messages...")
            .setSmallIcon(android.R.drawable.ic_menu_send)
            .build()

        startForeground(1, notification)

        // 3. Start the actual Firestore Listener
        NotificationHelper.listenForNotifications(this, myUid)

        return START_STICKY // Keeps service running if OS tries to kill it
    }

    override fun onBind(intent: Intent?): IBinder? = null
}