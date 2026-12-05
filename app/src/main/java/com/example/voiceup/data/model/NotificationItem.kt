package com.example.voiceup.data.model

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestampText: String,
    val isRead: Boolean = false,
    val targetGrievanceId: String? = null
)
