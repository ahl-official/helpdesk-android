package com.example.voiceup.ui.employee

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
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Verified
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
import com.example.voiceup.ui.components.StatusChip
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import com.example.voiceup.ui.theme.StatusWarning
import com.example.voiceup.ui.theme.ThemeState

@Composable
fun EmployeeHomeScreen(
    user: User,
    onRaiseIssueClick: () -> Unit,
    onMyIssuesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onIssueClick: (issueId: String) -> Unit
) {
    LaunchedEffect(user.id) {
        AhlGrievanceRepository.fetchMyIssues()
    }

    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()

    val myIssues = grievances.filter { it.creatorId == user.id || it.creatorId == "unknown" }
    val solutionReceivedIssue = myIssues.firstOrNull { it.status == GrievanceStatusType.SOLUTION_RECEIVED }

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
                        text = "VoiceUp",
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
            // Error Banner
            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusError,
                    modifier = Modifier.padding(bottom = Dimensions.SpaceMD)
                )
            }

            // Solution Review Banner (ONLY when solution is available)
            if (solutionReceivedIssue != null) {
                Card(
                    shape = RoundedCornerShape(Dimensions.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = StatusWarning.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onIssueClick(solutionReceivedIssue.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimensions.SpaceMD),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(32.dp)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = Dimensions.SpaceSM)
                        ) {
                            Text(
                                text = "Solution Received!",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusWarning
                            )
                            Text(
                                text = solutionReceivedIssue.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Tap to review and solve your issue",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimensions.SpaceLG))
            }

            // Large Raise Issue Button
            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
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
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.padding(start = Dimensions.SpaceMD))
                    Text(
                        text = "Raise Issue",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

            // Large My Issues Button
            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clickable(onClick = onMyIssuesClick)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Dimensions.SpaceLG),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ListAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.padding(start = Dimensions.SpaceMD))
                    Column {
                        Text(
                            text = "My Issues",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${myIssues.size} total issues",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

            // Recent Activity Brief List
            if (myIssues.isNotEmpty()) {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

                myIssues.take(3).forEach { grievance ->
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
