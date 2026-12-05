package com.example.voiceup.data.repository

import com.example.voiceup.data.model.Task
import com.example.voiceup.data.model.TaskStatus

object MockTaskRepository {
    private val sampleTasks = listOf(
        Task(
            id = "TSK-8821",
            title = "Build Authentication Module",
            description = "Implement OAuth2 client, token storage, and session lifecycle.",
            assignedEmployeeId = "USR-101",
            taskOwnerName = "Alex Rivera",
            assignmentDateText = "Feb 15, 2026",
            deadlineText = "Tomorrow, 5:00 PM",
            status = TaskStatus.IN_PROGRESS
        ),
        Task(
            id = "TSK-8824",
            title = "Database Schema Optimization",
            description = "Optimize indexing and database migrations for high-throughput queries.",
            assignedEmployeeId = "USR-101",
            taskOwnerName = "Alex Rivera",
            assignmentDateText = "Feb 18, 2026",
            deadlineText = "Feb 28, 2026",
            status = TaskStatus.IN_PROGRESS
        ),
        Task(
            id = "TSK-8830",
            title = "Design System Component Audit",
            description = "Audit core Compose components for accessibility contrast compliance.",
            assignedEmployeeId = "USR-102",
            taskOwnerName = "Alex Rivera",
            assignmentDateText = "Feb 20, 2026",
            deadlineText = "March 5, 2026",
            status = TaskStatus.IN_PROGRESS
        )
    )

    fun getAssignedTasksForEmployee(employeeId: String): List<Task> {
        return sampleTasks.filter { it.assignedEmployeeId == employeeId }
    }

    fun getTaskById(taskId: String): Task? {
        return sampleTasks.firstOrNull { it.id == taskId }
    }
}
