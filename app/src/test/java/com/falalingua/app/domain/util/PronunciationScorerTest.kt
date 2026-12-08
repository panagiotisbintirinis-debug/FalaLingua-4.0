package com.falalingua.app.domain.util

import com.falalingua.app.domain.model.TargetLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PronunciationScorerTest {

    @Test
    fun `portuguese exact match ignoring accents returns 100 percent`() {
        val result = PronunciationScorer.evaluate(
            target = "Bom dia, como está?",
            spokenHypotheses = listOf("bom dia como esta"),
            language = TargetLanguage.PORTUGUESE_PT
        )

        assertEquals(100, result.accuracyScore)
        assertEquals(100, result.phoneticScore)
        assertTrue(result.wordMatches.all { it.isMatched })
    }

    @Test
    fun `french exact match ignoring accents returns 100 percent`() {
        val result = PronunciationScorer.evaluate(
            target = "Bonjour, comment allez-vous ?",
            spokenHypotheses = listOf("bonjour comment allez vous"),
            language = TargetLanguage.FRENCH_FR
        )

        assertEquals(100, result.accuracyScore)
        assertTrue(result.feedbackMessage.contains("Παρίσι"))
    }

    @Test
    fun `french missed nasal word generates french phonetic tip`() {
        val result = PronunciationScorer.evaluate(
            target = "Je voudrais un croissant",
            spokenHypotheses = listOf("je veux cafe"),
            language = TargetLanguage.FRENCH_FR
        )

        assertTrue(result.phoneticTips.any { it.contains("Ρινικά") || it.contains("δίφθογγοι") })
    }
}
