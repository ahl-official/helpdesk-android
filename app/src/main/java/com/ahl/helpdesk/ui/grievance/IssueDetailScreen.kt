package com.ahl.helpdesk.ui.grievance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.ahl.helpdesk.data.model.User
import com.ahl.helpdesk.data.repository.AhlGrievanceRepository
import com.ahl.helpdesk.ui.components.ClosureConfirmationSheet
import com.ahl.helpdesk.ui.components.ConversationBubble
import com.ahl.helpdesk.ui.components.GrievanceStatusType
import com.ahl.helpdesk.ui.components.RejectionSheet
import com.ahl.helpdesk.ui.components.ResolutionCard
import com.ahl.helpdesk.ui.components.StatusChip
import com.ahl.helpdesk.ui.components.HelpDeskDestructiveButton
import com.ahl.helpdesk.ui.components.HelpDeskPrimaryButton
import com.ahl.helpdesk.ui.components.HelpDeskTopBar
import com.ahl.helpdesk.ui.theme.Dimensions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private fun formatReadableDate(rawDate: String?): String {
    if (rawDate.isNullOrEmpty()) return "Today"
    return try {
        val parsed = java.time.ZonedDateTime.parse(rawDate)
            .withZoneSameInstant(java.time.ZoneId.systemDefault())
        val formatter = java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy · h:mm a", java.util.Locale.US)
        parsed.format(formatter)
    } catch (_: Exception) {
        try {
            val parsed = java.time.LocalDateTime.parse(rawDate.substringBefore("Z"))
            val formatter = java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy · h:mm a")
            parsed.format(formatter)
        } catch (_: Exception) {
            rawDate.replace("T", " ").substringBefore(".")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IssueDetailScreen(
    issueId: String,
    currentUser: User,
    onBackClick: () -> Unit,
    onProvideSolutionClick: ((String) -> Unit)? = null
) {
    val grievances by AhlGrievanceRepository.grievancesFlow.collectAsState()
    val issue = grievances.firstOrNull { it.id == issueId } ?: AhlGrievanceRepository.getIssueById(issueId)

    LaunchedEffect(issueId) {
        AhlGrievanceRepository.fetchIssueDetail(issueId)
    }

    var messageInput by remember { mutableStateOf("") }
    var showCloseSheet by remember { mutableStateOf(false) }
    var showRejectionSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showFullIdDetails by remember { mutableStateOf(false) }
    var showPreviousActivity by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    if (issue == null) {
        Scaffold(topBar = { HelpDeskTopBar(title = "Issue Detail", onBackClick = onBackClick) }) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Issue not found or access denied.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        return
    }

    val isCreator = issue.creatorId == currentUser.id
    val isResolver = (currentUser.role == com.ahl.helpdesk.data.model.UserRole.RESOLVER || issue.primaryResolverId == currentUser.id) && !isCreator
    val isClosed = issue.status == GrievanceStatusType.CLOSED
    val isRejected = issue.status == GrievanceStatusType.NOT_SOLVED
    val hasProposedSolution = issue.proposedSolution != null && !isClosed
    val canDelete = isCreator && (issue.status == GrievanceStatusType.NEW || issue.status == GrievanceStatusType.IN_PROGRESS)

    LaunchedEffect(issue.effectiveDeadline, issue.resolutionDeadline, issue.status, issue.slaTimerState) {
        val isPausedOrDone = isClosed ||
            issue.status == GrievanceStatusType.SOLUTION_RECEIVED ||
            issue.slaTimerState == "paused" ||
            issue.slaTimerState == "resolved"
        val deadline = issue.effectiveDeadline ?: issue.resolutionDeadline
        if (!deadline.isNullOrBlank() && !isPausedOrDone) {
            try {
                while (isActive) {
                    nowMillis = System.currentTimeMillis()
                    delay(1000L)
                }
            } catch (_: CancellationException) {
                // Cleanly handle composition cancellation
            }
        }
    }

    val shortIssueRef = "Issue #${issue.id.takeLast(6).uppercase()}"

    Scaffold(
        topBar = {
            HelpDeskTopBar(
                title = shortIssueRef,
                onBackClick = onBackClick,
                actions = {
                    StatusChip(status = issue.status, modifier = Modifier.padding(end = Dimensions.SpaceMD))
                }
            )
        },
        bottomBar = {
            if (!isClosed) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .imePadding()
                        .padding(Dimensions.SpaceMD)
                ) {
                    if (isCreator && hasProposedSolution) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceSM)
                        ) {
                            HelpDeskPrimaryButton(
                                text = "Yes, Solved",
                                onClick = { showCloseSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                            HelpDeskDestructiveButton(
                                text = "Not Solved",
                                onClick = { showRejectionSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                    } else if (isResolver) {
                        HelpDeskPrimaryButton(
                            text = "Provide Solution",
                            onClick = { onProvideSolutionClick?.invoke(issue.id) }
                        )
                        Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                    }

                    if (canDelete) {
                        HelpDeskDestructiveButton(
                            text = if (isDeleting) "Deleting..." else "Delete Issue",
                            onClick = { if (!isDeleting) showDeleteDialog = true }
                        )
                        Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            placeholder = { Text("Write a message...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(Dimensions.InputRadius)
                        )

                        IconButton(
                            onClick = {
                                if (messageInput.isNotBlank()) {
                                    messageInput = ""
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = Dimensions.ScreenMargin)
        ) {
            // Header Section
            item {
                Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

                Text(
                    text = issue.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(Dimensions.SpaceXS))

                // FlowRow prevents vertical characters wrapping for chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimensions.SpaceXS),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Priority Tag
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = Dimensions.SpaceSM, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Priority: ${issue.priority.label} (${issue.slaHours}h SLA)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    val activeDeadline = issue.effectiveDeadline ?: issue.resolutionDeadline
                    val slaUi = com.ahl.helpdesk.data.model.SlaFormatter.computeUiState(
                        effectiveDeadline = activeDeadline,
                        status = issue.status,
                        slaTimerState = issue.slaTimerState,
                        slaRemainingSeconds = issue.slaRemainingSeconds,
                        nowMillis = nowMillis
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (slaUi.isOverdue) com.ahl.helpdesk.ui.theme.StatusError.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = Dimensions.SpaceSM, vertical = 4.dp)
                    ) {
                        Text(
                            text = when {
                                slaUi.isResolved -> "Timer: Resolved"
                                slaUi.isPaused || slaUi.isOverdue -> slaUi.countdownText
                                else -> "${slaUi.timerStateLabel}: ${slaUi.countdownText}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (slaUi.isOverdue) com.ahl.helpdesk.ui.theme.StatusError else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!activeDeadline.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = Dimensions.SpaceSM, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Deadline: ${slaUi.deadlineText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Assigned HR Pill
                    val hrName = issue.primaryResolverName ?: "Amit Gade · HR"
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = Dimensions.SpaceSM, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Assigned to $hrName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Linked Task Pill with compact single-line layout
                    if (issue.linkedTask != null) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = Dimensions.SpaceSM, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Linked Task · ${issue.linkedTask.id}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

                // Original Description Card
                Card(
                    shape = RoundedCornerShape(Dimensions.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Original Description:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { showFullIdDetails = !showFullIdDetails }
                            ) {
                                Text(
                                    text = if (showFullIdDetails) "Hide ID" else "Full ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy ID",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showFullIdDetails) {
                            Text(
                                text = "ID: ${issue.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable { clipboardManager.setText(AnnotatedString(issue.id)) }
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))

                        Text(
                            text = issue.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
            }

            // Solution Card (if proposed)
            if (issue.proposedSolution != null) {
                item {
                    ResolutionCard(
                        resolverName = issue.proposedSolution.resolverName,
                        resolverDesignation = issue.proposedSolution.resolverDesignation,
                        submissionDateText = formatReadableDate(issue.proposedSolution.timestampText),
                        resolutionContent = issue.proposedSolution.solutionText,
                        attemptNumber = 1
                    )
                    Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                }
            }

            // Prominent Rejection Card ONLY when currently NOT_SOLVED (active feedback)
            if (isRejected && !issue.rejectionReason.isNullOrEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(Dimensions.CardRadius),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                            Text(
                                text = "Issue Not Solved Feedback:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(Dimensions.SpaceXXS))
                            Text(
                                text = issue.rejectionReason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                }
            }

            // Expandable Previous Activity / History (for Closed issues or past logs)
            if (isClosed && !issue.rejectionReason.isNullOrEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(Dimensions.CardRadius),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPreviousActivity = !showPreviousActivity }
                    ) {
                        Column(modifier = Modifier.padding(Dimensions.SpaceMD)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Previous Rejection History",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    imageVector = if (showPreviousActivity) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            AnimatedVisibility(visible = showPreviousActivity) {
                                Column(modifier = Modifier.padding(top = Dimensions.SpaceXXS)) {
                                    Text(
                                        text = issue.rejectionReason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimensions.SpaceSM))
                }
            }

            // Resolution History (matching Web app chronological cards)
            if (issue.messages.isNotEmpty()) {
                item {
                    Text(
                        text = "Resolution History",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Dimensions.SpaceXS, bottom = Dimensions.SpaceXXS)
                    )
                }
            }
            items(issue.messages, key = { it.id }) { msg ->
                ConversationBubble(
                    senderName = msg.senderName,
                    senderRoleText = msg.senderRoleText,
                    timestampText = formatReadableDate(msg.timestampText),
                    message = msg.message,
                    isFromMe = msg.senderId == currentUser.id,
                    modifier = Modifier.padding(vertical = Dimensions.SpaceXXS)
                )
            }
        }
    }

    // Confirmation Sheet for "Yes, Solved"
    if (showCloseSheet) {
        ClosureConfirmationSheet(
            onConfirmClose = {
                showCloseSheet = false
                coroutineScope.launch {
                    val success = AhlGrievanceRepository.acceptAndClose(issue.id, "Issue resolved successfully")
                    if (success) {
                        onBackClick()
                    }
                }
            },
            onDismiss = { showCloseSheet = false }
        )
    }

    // Rejection Sheet for "Not Solved"
    if (showRejectionSheet) {
        RejectionSheet(
            onSubmitRejection = { reason ->
                coroutineScope.launch {
                    val success = AhlGrievanceRepository.rejectSolution(issue.id, reason)
                    if (success) {
                        showRejectionSheet = false
                    }
                }
            },
            onDismiss = { showRejectionSheet = false }
        )
    }

    if (showDeleteDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = { Text("Delete Issue?") },
            text = { Text("Are you sure you want to delete this open issue? The linked HR task will be cancelled.") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        coroutineScope.launch {
                            val ok = AhlGrievanceRepository.deleteIssue(issue.id)
                            if (ok) {
                                showDeleteDialog = false
                                onBackClick()
                            } else {
                                isDeleting = false
                            }
                        }
                    }
                ) {
                    Text("Delete", color = com.ahl.helpdesk.ui.theme.StatusError)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    enabled = !isDeleting,
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
