package com.ahl.helpdesk.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class HelpDeskMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        HelpDeskNotificationHelper.cacheToken(applicationContext, token)
        HelpDeskNotificationHelper.sendTokenToBackend(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val type = data["type"]
        val issueId = data["issueId"]
        val channelId = if (type == "helpdesk_solution_proposed") {
            HelpDeskNotificationHelper.CHANNEL_UPDATES
        } else {
            HelpDeskNotificationHelper.CHANNEL_HR_ALERTS
        }

        val title = message.notification?.title ?: when (type) {
            "helpdesk_issue_created" -> "New HelpDesk Issue (${data["priority"] ?: "Medium"})"
            "helpdesk_solution_proposed" -> "HR Proposed a Resolution"
            "helpdesk_issue_rejected" -> "Resolution Rejected (${data["priority"] ?: "Medium"})"
            "helpdesk_issue_accepted" -> "Issue Resolved by Employee"
            else -> "HelpDesk Update"
        }
        val body = message.notification?.body ?: when (type) {
            "helpdesk_issue_created" -> "Tap to view the newly raised issue"
            "helpdesk_solution_proposed" -> "Tap to review the proposed resolution"
            "helpdesk_issue_rejected" -> "Employee rejected the resolution; SLA timer resumed"
            "helpdesk_issue_accepted" -> "Employee accepted the resolution and closed the issue"
            else -> "Tap to open issue details"
        }

        HelpDeskNotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            issueId = issueId,
            channelId = channelId
        )
    }
}
