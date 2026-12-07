package com.example.voiceup.ui.resolver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.voiceup.data.model.User
import com.example.voiceup.data.repository.AhlGrievanceRepository
import com.example.voiceup.ui.components.GrievanceCard
import com.example.voiceup.ui.components.GrievanceStatusType
import com.example.voiceup.ui.components.MetricCard
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import com.example.voiceup.ui.theme.StatusSuccess
import com.example.voiceup.ui.theme.ThemeState

@Composable
fun ResolverHomeScreen(
    user: User,
    onAssignedQueueClick: () -> Unit,
    onRaiseIssueClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onIssueClick: (issueId: String) -> Unit
) {
    LaunchedEffect(user.id) {
        AhlGrievanceRepository.fetchAssignedIssues()
    }

    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()

    val assignedIssues = grievances.filter { it.primaryResolverId == user.id || it.primaryResolverId.isNullOrEmpty() }
    val pendingCount = assignedIssues.count { it.status != GrievanceStatusType.CLOSED }
    val closedCount = grievances.count { it.status == GrievanceStatusType.CLOSED }

    val themePref by ThemeState.userThemePreference.collectAsState()
    val isSystemDark = isSystemInDarkTheme()
    val isDark = themePref ?: isSystemDark

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimensions.ScreenMargin, vertical = Dimensions.SpaceMD),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VoiceUp Resolver",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Hello, ${user.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { ThemeState.toggleTheme(isDark) }) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme Mode",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onNotificationsClick) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(Dimensions.ScreenMargin)
        ) {
            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusError,
                    modifier = Modifier.padding(bottom = Dimensions.SpaceMD)
                )
            }

            // Metrics Row: Pending vs Closed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceSM)
            ) {
                MetricCard(
                    title = "Pending Issues",
                    count = pendingCount,
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    onClick = onAssignedQueueClick,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    title = "Closed Issues",
                    count = closedCount,
                    icon = Icons.Default.CheckCircle,
                    accentColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            // HR SLA Policy Card
            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                    Text(
                        text = "HR SLA Policy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "• Solution proposed: SLA pauses\n• Employee rejects: HR notified, remaining SLA resumes\n• SLA expires: -3 pts per issue (max 20 pts/month)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

            // Large Raise My Personal Issue Button
            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clickable(onClick = onRaiseIssueClick)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Dimensions.SpaceLG),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddComment,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.padding(start = Dimensions.SpaceMD))
                    Text(
                        text = "Raise My Personal Issue",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

            // Issues Requiring Attention List
            Text(
                text = "Issues Requiring Attention",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            if (assignedIssues.isEmpty()) {
                Text(
                    text = "No pending assigned issues.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                assignedIssues.forEach { grievance ->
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
