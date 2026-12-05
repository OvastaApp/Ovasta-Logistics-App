package com.ovasta.logisticsapp.base.services

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ovasta.logisticsapp.R
import com.ovasta.logisticsapp.app.LogisticsApp
import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class FcmService : FirebaseMessagingService() {

    private val settingsRepository: ISettingsRepository by inject()

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val user = settingsRepository.getUseData()
                if (user != null) {
                    settingsRepository.updateFcmToken(token)
                } else {
                    settingsRepository.saveFcmToken(token)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Runs for every push, also while the app is closed; only logs, then FCM goes on as usual
    override fun handleIntent(intent: Intent) {
        runCatching { PushLog.received(this, intent) }
        super.handleIntent(intent)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        showNotification(message)
    }

    private fun showNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.new_delivery_tasks)
        val body = message.notification?.body ?: message.data["body"] ?: ""

        // The push's data (type, order_id) goes along so MainActivity can open the order
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            message.data.forEach { (key, value) -> putExtra(key, value) }
        }
        // Its own request code per notification, so a newer push doesn't replace an older one's extras
        val notificationId = System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(
            this, notificationId, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // A violation gets the violation sound; every other push keeps the new-order sound.
        // On API 26+ the channel decides the sound; setSound only applies below that
        val isViolation = message.data["type"] == TYPE_VIOLATION
        val channelId = if (isViolation) LogisticsApp.VIOLATION_CHANNEL else LogisticsApp.DELIVERY_TASK_CHANNEL
        val soundUri = if (isViolation) {
            LogisticsApp.violationSoundUri(this)
        } else {
            Uri.parse("android.resource://${packageName}/${R.raw.new_order_alert}")
        }
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri)

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
        PushLog.shown(this, message.data["type"], channelId)
    }

    private companion object {
        const val TYPE_VIOLATION = "violation"
    }
}
