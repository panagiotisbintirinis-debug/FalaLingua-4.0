package com.falalingua.app.domain.model

data class PronunciationResult(
    val targetText: String,
    val recognizedText: String,
    val accuracyScore: Int,
    val phoneticScore: Int,
    val wordMatches: List<WordMatch>,
    val feedbackMessage: String,
    val phoneticTips: List<String> = emptyList()
)

data class WordMatch(
    val expectedWord: String,
    val isMatched: Boolean
)
