package com.falalingua.app.ui.dialogue

import com.falalingua.app.domain.model.ChatMessage
import com.falalingua.app.domain.model.DialogueScenario
import com.falalingua.app.domain.model.DialogueTurn
import com.falalingua.app.domain.model.TargetLanguage

data class DialogueUiState(
    val activeLanguage: TargetLanguage = TargetLanguage.PORTUGUESE_PT,
    val availableScenarios: List<DialogueScenario> = emptyList(),
    val selectedScenario: DialogueScenario? = null,
    val currentStepIndex: Int = 0,
    val messages: List<ChatMessage> = emptyList(),
    val isScenarioCompleted: Boolean = false,
    val showHint: Boolean = true,
    val typedReply: String = "",
    val isListening: Boolean = false,
    val livePartialText: String = "",
    val errorMessage: String? = null
) {
    val activeTurn: DialogueTurn?
        get() = selectedScenario?.turns?.getOrNull(currentStepIndex)
}
