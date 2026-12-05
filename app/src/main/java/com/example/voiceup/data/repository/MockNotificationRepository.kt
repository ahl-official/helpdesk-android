package com.example.voiceup.data.repository

import com.example.voiceup.data.model.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MockNotificationRepository {
    private val initialNotifications = listOf(
        NotificationItem(
            id = "NOTIF-01",
            title = "Resolution Submitted",
            message = "Alex Rivera proposed a resolution for GRV-4091.",
            timestampText = "Feb 24, 11:00 AM",
            isRead = false,
            targetGrievanceId = "GRV-4091"
        ),
        NotificationItem(
            id = "NOTIF-02",
            title = "New Message",
            message = "Sarah Jenkins replied to your confidential inquiry GRV-4092.",
            timestampText = "Feb 21, 04:15 PM",
            isRead = true,
            targetGrievanceId = "GRV-4092"
        ),
        NotificationItem(
            id = "NOTIF-03",
            title = "Escalation Confirmation",
            message = "Grievance GRV-4094 has been escalated to Michael Vance (VP of Engineering).",
            timestampText = "Feb 19, 02:30 PM",
            isRead = true,
            targetGrievanceId = "GRV-4094"
        )
    )

    private val _notificationsFlow = MutableStateFlow(initialNotifications)
    val notificationsFlow: StateFlow<List<NotificationItem>> = _notificationsFlow.asStateFlow()

    fun markAllAsRead() {
        _notificationsFlow.value = _notificationsFlow.value.map { it.copy(isRead = true) }
    }
}
