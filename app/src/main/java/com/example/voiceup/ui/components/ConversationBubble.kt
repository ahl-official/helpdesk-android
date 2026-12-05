package com.example.voiceup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.voiceup.ui.theme.Dimensions

@Composable
fun ConversationBubble(
    senderName: String,
    senderRoleText: String,
    timestampText: String,
    message: String,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    // Sanitize technical event action strings into friendly readable labels
    val friendlyRoleText = when (senderRoleText.uppercase().trim()) {
        "AUTO_ASSIGNED", "ASSIGNED" -> "Assigned to HR"
        "SOLUTION_PROPOSED", "PROPOSED" -> "Solution provided"
        "REJECTED", "NOT_SOLVED" -> "Solution rejected"
        "ACCEPTED", "RESOLVED", "CLOSED" -> "Issue resolved"
        "CREATED", "NEW", "OPEN" -> "Issue reported"
        else -> senderRoleText.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
    }

    // Clean user name (hide raw user- uids)
    val friendlySenderName = if (senderName.startsWith("user-", ignoreCase = true)) {
        "HR Resolver"
    } else senderName

    val isSystemEvent = senderRoleText.uppercase().trim() in listOf(
        "AUTO_ASSIGNED", "ASSIGNED", "SOLUTION_PROPOSED", "PROPOSED", "REJECTED", "ACCEPTED", "CREATED"
    )

    if (isSystemEvent) {
        // Render system timeline event pill centered
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = Dimensions.SpaceXXS),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = Dimensions.SpaceMD, vertical = Dimensions.SpaceXXS)
            ) {
                Text(
                    text = "$friendlyRoleText • $timestampText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        // Render standard chat message bubble
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = Dimensions.SpaceXXS)
            ) {
                Text(
                    text = "$friendlySenderName ($friendlyRoleText)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = " • $timestampText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .background(
                        color = if (isFromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isFromMe) 12.dp else 4.dp,
                            bottomEnd = if (isFromMe) 4.dp else 12.dp
                        )
                    )
                    .then(
                        if (!isFromMe) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        else Modifier
                    )
                    .padding(Dimensions.SpaceSM)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isFromMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
