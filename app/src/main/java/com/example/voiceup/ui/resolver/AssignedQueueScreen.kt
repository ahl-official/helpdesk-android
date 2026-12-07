package com.example.voiceup.ui.resolver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.voiceup.data.model.User
import com.example.voiceup.data.repository.AhlGrievanceRepository
import com.example.voiceup.ui.components.EmptyState
import com.example.voiceup.ui.components.GrievanceCard
import com.example.voiceup.ui.components.VoiceUpTopBar
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError

@Composable
fun AssignedQueueScreen(
    user: User,
    onIssueClick: (issueId: String) -> Unit
) {
    LaunchedEffect(user.id) {
        AhlGrievanceRepository.fetchAssignedIssues()
    }

    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()

    val assignedIssues = grievances.filter { it.primaryResolverId == user.id || it.primaryResolverId.isNullOrEmpty() }

    Scaffold(
        topBar = {
            VoiceUpTopBar(title = "Assigned Issues")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusError,
                    modifier = Modifier.padding(Dimensions.SpaceMD)
                )
            }

            if (assignedIssues.isEmpty()) {
                EmptyState(
                    title = "No Assigned Issues",
                    message = "All assigned issues have been addressed or closed."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Dimensions.ScreenMargin)
                ) {
                    items(assignedIssues, key = { it.id }) { grievance ->
                        GrievanceCard(
                            title = grievance.title,
                            dateText = grievance.createdAtText,
                            status = grievance.status,
                            priorityText = "${grievance.priority.label} (${grievance.slaHours}h)",
                            resolutionDeadline = grievance.effectiveDeadline ?: grievance.resolutionDeadline,
                            slaTimerState = grievance.slaTimerState,
                            slaRemainingSeconds = grievance.slaRemainingSeconds,
                            onClick = { onIssueClick(grievance.id) },
                            modifier = Modifier.padding(vertical = Dimensions.SpaceXXS)
                        )
                    }
                }
            }
        }
    }
}
