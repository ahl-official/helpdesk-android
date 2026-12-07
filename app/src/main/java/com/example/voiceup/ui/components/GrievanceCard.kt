package com.example.voiceup.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.voiceup.data.model.SlaFormatter
import com.example.voiceup.ui.theme.Dimensions
import com.example.voiceup.ui.theme.StatusError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun GrievanceCard(
    title: String,
    dateText: String,
    status: GrievanceStatusType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    priorityText: String? = null,
    slaText: String? = null,
    isOverdue: Boolean = false,
    resolutionDeadline: String? = null,
    slaTimerState: String = "running",
    slaRemainingSeconds: Long? = null
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(resolutionDeadline, status, slaTimerState) {
        val isPausedOrDone = status == GrievanceStatusType.CLOSED ||
            status == GrievanceStatusType.SOLUTION_RECEIVED ||
            slaTimerState == "paused" ||
            slaTimerState == "resolved"
        if (!resolutionDeadline.isNullOrBlank() && !isPausedOrDone) {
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

    val (computedSla, computedOverdue) = if (!resolutionDeadline.isNullOrBlank() || status == GrievanceStatusType.CLOSED) {
        SlaFormatter.cardSummary(resolutionDeadline, status, nowMillis, slaTimerState, slaRemainingSeconds)
    } else {
        slaText to isOverdue
    }

    Card(
        shape = RoundedCornerShape(Dimensions.CardRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.SpaceMD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(Dimensions.SpaceSM))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!priorityText.isNullOrEmpty()) {
                    Text(
                        text = "Priority: $priorityText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!computedSla.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = computedSla,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (computedOverdue) StatusError else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
