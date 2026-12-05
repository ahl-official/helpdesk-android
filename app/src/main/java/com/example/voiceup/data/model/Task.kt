package com.example.voiceup.data.model

enum class TaskStatus {
    NOT_STARTED,
    IN_PROGRESS,
    BLOCKED,
    COMPLETED
}

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val assignedEmployeeId: String,
    val taskOwnerName: String,
    val assignmentDateText: String,
    val deadlineText: String,
    val status: TaskStatus
)
