package com.ovasta.logisticsapp.base.services

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.ovasta.logisticsapp.app.LogisticsApp

/**
 * Logcat lines (tag `PushLog`) to check what the backend sends and which sound plays:
 * `adb logcat -s PushLog`.
 */
internal object PushLog {
    private const val TAG = "PushLog"
    private const val RECEIVE_ACTION = "com.google.android.c2dm.intent.RECEIVE"
    private const val CHANNEL_KEY = "gcm.notification.android_channel_id"

    /**
     * Every push as it arrived, also while the app is closed, when the system shows it on the
     * payload's channel (or the default one) without calling onMessageReceived.
     */
    fun received(context: Context, intent: Intent) {
        // Token refreshes come through here too; only messages are logged
        if (intent.action != RECEIVE_ACTION) return
        val extras = intent.extras ?: return
        @Suppress("DEPRECATION")
        val fields = extras.keySet().sorted().joinToString("\n  ") { key -> "$key = ${extras.get(key)}" }
        Log.i(TAG, "received:\n  $fields")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val requested = extras.getString(CHANNEL_KEY)
            // What FCM does when it shows the push itself: the payload's channel if it exists,
            // else the manifest's default
            val used = requested?.takeIf { manager.getNotificationChannel(it) != null }
                ?: LogisticsApp.DELIVERY_TASK_CHANNEL
            val sound = manager.getNotificationChannel(used)?.sound
            Log.i(
                TAG,
                "if the system shows it (app in background): channel requested=$requested, " +
                    "used=$used, sound=${describe(context, sound)}"
            )
        }
    }

    /** A push the app showed itself (app open, or a data-only push). */
    fun shown(context: Context, type: String?, channelId: String) {
        val sound = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager::class.java).getNotificationChannel(channelId)?.sound
        } else {
            null
        }
        Log.i(TAG, "shown by the app: type=$type, channel=$channelId, sound=${describe(context, sound)}")
    }

    /** The sound URI and the raw file it plays, or that it's missing, so the phone's default plays. */
    private fun describe(context: Context, sound: Uri?): String {
        if (sound == null) return "none"
        if (sound.scheme != "android.resource") return sound.toString()
        val segments = sound.pathSegments
        val file = runCatching {
            when (segments.size) {
                // android.resource://package/2131558402
                1 -> context.resources.getResourceName(segments[0].toInt()).substringAfter(':')
                // android.resource://package/raw/violation_alert
                2 -> segments.joinToString("/").takeIf {
                    context.resources.getIdentifier(segments[1], segments[0], context.packageName) != 0
                }
                else -> null
            }
        }.getOrNull()
        return "$sound (${file ?: "MISSING: the phone's default sound plays"})"
    }
}
