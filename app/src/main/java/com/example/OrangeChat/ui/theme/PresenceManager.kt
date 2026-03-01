package com.example.OrangeChat.ui.theme

import com.google.firebase.firestore.FirebaseFirestore

object PresenceManager {
    private val db = FirebaseFirestore.getInstance()
    private var lastStatus: Boolean? = null

    // ✅ Pass the manual UID here
    fun updateStatus(uid: String?, isOnline: Boolean) {
        if (uid.isNullOrEmpty()) return

        // Prevent redundant database calls if the status hasn't changed
        if (isOnline == lastStatus) return
        lastStatus = isOnline

        val data = mapOf(
            "online" to isOnline,
            "lastSeen" to System.currentTimeMillis()
        )

        db.collection("users").document(uid)
            .update(data)
            .addOnFailureListener {
                // If the document doesn't have an 'update' path, create/merge it
                db.collection("users").document(uid).set(data, com.google.firebase.firestore.SetOptions.merge())
            }
    }
}