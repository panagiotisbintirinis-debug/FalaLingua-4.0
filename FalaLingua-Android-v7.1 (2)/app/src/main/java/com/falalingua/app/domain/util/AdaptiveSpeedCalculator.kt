package com.falalingua.app.domain.util

object AdaptiveSpeedCalculator {
    fun rateForStreak(streak: Int): Float = when {
        streak >= 6 -> 1.15f
        streak >= 3 -> 1.00f
        else -> 0.80f
    }

    fun labelForRate(rate: Float): String = when {
        rate >= 1.10f -> "1.15x (Ντόπιος)"
        rate >= 0.95f -> "1.00x (Κανονική)"
        else -> "0.80x (Εκμάθηση)"
    }
}
