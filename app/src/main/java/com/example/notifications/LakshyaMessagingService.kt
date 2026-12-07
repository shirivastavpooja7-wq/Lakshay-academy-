package com.example.notifications

import android.util.Log
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class LakshyaMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Lakshya Academy"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "You have a new update from Lakshya Academy."
        val urgent = remoteMessage.data["priority"].equals("URGENT", ignoreCase = true)

        LakshyaNotificationHelper.showSystemNotification(
            context = applicationContext,
            title = title,
            body = body,
            urgent = urgent
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = Firebase.auth.currentUser?.uid ?: return
        try {
            val dbId = applicationContext.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            val path = "users/$uid"
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "fcmToken" to token,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.UPDATE, path)
                }
        } catch (e: Exception) {
            Log.e("LakshyaFCM", "Failed to persist refreshed FCM token", e)
        }
    }
}
