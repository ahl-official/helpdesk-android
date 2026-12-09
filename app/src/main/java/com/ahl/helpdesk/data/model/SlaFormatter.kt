package com.ahl.helpdesk.data.model

import com.ahl.helpdesk.ui.components.GrievanceStatusType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SlaUiState(
    val timerStateLabel: String,
    val countdownText: String,
    val isOverdue: Boolean,
    val isPaused: Boolean,
    val isResolved: Boolean,
    val deadlineText: String
)

object SlaFormatter {
    private val localFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US).withZone(ZoneId.systemDefault())

    fun formatDeadline(isoDeadline: String?): String {
        if (isoDeadline.isNullOrBlank()) return "Not set"
        return try {
            localFormatter.format(Instant.parse(isoDeadline))
        } catch (_: Exception) {
            isoDeadline
        }
    }

    fun formatHhMmSs(totalSeconds: Long): String {
        val abs = kotlin.math.abs(totalSeconds)
        val hours = abs / 3600L
        val mins = (abs % 3600L) / 60L
        val secs = abs % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
    }

    fun remainingText(
        isoDeadline: String?,
        status: GrievanceStatusType,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<String, Boolean> {
        if (status == GrievanceStatusType.CLOSED) return "Resolved" to false
        if (isoDeadline.isNullOrBlank()) return "—" to false
        return try {
            val deadlineMillis = Instant.parse(isoDeadline).toEpochMilli()
            val diffSeconds = (deadlineMillis - nowMillis) / 1000L
            val overdue = diffSeconds < 0
            val span = formatHhMmSs(diffSeconds)
            val label = if (overdue) "Overdue by $span" else "$span left"
            label to overdue
        } catch (_: Exception) {
            "—" to false
        }
    }

    fun computeUiState(
        effectiveDeadline: String?,
        status: GrievanceStatusType,
        slaTimerState: String = "running",
        slaRemainingSeconds: Long? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): SlaUiState {
        val deadlineText = formatDeadline(effectiveDeadline)
        if (status == GrievanceStatusType.CLOSED || slaTimerState == "resolved") {
            return SlaUiState("Resolved", "Resolved", isOverdue = false, isPaused = false, isResolved = true, deadlineText = deadlineText)
        }
        if (slaTimerState == "paused" || status == GrievanceStatusType.SOLUTION_RECEIVED) {
            val remSec = slaRemainingSeconds ?: try {
                if (!effectiveDeadline.isNullOrBlank()) (Instant.parse(effectiveDeadline).toEpochMilli() - nowMillis) / 1000L else 0L
            } catch (_: Exception) { 0L }
            val overdue = remSec < 0
            val text = if (overdue) "Overdue by ${formatHhMmSs(remSec)} (Paused)" else "${formatHhMmSs(remSec)} left (Paused)"
            return SlaUiState("Paused", text, isOverdue = overdue, isPaused = true, isResolved = false, deadlineText = deadlineText)
        }
        val (remText, overdue) = remainingText(effectiveDeadline, status, nowMillis)
        return SlaUiState(
            timerStateLabel = if (overdue) "Overdue" else "Running",
            countdownText = remText,
            isOverdue = overdue,
            isPaused = false,
            isResolved = false,
            deadlineText = deadlineText
        )
    }

    fun cardSummary(
        isoDeadline: String?,
        status: GrievanceStatusType,
        nowMillis: Long = System.currentTimeMillis(),
        slaTimerState: String = "running",
        slaRemainingSeconds: Long? = null
    ): Pair<String?, Boolean> {
        if (isoDeadline.isNullOrBlank() && status != GrievanceStatusType.CLOSED) return null to false
        val ui = computeUiState(isoDeadline, status, slaTimerState, slaRemainingSeconds, nowMillis)
        val line = if (ui.isResolved) {
            "Resolved · Due ${ui.deadlineText}"
        } else {
            "${ui.timerStateLabel} · ${ui.countdownText} · Due ${ui.deadlineText}"
        }
        return line to ui.isOverdue
    }
}
