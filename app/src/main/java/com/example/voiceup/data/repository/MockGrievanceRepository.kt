package com.example.voiceup.data.repository

import com.example.voiceup.data.model.Grievance
import com.example.voiceup.data.model.GrievanceCategory
import com.example.voiceup.data.model.GrievanceMessage
import com.example.voiceup.data.model.ProposedSolution
import com.example.voiceup.data.model.Task
import com.example.voiceup.data.model.User
import com.example.voiceup.data.model.UserRole
import com.example.voiceup.ui.components.GrievanceStatusType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object MockGrievanceRepository {

    private val initialGrievances = listOf(
        Grievance(
            id = "ISS-4091",
            creatorId = "USR-101",
            creatorName = "Jane Doe",
            creatorEmail = "jane.doe@company.com",
            category = GrievanceCategory.WORK,
            title = "Sprint deadline for Auth Module",
            description = "The allocated timeline for TSK-8821 does not account for API dependency delays from third-party auth providers.",
            linkedTask = MockTaskRepository.getTaskById("TSK-8821"),
            primaryResolverId = "USR-203",
            primaryResolverName = "Alex Rivera",
            status = GrievanceStatusType.SOLUTION_RECEIVED,
            createdAtText = "Feb 22, 2026",
            updatedAtText = "Feb 24, 2026",
            messages = listOf(
                GrievanceMessage(
                    id = "MSG-101",
                    senderId = "USR-101",
                    senderName = "Jane Doe",
                    senderRoleText = "Creator",
                    timestampText = "Feb 22, 09:30 AM",
                    message = "Submitting this concern regarding TSK-8821 deadline allocation."
                )
            ),
            proposedSolution = ProposedSolution(
                id = "SOL-301",
                resolverId = "USR-203",
                resolverName = "Alex Rivera",
                resolverDesignation = "Project Lead",
                timestampText = "Feb 24, 11:00 AM",
                solutionText = "Approved a 3-day extension on TSK-8821. Updated sprint target to March 4, 2026."
            )
        ),

        Grievance(
            id = "ISS-4092",
            creatorId = "USR-101",
            creatorName = "Jane Doe",
            creatorEmail = "jane.doe@company.com",
            category = GrievanceCategory.HR,
            title = "Q4 Incentive Calculation Inquiry",
            description = "Discrepancy observed in Q4 performance incentive calculation.",
            primaryResolverId = "USR-201",
            primaryResolverName = "Sarah Jenkins",
            status = GrievanceStatusType.IN_PROGRESS,
            createdAtText = "Feb 20, 2026",
            updatedAtText = "Feb 21, 2026"
        ),

        Grievance(
            id = "ISS-4093",
            creatorId = "USR-101",
            creatorName = "Jane Doe",
            creatorEmail = "jane.doe@company.com",
            category = GrievanceCategory.OTHER,
            title = "Ergonomic Equipment Request",
            description = "Height adjustable desk equipment request submitted 3 weeks ago.",
            primaryResolverId = "USR-201",
            primaryResolverName = "Sarah Jenkins",
            status = GrievanceStatusType.NOT_SOLVED,
            createdAtText = "Feb 10, 2026",
            updatedAtText = "Feb 18, 2026",
            rejectionReason = "The suggested alternative desk model does not meet the lumbar support requirement."
        ),

        Grievance(
            id = "ISS-4095",
            creatorId = "USR-101",
            creatorName = "Jane Doe",
            creatorEmail = "jane.doe@company.com",
            category = GrievanceCategory.OTHER,
            title = "Conference Room Display Repair",
            description = "Faulty display cabling causing presentation flickering.",
            primaryResolverId = "USR-203",
            primaryResolverName = "Alex Rivera",
            status = GrievanceStatusType.CLOSED,
            createdAtText = "Jan 12, 2026",
            updatedAtText = "Jan 15, 2026"
        ),

        Grievance(
            id = "ISS-4096",
            creatorId = "USR-201",
            creatorName = "Sarah Jenkins",
            creatorEmail = "sarah.jenkins@company.com",
            category = GrievanceCategory.WORK,
            title = "HR Portal Workload Allocation",
            description = "Overlapping project assignments for Q1 HR audit.",
            primaryResolverId = "USR-203",
            primaryResolverName = "Alex Rivera",
            status = GrievanceStatusType.NEW,
            createdAtText = "Feb 23, 2026",
            updatedAtText = "Feb 23, 2026"
        )
    )

    private val _grievancesFlow = MutableStateFlow(initialGrievances)
    val grievancesFlow: StateFlow<List<Grievance>> = _grievancesFlow.asStateFlow()

    fun getMyIssues(userId: String): List<Grievance> {
        return _grievancesFlow.value.filter { it.creatorId == userId }
    }

    fun getAssignedIssues(resolverId: String): List<Grievance> {
        return _grievancesFlow.value.filter { grievance ->
            // Conflict-of-interest check: nobody can resolve their own issue
            grievance.creatorId != resolverId &&
                    grievance.primaryResolverId == resolverId &&
                    grievance.status != GrievanceStatusType.CLOSED
        }
    }

    fun getIssueById(issueId: String, user: User): Grievance? {
        val grievance = _grievancesFlow.value.firstOrNull { it.id == issueId } ?: return null

        // Creator can view
        if (grievance.creatorId == user.id) return grievance

        // Resolver can view if assigned and not own
        if (user.role == UserRole.RESOLVER && grievance.primaryResolverId == user.id) {
            return grievance
        }

        return null
    }

    fun raiseIssue(
        creator: User,
        category: GrievanceCategory,
        description: String,
        linkedTask: Task?,
        photoUrl: String?
    ): Grievance {
        val newId = "ISS-" + (4099 + _grievancesFlow.value.size)
        // Auto-generate title from 1st line of description
        val generatedTitle = description.lines().firstOrNull()?.take(40)?.ifEmpty { "New Issue" } ?: "New Issue"

        val defaultResolver = if (category == GrievanceCategory.WORK) Pair("USR-203", "Alex Rivera")
        else Pair("USR-201", "Sarah Jenkins")

        val newGrievance = Grievance(
            id = newId,
            creatorId = creator.id,
            creatorName = creator.name,
            creatorEmail = creator.email,
            category = category,
            title = generatedTitle,
            description = description,
            linkedTask = linkedTask,
            photoUrl = photoUrl,
            primaryResolverId = defaultResolver.first,
            primaryResolverName = defaultResolver.second,
            status = GrievanceStatusType.NEW,
            createdAtText = "Just now",
            updatedAtText = "Just now"
        )

        _grievancesFlow.value = listOf(newGrievance) + _grievancesFlow.value
        return newGrievance
    }

    fun submitMessage(issueId: String, sender: User, messageText: String) {
        val list = _grievancesFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == issueId }
        if (index != -1) {
            val old = list[index]
            val newMessage = GrievanceMessage(
                id = "MSG-" + UUID.randomUUID().toString().take(6),
                senderId = sender.id,
                senderName = sender.name,
                senderRoleText = if (old.creatorId == sender.id) "Creator" else sender.designation,
                timestampText = "Just now",
                message = messageText
            )
            val updatedStatus = if (old.status == GrievanceStatusType.NEW && old.creatorId != sender.id) {
                GrievanceStatusType.IN_PROGRESS
            } else old.status

            list[index] = old.copy(
                status = updatedStatus,
                messages = old.messages + newMessage,
                updatedAtText = "Just now"
            )
            _grievancesFlow.value = list
        }
    }

    fun sendSolution(issueId: String, resolver: User, solutionText: String, photoUrl: String?) {
        val list = _grievancesFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == issueId }
        if (index != -1) {
            val old = list[index]
            val solution = ProposedSolution(
                id = "SOL-" + UUID.randomUUID().toString().take(6),
                resolverId = resolver.id,
                resolverName = resolver.name,
                resolverDesignation = resolver.designation,
                timestampText = "Just now",
                solutionText = solutionText,
                photoUrl = photoUrl
            )
            list[index] = old.copy(
                status = GrievanceStatusType.SOLUTION_RECEIVED,
                proposedSolution = solution,
                updatedAtText = "Just now"
            )
            _grievancesFlow.value = list
        }
    }

    fun rejectSolution(issueId: String, creatorId: String, rejectionReasonText: String): Boolean {
        val list = _grievancesFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == issueId }
        if (index != -1) {
            val old = list[index]
            if (old.creatorId != creatorId) return false

            list[index] = old.copy(
                status = GrievanceStatusType.NOT_SOLVED,
                rejectionReason = rejectionReasonText,
                updatedAtText = "Just now"
            )
            _grievancesFlow.value = list
            return true
        }
        return false
    }

    fun acceptAndClose(issueId: String, creatorId: String): Boolean {
        val list = _grievancesFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == issueId }
        if (index != -1) {
            val old = list[index]
            // ONLY creator can close
            if (old.creatorId != creatorId) return false

            list[index] = old.copy(
                status = GrievanceStatusType.CLOSED,
                updatedAtText = "Just now"
            )
            _grievancesFlow.value = list
            return true
        }
        return false
    }
}
