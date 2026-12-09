package com.ahl.helpdesk.ui.grievance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.ahl.helpdesk.data.model.User
import com.ahl.helpdesk.data.repository.AhlGrievanceRepository
import com.ahl.helpdesk.ui.components.HelpDeskPrimaryButton
import com.ahl.helpdesk.ui.components.HelpDeskTextField
import com.ahl.helpdesk.ui.components.HelpDeskTopBar
import com.ahl.helpdesk.ui.theme.Dimensions
import com.ahl.helpdesk.ui.theme.StatusError
import com.ahl.helpdesk.ui.theme.HelpDeskPrimary
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun RaiseIssueScreen(
    user: User,
    onBackClick: () -> Unit,
    onSubmitSuccess: (issueId: String) -> Unit
) {
    var titleText by remember { mutableStateOf("") }
    var descriptionText by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("Medium") }
    var showTitleError by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currentDraftIdempotencyKey = remember { UUID.randomUUID().toString() }

    val errorMessage by AhlGrievanceRepository.errorMessage.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val priorityOptions = listOf(
        "Very High" to "2h",
        "High" to "9h",
        "Medium" to "24h",
        "Low" to "48h"
    )

    Scaffold(
        topBar = {
            HelpDeskTopBar(
                title = "Raise Issue",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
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

            // 1. Issue Title Field
            HelpDeskTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    if (it.trim().length >= 3) showTitleError = false
                },
                label = "Issue Title",
                placeholder = "Short summary of your issue...",
                isError = showTitleError,
                errorMessage = if (showTitleError) "Please enter an issue title (min 3 characters)" else null,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))

            // 2. Issue Description Field
            HelpDeskTextField(
                value = descriptionText,
                onValueChange = {
                    descriptionText = it
                    if (it.trim().length >= 3) showError = false
                },
                label = "Describe your issue",
                placeholder = "What is wrong? Type your issue here...",
                isError = showError,
                errorMessage = if (showError) "Please describe your issue (min 3 characters)" else null,
                singleLine = false,
                minLines = 5,
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceLG))

            // 2. Priority Selector
            Text(
                text = "Priority Level",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceXS)
            ) {
                priorityOptions.forEach { (priority, slaLabel) ->
                    val isSelected = selectedPriority.equals(priority, ignoreCase = true)
                    Card(
                        shape = RoundedCornerShape(Dimensions.ButtonRadius),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) HelpDeskPrimary else MaterialTheme.colorScheme.outline
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) HelpDeskPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clickable { selectedPriority = priority }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = priority,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) HelpDeskPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = slaLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) HelpDeskPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            val selectedHours = when (selectedPriority.lowercase()) {
                "very high" -> "2 hours"
                "high" -> "9 hours"
                "medium" -> "24 hours"
                "low" -> "48 hours"
                else -> "24 hours"
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = HelpDeskPrimary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(Dimensions.InputRadius)
                    )
                    .padding(horizontal = Dimensions.SpaceMD, vertical = Dimensions.SpaceSM)
            ) {
                Text(
                    text = "Selected Priority: $selectedPriority — Resolution SLA: $selectedHours from submission",
                    style = MaterialTheme.typography.labelMedium,
                    color = HelpDeskPrimary
                )
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceXL))

            // Submit Button
            HelpDeskPrimaryButton(
                text = if (isSubmitting) "Submitting..." else "Submit Issue",
                enabled = !isSubmitting,
                onClick = {
                    val cleanTitle = titleText.trim()
                    val cleanDesc = descriptionText.trim()
                    if (cleanTitle.length < 3 || cleanDesc.length < 3) {
                        showTitleError = cleanTitle.length < 3
                        showError = cleanDesc.length < 3
                    } else {
                        isSubmitting = true
                        coroutineScope.launch {
                            try {
                                val created = AhlGrievanceRepository.createIssue(
                                    title = cleanTitle,
                                    description = cleanDesc,
                                    priority = selectedPriority,
                                    idempotencyKey = currentDraftIdempotencyKey
                                )
                                if (created != null) {
                                    onSubmitSuccess(created.id)
                                }
                            } finally {
                                isSubmitting = false
                            }
                        }
                    }
                }
            )
        }
    }
}
