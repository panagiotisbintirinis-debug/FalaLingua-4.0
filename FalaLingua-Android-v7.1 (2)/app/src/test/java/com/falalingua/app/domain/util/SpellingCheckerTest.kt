package com.falalingua.app.domain.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellingCheckerTest {

    @Test
    fun `exact match with accents returns exact correct`() {
        val res = SpellingChecker.check("Maçã", "maçã")
        assertTrue(res.isExactCorrect)
        assertTrue(res.isCorrectIgnoringAccents)
    }

    @Test
    fun `missing accents flags accent warning while matching base letters`() {
        val res = SpellingChecker.check("Café", "Cafe")
        assertFalse(res.isExactCorrect)
        assertTrue(res.isCorrectIgnoringAccents)
        assertTrue(res.feedbackGreek.contains("τόνους"))
    }
}
