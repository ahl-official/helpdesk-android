package com.example.voiceup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class GrievanceStatusType(val label: String) {
    NEW("New"),
    IN_PROGRESS("In progress"),
    SOLUTION_RECEIVED("Solution received"),
    NOT_SOLVED("Not solved"),
    CLOSED("Closed")
}

@Composable
fun StatusChip(
    status: GrievanceStatusType,
    modifier: Modifier = Modifier
) {
    val (bgColor, fgColor, icon) = when (status) {
        GrievanceStatusType.NEW -> Triple(
            Color(0xFF3B82F6).copy(alpha = 0.16f),
            Color(0xFF3B82F6),
            Icons.AutoMirrored.Filled.Send
        )
        GrievanceStatusType.IN_PROGRESS -> Triple(
            Color(0xFF0EA5E9).copy(alpha = 0.18f),
            Color(0xFF0EA5E9),
            Icons.Default.HourglassTop
        )
        GrievanceStatusType.SOLUTION_RECEIVED -> Triple(
            Color(0xFFF59E0B).copy(alpha = 0.18f),
            Color(0xFFF59E0B),
            Icons.Default.MarkEmailRead
        )
        GrievanceStatusType.NOT_SOLVED -> Triple(
            Color(0xFFEF4444).copy(alpha = 0.18f),
            Color(0xFFEF4444),
            Icons.Default.Error
        )
        GrievanceStatusType.CLOSED -> Triple(
            Color(0xFF22C55E).copy(alpha = 0.18f),
            Color(0xFF22C55E),
            Icons.Default.CheckCircle
        )
    }

    Box(
        modifier = modifier
            .height(26.dp)
            .background(color = bgColor, shape = CircleShape)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor
            )
        }
    }
}
