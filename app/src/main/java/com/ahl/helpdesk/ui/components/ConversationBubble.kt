package com.ahl.helpdesk.ui.components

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
import com.ahl.helpdesk.ui.theme.Dimensions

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

    androidx.compose.material3.Card(
        shape = RoundedCornerShape(Dimensions.CardRadius),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimensions.SpaceXXS)
    ) {
        Column(modifier = Modifier.padding(horizontal = Dimensions.SpaceMD, vertical = Dimensions.SpaceSM)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$friendlyRoleText · $friendlySenderName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = timestampText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (message.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
