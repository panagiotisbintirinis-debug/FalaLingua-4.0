package com.falalingua.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SrsSchedulerTest {

    @Test
    fun `high score schedules 3 days on first mastery and doubles afterwards`() {
        val now = 1_700_000_000_000L
        val first = SrsScheduler.computeNextSchedule(currentIntervalDays = 0, score = 95, nowMs = now)
        assertEquals(3, first.nextIntervalDays)
        assertTrue(first.nextReviewEpochMs > now)

        val second = SrsScheduler.computeNextSchedule(currentIntervalDays = 3, score = 92, nowMs = now)
        assertEquals(6, second.nextIntervalDays)
    }

    @Test
    fun `low score resets review interval to 1 day`() {
        val now = 1_700_000_000_000L
        val update = SrsScheduler.computeNextSchedule(currentIntervalDays = 10, score = 50, nowMs = now)
        assertEquals(1, update.nextIntervalDays)
    }
}
