package com.example.voiceup.data.repository

import com.example.voiceup.data.api.AcceptRequest
import com.example.voiceup.data.api.AhlIssueHistoryResponse
import com.example.voiceup.data.api.AhlIssueResponse
import com.example.voiceup.data.api.AhlTaskResponse
import com.example.voiceup.data.api.AssignRequest
import com.example.voiceup.data.api.CreateIssueRequest
import com.example.voiceup.data.api.NetworkClient
import com.example.voiceup.data.api.RejectRequest
import com.example.voiceup.data.api.SolutionRequest
import com.example.voiceup.data.model.Grievance
import com.example.voiceup.data.model.GrievanceCategory
import com.example.voiceup.data.model.GrievanceMessage
import com.example.voiceup.data.model.GrievancePriority
import com.example.voiceup.data.model.ProposedSolution
import com.example.voiceup.data.model.Task
import com.example.voiceup.data.model.TaskStatus
import com.example.voiceup.ui.components.GrievanceStatusType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object AhlGrievanceRepository {

    private val _issuesFlow = MutableStateFlow<List<Grievance>>(emptyList())
    val grievancesFlow: StateFlow<List<Grievance>> = _issuesFlow.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearCache() {
        _issuesFlow.value = emptyList()
        _errorMessage.value = null
    }

    suspend fun fetchMyIssues() {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().getMyIssues()
            if (response.isSuccessful && response.body() != null) {
                val list = response.body()?.data ?: response.body()?.issues ?: emptyList()
                _issuesFlow.value = list.map { mapAhlIssueToGrievance(it) }
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
    }

    suspend fun fetchAssignedIssues() {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().getAssignedIssues()
            if (response.isSuccessful && response.body() != null) {
                val list = response.body()?.data ?: response.body()?.issues ?: emptyList()
                val fetched = list.map { mapAhlIssueToGrievance(it) }
                _issuesFlow.value = fetched
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
    }

    fun getIssueById(issueId: String): Grievance? {
        return _issuesFlow.value.firstOrNull { it.id == issueId }
    }

    suspend fun fetchIssueDetail(issueId: String): Grievance? {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().getIssueById(issueId)
            if (response.isSuccessful && response.body() != null) {
                val payload = response.body()?.data
                val issueData = payload?.issue ?: response.body()?.issue
                if (issueData != null) {
                    val detailed = mapAhlIssueToGrievance(
                        raw = issueData,
                        task = payload?.task,
                        history = payload?.history.orEmpty()
                    )
                    val current = _issuesFlow.value.toMutableList()
                    current.removeAll { it.id == detailed.id }
                    current.add(0, detailed)
                    _issuesFlow.value = current
                    return detailed
                }
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return getIssueById(issueId)
    }

    suspend fun createIssue(
        title: String,
        description: String,
        priority: String = "Medium",
        idempotencyKey: String = UUID.randomUUID().toString()
    ): Grievance? {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().createIssue(
                CreateIssueRequest(title, description, priority),
                idempotencyKey
            )
            if (response.isSuccessful && response.body() != null) {
                val payload = response.body()?.data
                val issueData = payload?.issue ?: response.body()?.issue
                if (issueData != null) {
                    val created = mapAhlIssueToGrievance(
                        raw = issueData,
                        task = payload?.task,
                        history = payload?.history.orEmpty()
                    )
                    _issuesFlow.value = listOf(created) + _issuesFlow.value
                    return created
                }
            }
            handleHttpError(response.code())
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return null
    }

    suspend fun assignIssue(issueId: String, assigneeUid: String): Boolean {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().assignIssue(issueId, AssignRequest(assigneeUid))
            if (response.isSuccessful) {
                fetchAssignedIssues()
                return true
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return false
    }

    suspend fun deleteIssue(issueId: String): Boolean {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().deleteIssue(issueId)
            if (response.isSuccessful) {
                _issuesFlow.value = _issuesFlow.value.filterNot { it.id == issueId }
                return true
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return false
    }

    suspend fun sendSolution(issueId: String, solutionText: String): Boolean {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().submitSolution(issueId, SolutionRequest(solutionText))
            if (response.isSuccessful) {
                fetchAssignedIssues()
                return true
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return false
    }

    suspend fun rejectSolution(issueId: String, reason: String): Boolean {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().rejectSolution(issueId, RejectRequest(reason))
            if (response.isSuccessful) {
                fetchMyIssues()
                return true
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return false
    }

    suspend fun acceptAndClose(issueId: String, note: String = "Issue resolved successfully"): Boolean {
        _errorMessage.value = null
        try {
            val response = NetworkClient.getService().acceptSolution(issueId, AcceptRequest(note))
            if (response.isSuccessful) {
                fetchMyIssues()
                return true
            } else {
                handleHttpError(response.code())
            }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Network Error"
        }
        return false
    }

    private fun handleHttpError(code: Int) {
        if (code == 401) {
            AhlAuthRepository.logout()
            _errorMessage.value = "Session expired. Please log in again."
            return
        }

        _errorMessage.value = when (code) {
            400 -> "Invalid request data."
            403 -> "Permission denied."
            404 -> "Issue not found."
            409 -> "Invalid status transition."
            503 -> "HR Manager not configured on server (503)."
            else -> "Server error ($code)"
        }
    }

    private fun mapAhlIssueToGrievance(
        raw: AhlIssueResponse,
        task: AhlTaskResponse? = null,
        history: List<AhlIssueHistoryResponse> = emptyList()
    ): Grievance {
        val statusType = when (raw.status?.lowercase()?.trim()) {
            "open" -> GrievanceStatusType.NEW
            "assigned" -> GrievanceStatusType.IN_PROGRESS
            "solution_proposed", "proposed" -> GrievanceStatusType.SOLUTION_RECEIVED
            "rejected" -> GrievanceStatusType.NOT_SOLVED
            "accepted", "resolved", "closed" -> GrievanceStatusType.CLOSED
            else -> GrievanceStatusType.NEW
        }

        val priorityEnum = when (raw.priority?.lowercase()?.trim()) {
            "very high", "very_high" -> GrievancePriority.VERY_HIGH
            "high" -> GrievancePriority.HIGH
            "medium" -> GrievancePriority.MEDIUM
            "low" -> GrievancePriority.LOW
            else -> GrievancePriority.MEDIUM
        }
        val slaHours = raw.slaHours ?: priorityEnum.slaHours

        val resolverUid = raw.assignedHrUid?.ifEmpty { null }
        val resolverName = raw.assignedHrName?.ifEmpty { null }
        val creatorUid = raw.reporterUid?.ifEmpty { "unknown" } ?: "unknown"
        val creatorName = raw.reporterName?.ifEmpty { "Employee" } ?: "Employee"

        val mappedTask = task?.let {
            val mappedTaskStatus = when (it.status?.lowercase()?.trim()) {
                "completed", "verified" -> TaskStatus.COMPLETED
                "in progress", "in_progress" -> TaskStatus.IN_PROGRESS
                "blocked" -> TaskStatus.BLOCKED
                else -> TaskStatus.NOT_STARTED
            }
            Task(
                id = it.taskId,
                title = raw.title,
                description = it.description ?: raw.description,
                assignedEmployeeId = it.assignedTo ?: resolverUid ?: "",
                taskOwnerName = it.assignedToName ?: resolverName ?: "HR Resolver",
                assignmentDateText = it.createdAt ?: raw.createdAt ?: "Today",
                deadlineText = it.endDate ?: "Pending",
                status = mappedTaskStatus
            )
        } ?: raw.taskId?.let { tid ->
            Task(
                id = tid,
                title = raw.title,
                description = raw.description,
                assignedEmployeeId = resolverUid ?: "",
                taskOwnerName = resolverName ?: "HR Resolver",
                assignmentDateText = raw.createdAt ?: "Today",
                deadlineText = "Pending",
                status = if (statusType == GrievanceStatusType.CLOSED || statusType == GrievanceStatusType.SOLUTION_RECEIVED) {
                    TaskStatus.COMPLETED
                } else {
                    TaskStatus.IN_PROGRESS
                }
            )
        }

        val mappedMessages = history.map { entry ->
            GrievanceMessage(
                id = entry.id,
                senderId = entry.actorUid ?: creatorUid,
                senderName = entry.actorName ?: "System",
                senderRoleText = entry.action ?: "UPDATE",
                timestampText = entry.createdAt ?: raw.updatedAt ?: "Today",
                message = entry.note?.ifEmpty {
                    listOfNotNull(entry.action, entry.fromStatus, entry.toStatus).joinToString(" · ")
                } ?: listOfNotNull(entry.action, entry.toStatus).joinToString(" · ")
            )
        }

        return Grievance(
            id = raw.id,
            creatorId = creatorUid,
            creatorName = creatorName,
            creatorEmail = "$creatorUid@ahl.com",
            category = GrievanceCategory.WORK,
            title = raw.title,
            description = raw.description,
            priority = priorityEnum,
            slaHours = slaHours,
            resolutionDeadline = raw.resolutionDeadline,
            effectiveDeadline = raw.effectiveDeadline ?: raw.resolutionDeadline,
            slaRemainingSeconds = raw.slaRemainingSeconds,
            slaPausedSeconds = raw.slaPausedSeconds ?: 0L,
            slaTimerState = raw.slaTimerState ?: "running",
            linkedTask = mappedTask,
            primaryResolverId = resolverUid,
            primaryResolverName = resolverName,
            status = statusType,
            createdAtText = raw.createdAt ?: "Today",
            updatedAtText = raw.updatedAt ?: "Today",
            messages = mappedMessages,
            proposedSolution = if (!raw.proposedSolution.isNullOrEmpty()) {
                ProposedSolution(
                    id = "SOL-${raw.id}",
                    resolverId = resolverUid ?: "hr-user",
                    resolverName = resolverName ?: "HR Resolver",
                    resolverDesignation = "HR Resolver",
                    timestampText = raw.proposedAt ?: raw.updatedAt ?: "Today",
                    solutionText = raw.proposedSolution
                )
            } else null,
            rejectionReason = raw.rejectionReason
        )
    }
}
