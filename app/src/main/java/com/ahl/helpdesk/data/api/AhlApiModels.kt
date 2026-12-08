package com.ahl.helpdesk.data.api

data class LoginRequest(
    val waNumber: String
)

data class LoginData(
    val sessionId: String,
    val expiresAt: String?
)

data class LoginResponse(
    val success: Boolean,
    val data: LoginData? = null,
    val message: String? = null,
    val error: String? = null
)

data class VerifyOtpRequest(
    val sessionId: String,
    val otp: String
)

data class AhlUserProfile(
    val uid: String,
    val name: String,
    val email: String? = null,
    val designation: String? = null,
    val department: String? = null,
    val role: String? = null,
    val waNumber: String? = null,
    val isVoiceupAdmin: Boolean? = null,
    val isHelpdeskAdmin: Boolean? = null
)

data class VerifyOtpData(
    val user: AhlUserProfile? = null,
    val customToken: String? = null
)

data class VerifyOtpResponse(
    val success: Boolean,
    val data: VerifyOtpData? = null,
    val user: AhlUserProfile? = null,
    val message: String? = null,
    val error: String? = null
)

data class VoiceUpConfigData(
    val configured: Boolean = false,
    val hrManagerUid: String? = null,
    val hrManagerName: String? = null
)

data class VoiceUpConfigResponse(
    val success: Boolean = true,
    val configured: Boolean = false,
    val hrManagerUid: String? = null,
    val hrManagerName: String? = null,
    val data: VoiceUpConfigData? = null,
    val error: String? = null
)

data class CreateIssueRequest(
    val title: String,
    val description: String,
    val priority: String = "High"
)

data class AssignRequest(
    val assigneeUid: String
)

data class SolutionRequest(
    val solution: String
)

data class RejectRequest(
    val reason: String
)

data class AcceptRequest(
    val note: String = "Issue resolved successfully"
)

data class AhlIssueHistoryResponse(
    val id: String,
    val issueId: String? = null,
    val action: String? = null,
    val actorUid: String? = null,
    val actorName: String? = null,
    val fromStatus: String? = null,
    val toStatus: String? = null,
    val note: String? = null,
    val createdAt: String? = null
)

data class AhlTaskResponse(
    val taskId: String,
    val description: String? = null,
    val assignedTo: String? = null,
    val assignedToName: String? = null,
    val status: String? = null,
    val createdAt: String? = null,
    val endDate: String? = null
)

data class DeviceTokenRequest(
    val token: String,
    val platform: String = "android"
)

data class AhlIssueResponse(
    val id: String,
    val title: String,
    val description: String,
    val priority: String? = null,
    val slaHours: Int? = null,
    val resolutionDeadline: String? = null,
    val effectiveDeadline: String? = null,
    val slaRemainingSeconds: Long? = null,
    val slaPausedSeconds: Long? = null,
    val slaTimerState: String? = null,
    val slaPausedAt: String? = null,
    val slaResumedAt: String? = null,
    val status: String? = null,
    val reporterUid: String? = null,
    val reporterName: String? = null,
    val taskId: String? = null,
    val hrManagerUid: String? = null,
    val assignedHrUid: String? = null,
    val assignedHrName: String? = null,
    val proposedSolution: String? = null,
    val rejectionReason: String? = null,
    val proposedAt: String? = null,
    val rejectedAt: String? = null,
    val acceptedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class IssueWithTaskData(
    val issue: AhlIssueResponse? = null,
    val task: AhlTaskResponse? = null,
    val history: List<AhlIssueHistoryResponse>? = null
)

data class AhlIssueWrapperResponse(
    val success: Boolean = true,
    val data: IssueWithTaskData? = null,
    val issue: AhlIssueResponse? = null,
    val issues: List<AhlIssueResponse>? = null,
    val error: String? = null,
    val message: String? = null
)

data class AhlIssueListWrapperResponse(
    val success: Boolean = true,
    val data: List<AhlIssueResponse>? = null,
    val issues: List<AhlIssueResponse>? = null,
    val error: String? = null,
    val message: String? = null
)
