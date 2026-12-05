package com.example.voiceup.ui.resolver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.voiceup.data.model.User
import com.example.voiceup.data.repository.AhlGrievanceRepository
import com.example.voiceup.ui.components.VoiceUpPrimaryButton
import com.example.voiceup.ui.components.VoiceUpTextField
import com.example.voiceup.ui.components.VoiceUpTopBar
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import com.example.voiceup.ui.theme.StatusErrorBgLight
import kotlinx.coroutines.launch

@Composable
fun ProvideSolutionScreen(
    issueId: String,
    user: User,
    onBackClick: () -> Unit,
    onSolutionSubmitted: () -> Unit
) {
    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val issue = grievances.firstOrNull { it.id == issueId } ?: AhlGrievanceRepository.getIssueById(issueId)

    var solutionText by remember { mutableStateOf("") }
    var photoAttached by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            VoiceUpTopBar(
                title = "Provide Solution",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (issue == null) {
            Text("Issue not found.", modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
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

            // Issue Summary Card
            Card(
                shape = RoundedCornerShape(Dimensions.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                    Text(
                        text = "Issue: ${issue.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                    Text(
                        text = issue.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

            // Rejection reason warning (if previously rejected by creator)
            if (!issue.rejectionReason.isNullOrEmpty()) {
                Card(
                    shape = RoundedCornerShape(Dimensions.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = StatusErrorBgLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                        Text(
                            text = "Employee Feedback (Not Solved):",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusError
                        )
                        Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                        Text(
                            text = issue.rejectionReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimensions.SpaceLG))
            }

            // Solution Input
            VoiceUpTextField(
                value = solutionText,
                onValueChange = {
                    solutionText = it
                    if (it.isNotBlank()) showError = false
                },
                label = "Proposed Solution",
                placeholder = "Write a clear, actionable solution for the employee...",
                isError = showError,
                errorMessage = if (showError) "Please provide a solution description" else null,
                singleLine = false,
                minLines = 4,
                maxLines = 8
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

            // Photo Attachment
            Text(
                text = "Attach Evidence / Photo (Optional)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

            Card(
                shape = RoundedCornerShape(Dimensions.InputRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { photoAttached = !photoAttached }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimensions.SpaceMD),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = null,
                        tint = if (photoAttached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.padding(start = Dimensions.SpaceSM))
                    Text(
                        text = if (photoAttached) "Photo attached" else "Tap to attach a photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (photoAttached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

            VoiceUpPrimaryButton(
                text = if (isSubmitting) "Sending..." else "Send Solution",
                enabled = !isSubmitting,
                onClick = {
                    if (solutionText.isBlank()) {
                        showError = true
                    } else {
                        isSubmitting = true
                        coroutineScope.launch {
                            val success = AhlGrievanceRepository.sendSolution(
                                issueId = issue.id,
                                solutionText = solutionText
                            )
                            isSubmitting = false
                            if (success) {
                                onSolutionSubmitted()
                            }
                        }
                    }
                }
            )
        }
    }
}
