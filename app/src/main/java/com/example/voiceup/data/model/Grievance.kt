package com.example.voiceup.data.model

import com.example.voiceup.ui.components.GrievanceStatusType

enum class GrievanceCategory(val label: String) {
    WORK("Work"),
    HR("HR"),
    OTHER("Other")
}

enum class GrievancePriority(val label: String, val slaHours: Int) {
    VERY_HIGH("Very High", 2),
    HIGH("High", 9),
    MEDIUM("Medium", 24),
    LOW("Low", 48)
}

data class GrievanceMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderRoleText: String,
    val timestampText: String,
    val message: String
)

data class ProposedSolution(
    val id: String,
    val resolverId: String,
    val resolverName: String,
    val resolverDesignation: String,
    val timestampText: String,
    val solutionText: String,
    val photoUrl: String? = null
)

data class Grievance(
    val id: String,
    val creatorId: String,
    val creatorName: String,
    val creatorEmail: String,
    val category: GrievanceCategory,
    val title: String,
    val description: String,
    val priority: GrievancePriority = GrievancePriority.MEDIUM,
    val slaHours: Int = 24,
    val resolutionDeadline: String? = null,
    val effectiveDeadline: String? = null,
    val slaRemainingSeconds: Long? = null,
    val slaPausedSeconds: Long = 0L,
    val slaTimerState: String = "running",
    val linkedTask: Task? = null,
    val photoUrl: String? = null,
    val primaryResolverId: String? = null,
    val primaryResolverName: String? = null,
    val status: GrievanceStatusType,
    val createdAtText: String,
    val updatedAtText: String,
    val messages: List<GrievanceMessage> = emptyList(),
    val proposedSolution: ProposedSolution? = null,
    val rejectionReason: String? = null
)
