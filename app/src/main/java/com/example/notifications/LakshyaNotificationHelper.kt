package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging

object LakshyaNotificationHelper {
    const val CHANNEL_URGENT = "lakshya_urgent_alerts"
    const val CHANNEL_GENERAL = "lakshya_general_updates"
    private const val TAG = "LakshyaNotifications"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val urgentChannel = NotificationChannel(
                CHANNEL_URGENT,
                "Urgent Academy Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Exam alerts, urgent notices, and fee deadlines from Lakshya Academy"
            }
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "Academy Notices & Homework",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily homework, study notes, attendance, and class updates"
            }
            manager.createNotificationChannel(urgentChannel)
            manager.createNotificationChannel(generalChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showSystemNotification(
        context: Context,
        title: String,
        body: String,
        urgent: Boolean = false,
        notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) {
            Log.d(TAG, "Skipping system tray notification: POST_NOTIFICATIONS not granted.")
            return
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (urgent) CHANNEL_URGENT else CHANNEL_GENERAL
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (urgent) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission denied when posting alert", e)
        }
    }

    fun subscribeRoleTopics(roleCode: String, classId: String) {
        val messaging = FirebaseMessaging.getInstance()
        val allTopics = listOf("role_admin", "role_teacher", "role_student", "role_parent")
        val targetTopic = "role_${roleCode.lowercase()}"

        messaging.subscribeToTopic("all_users")
            .addOnFailureListener { Log.w(TAG, "Topic subscribe all_users failed: ${it.message}") }

        allTopics.forEach { topic ->
            if (topic == targetTopic) {
                messaging.subscribeToTopic(topic)
            } else {
                messaging.unsubscribeFromTopic(topic)
            }
        }

        val sanitizedClass = classId.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        if (sanitizedClass.isNotBlank()) {
            messaging.subscribeToTopic("class_$sanitizedClass")
        }
    }

    fun fetchFcmToken(onToken: (String) -> Unit) {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) onToken(token)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "FCM token retrieval failed: ${e.message}")
            }
    }
}
