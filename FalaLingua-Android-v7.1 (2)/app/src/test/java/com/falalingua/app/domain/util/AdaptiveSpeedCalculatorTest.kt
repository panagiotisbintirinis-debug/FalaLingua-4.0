package com.falalingua.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveSpeedCalculatorTest {

    @Test
    fun `speed scales progressively with user streak`() {
        assertEquals(0.80f, AdaptiveSpeedCalculator.rateForStreak(0), 0.001f)
        assertEquals(0.80f, AdaptiveSpeedCalculator.rateForStreak(2), 0.001f)
        assertEquals(1.00f, AdaptiveSpeedCalculator.rateForStreak(3), 0.001f)
        assertEquals(1.15f, AdaptiveSpeedCalculator.rateForStreak(6), 0.001f)
    }
}
