package com.example.voiceup

import com.example.voiceup.data.model.GrievancePriority
import com.example.voiceup.data.model.SlaFormatter
import com.example.voiceup.ui.components.GrievanceStatusType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlaFormatterTest {
    @Test
    fun prioritySlaHoursMatchSpecification() {
        assertEquals(2, GrievancePriority.VERY_HIGH.slaHours)
        assertEquals(9, GrievancePriority.HIGH.slaHours)
        assertEquals(24, GrievancePriority.MEDIUM.slaHours)
        assertEquals(48, GrievancePriority.LOW.slaHours)
    }

    @Test
    fun computeUiStateCoversRunningPausedOverdueAndResolved() {
        val now = 1_765_000_000_000L
        val futureIso = java.time.Instant.ofEpochMilli(now + 2 * 3_600_000L + 15 * 60_000L + 5_000L).toString()
        val running = SlaFormatter.computeUiState(futureIso, GrievanceStatusType.IN_PROGRESS, "running", null, now)
        assertEquals("Running", running.timerStateLabel)
        assertEquals("02:15:05 left", running.countdownText)
        assertFalse(running.isOverdue)

        val paused = SlaFormatter.computeUiState(futureIso, GrievanceStatusType.SOLUTION_RECEIVED, "paused", 3661L, now)
        assertEquals("Paused", paused.timerStateLabel)
        assertEquals("01:01:01 left (Paused)", paused.countdownText)
        assertTrue(paused.isPaused)

        val pastIso = java.time.Instant.ofEpochMilli(now - 45 * 60_000L - 10_000L).toString()
        val overdue = SlaFormatter.computeUiState(pastIso, GrievanceStatusType.NOT_SOLVED, "running", null, now)
        assertEquals("Overdue", overdue.timerStateLabel)
        assertEquals("Overdue by 00:45:10", overdue.countdownText)
        assertTrue(overdue.isOverdue)

        val resolved = SlaFormatter.computeUiState(pastIso, GrievanceStatusType.CLOSED, "resolved", 120L, now)
        assertEquals("Resolved", resolved.timerStateLabel)
        assertEquals("Resolved", resolved.countdownText)
        assertTrue(resolved.isResolved)
        assertFalse(resolved.isOverdue)
    }
}
