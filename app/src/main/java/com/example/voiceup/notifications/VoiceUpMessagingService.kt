package com.example.voiceup.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class VoiceUpMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        VoiceUpNotificationHelper.cacheToken(applicationContext, token)
        VoiceUpNotificationHelper.sendTokenToBackend(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val type = data["type"]
        val issueId = data["issueId"]
        val channelId = if (type == "voiceup_solution_proposed") {
            VoiceUpNotificationHelper.CHANNEL_UPDATES
        } else {
            VoiceUpNotificationHelper.CHANNEL_HR_ALERTS
        }

        val title = message.notification?.title ?: when (type) {
            "voiceup_issue_created" -> "New VoiceUp Issue (${data["priority"] ?: "Medium"})"
            "voiceup_solution_proposed" -> "HR Proposed a Resolution"
            "voiceup_issue_rejected" -> "Resolution Rejected (${data["priority"] ?: "Medium"})"
            "voiceup_issue_accepted" -> "Issue Resolved by Employee"
            else -> "VoiceUp Update"
        }
        val body = message.notification?.body ?: when (type) {
            "voiceup_issue_created" -> "Tap to view the newly raised issue"
            "voiceup_solution_proposed" -> "Tap to review the proposed resolution"
            "voiceup_issue_rejected" -> "Employee rejected the resolution; SLA timer resumed"
            "voiceup_issue_accepted" -> "Employee accepted the resolution and closed the issue"
            else -> "Tap to open issue details"
        }

        VoiceUpNotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            issueId = issueId,
            channelId = channelId
        )
    }
}
