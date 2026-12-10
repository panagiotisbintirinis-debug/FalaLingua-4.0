package com.falalingua.app.domain.util

object SrsScheduler {
    private const val DAY_MS = 86_400_000L

    data class ScheduleUpdate(
        val nextIntervalDays: Int,
        val nextReviewEpochMs: Long
    )

    fun computeNextSchedule(
        currentIntervalDays: Int,
        score: Int,
        nowMs: Long
    ): ScheduleUpdate {
        val nextDays = when {
            score >= 90 -> when (currentIntervalDays) {
                0 -> 3
                else -> (currentIntervalDays * 2).coerceAtMost(30)
            }
            score >= 75 -> when (currentIntervalDays) {
                0 -> 1
                else -> (currentIntervalDays + 2).coerceAtMost(14)
            }
            else -> 1
        }
        return ScheduleUpdate(
            nextIntervalDays = nextDays,
            nextReviewEpochMs = nowMs + (nextDays * DAY_MS)
        )
    }
}
