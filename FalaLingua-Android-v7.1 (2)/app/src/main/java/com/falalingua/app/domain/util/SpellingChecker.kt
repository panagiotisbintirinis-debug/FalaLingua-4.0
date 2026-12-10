package com.falalingua.app.domain.util

import java.text.Normalizer

data class LetterCheck(
    val expectedChar: Char,
    val typedChar: Char?,
    val isExactMatch: Boolean,
    val isBaseLetterMatch: Boolean
)

data class SpellingEvaluation(
    val expectedWord: String,
    val typedWord: String,
    val isExactCorrect: Boolean,
    val isCorrectIgnoringAccents: Boolean,
    val letterChecks: List<LetterCheck>,
    val feedbackGreek: String
)

object SpellingChecker {

    fun check(expected: String, typed: String): SpellingEvaluation {
        val cleanExpected = expected.trim()
        val cleanTyped = typed.trim()

        val exact = cleanExpected.equals(cleanTyped, ignoreCase = true)
        val noAccentMatch = stripAccents(cleanExpected).equals(stripAccents(cleanTyped), ignoreCase = true)

        val checks = cleanExpected.mapIndexed { idx, expChar ->
            val tChar = cleanTyped.getOrNull(idx)
            val isExact = tChar != null && expChar.lowercaseChar() == tChar.lowercaseChar()
            val isBase = tChar != null &&
                stripAccents(expChar.toString()).equals(stripAccents(tChar.toString()), ignoreCase = true)
            LetterCheck(
                expectedChar = expChar,
                typedChar = tChar,
                isExactMatch = isExact,
                isBaseLetterMatch = isBase
            )
        }

        val feedback = when {
            exact -> "Άψογη ορθογραφία!"
            noAccentMatch -> "Πολύ κοντά! Τα γράμματα είναι σωστά — πρόσεξε μόνο τους τόνους: «$cleanExpected»."
            else -> "Δες τα κόκκινα γράμματα και δοκίμασε ξανά. Σωστή γραφή: «$cleanExpected»."
        }

        return SpellingEvaluation(
            expectedWord = cleanExpected,
            typedWord = cleanTyped,
            isExactCorrect = exact,
            isCorrectIgnoringAccents = noAccentMatch,
            letterChecks = checks,
            feedbackGreek = feedback
        )
    }

    internal fun stripAccents(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
