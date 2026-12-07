package com.example.voiceup.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ahl.voiceup.R
import com.example.voiceup.MainActivity
import com.example.voiceup.data.api.DeviceTokenRequest
import com.example.voiceup.data.api.NetworkClient
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object VoiceUpNotificationHelper {

    const val CHANNEL_HR_ALERTS = "voiceup_hr_alerts"
    const val CHANNEL_UPDATES = "voiceup_updates"
    const val EXTRA_ISSUE_ID = "issueId"

    private const val PREFS_NAME = "voiceup_fcm_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val hrChannel = NotificationChannel(
                CHANNEL_HR_ALERTS,
                "VoiceUp HR Issue Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when employees raise a new VoiceUp issue"
            }
            val updatesChannel = NotificationChannel(
                CHANNEL_UPDATES,
                "VoiceUp Issue Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Updates when HR proposes a resolution for your issue"
            }
            manager.createNotificationChannel(hrChannel)
            manager.createNotificationChannel(updatesChannel)
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        issueId: String?,
        channelId: String = CHANNEL_UPDATES
    ) {
        createNotificationChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            action = "OPEN_VOICEUP_ISSUE"
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!issueId.isNullOrBlank()) {
                putExtra(EXTRA_ISSUE_ID, issueId)
            }
        }
        val requestCode = issueId?.hashCode() ?: 1001
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(requestCode, notification)
    }

    fun cacheToken(context: Context, token: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getCachedToken(context: Context): String? {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, null)
    }

    fun registerCurrentFcmToken(context: Context) {
        val appContext = context.applicationContext
        val hasCookie = NetworkClient.getCookieJar()?.hasAhlSessionCookie() == true
        if (!hasCookie) return
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) return
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    cacheToken(appContext, token)
                    sendTokenToBackend(token)
                }
            }
        } catch (_: Exception) {
            // Firebase google-services.json may not be configured yet
        }
    }

    fun sendTokenToBackend(token: String) {
        val hasCookie = NetworkClient.getCookieJar()?.hasAhlSessionCookie() == true
        if (!hasCookie || token.isBlank()) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                NetworkClient.getService().registerDeviceToken(DeviceTokenRequest(token = token))
            } catch (_: Exception) {}
        }
    }

    suspend fun unregisterCurrentTokenSync(context: Context) {
        val token = getCachedToken(context) ?: return
        try {
            NetworkClient.getService().unregisterDeviceToken(DeviceTokenRequest(token = token))
        } catch (_: Exception) {}
    }
}
