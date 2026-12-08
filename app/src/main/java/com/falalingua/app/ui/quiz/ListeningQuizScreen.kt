package com.falalingua.app.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.domain.model.LessonPhrase

@Composable
fun ListeningQuizRoute(
    viewModel: ListeningQuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ListeningQuizScreen(
        state = state,
        onSelectMode = viewModel::selectMode,
        onToggleAdaptiveSpeed = viewModel::toggleAdaptiveSpeed,
        onPlayAdaptive = { viewModel.playPrompt(forceSlow = false) },
        onPlaySlow = { viewModel.playPrompt(forceSlow = true) },
        onSelectOption = viewModel::selectOption,
        onAddWord = viewModel::addWordToken,
        onRemoveWord = viewModel::removeWordToken,
        onClearWords = viewModel::clearAssembledWords,
        onCheckWordBank = viewModel::checkWordBankAnswer,
        onNext = { viewModel.loadNextQuestion(autoSpeak = true) }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListeningQuizScreen(
    state: ListeningQuizUiState,
    onSelectMode: (QuizMode) -> Unit,
    onToggleAdaptiveSpeed: () -> Unit,
    onPlayAdaptive: () -> Unit,
    onPlaySlow: () -> Unit,
    onSelectOption: (LessonPhrase) -> Unit,
    onAddWord: (WordToken) -> Unit,
    onRemoveWord: (WordToken) -> Unit,
    onClearWords: () -> Unit,
    onCheckWordBank: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Σερί: ${state.streak} • Σωστά: ${state.totalCorrect}/${state.totalAnswered}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            FilterChip(
                selected = state.adaptiveSpeedEnabled,
                onClick = onToggleAdaptiveSpeed,
                leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = "Ταχύτητα") },
                label = { Text(if (state.adaptiveSpeedEnabled) state.activeSpeedLabel else "Σταθερή 1.0x") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuizMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.title) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val question = state.currentQuestion
        if (question == null) {
            Text(
                text = "Φόρτωση ακουστικού κουίζ…",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (state.mode == QuizMode.MULTIPLE_CHOICE) {
                            "Άκουσε τη φράση στα ${state.activeLanguage.shortLabel} και διάλεξε τη σωστή σημασία:"
                        } else {
                            "Άκουσε τη φράση και συναρμολόγησε τις λέξεις στη σωστή σειρά:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onPlayAdaptive,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                            Spacer(Modifier.width(8.dp))
                            Text("Ακρόαση")
                        }
                        FilledTonalButton(
                            onClick = onPlaySlow,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                            Spacer(Modifier.width(8.dp))
                            Text("Πολύ Αργά")
                        }
                    }

                    if (state.isAnswerChecked) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = question.targetPhrase.targetText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "[ ${question.targetPhrase.phoneticGuide} ]",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = question.targetPhrase.greekTranslation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (state.mode == QuizMode.MULTIPLE_CHOICE) {
                question.options.forEach { option ->
                    val isSelected = state.selectedOptionId == option.id
                    val isTarget = option.id == question.targetPhrase.id
                    val bgColor = when {
                        !state.isAnswerChecked -> MaterialTheme.colorScheme.surface
                        isTarget -> Color(0xFF1B7A1B).copy(alpha = 0.18f)
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }

                    OutlinedCard(
                        onClick = { onSelectOption(option) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(containerColor = bgColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    ) {
                        Text(
                            text = option.greekTranslation,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected || (state.isAnswerChecked && isTarget)) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when (state.isAnswerCorrect) {
                        true -> Color(0xFF1B7A1B).copy(alpha = 0.16f)
                        false -> MaterialTheme.colorScheme.errorContainer
                        null -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 76.dp)
                ) {
                    if (state.assembledWords.isEmpty()) {
                        Text(
                            text = "Πάτησε τις λέξεις παρακάτω με τη σειρά που τις ακούς…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.assembledWords.forEach { token ->
                                AssistChip(
                                    onClick = { onRemoveWord(token) },
                                    label = { Text(token.text, fontWeight = FontWeight.SemiBold) }
                                )
                            }
                        }
                    }
                }

                val usedIds = state.assembledWords.map { it.id }.toSet()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    question.scrambledBank.filterNot { it.id in usedIds }.forEach { token ->
                        SuggestionChip(
                            onClick = { onAddWord(token) },
                            label = { Text(token.text) }
                        )
                    }
                }

                if (!state.isAnswerChecked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearWords,
                            enabled = state.assembledWords.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Καθαρισμός")
                            Spacer(Modifier.width(6.dp))
                            Text("Καθαρισμός")
                        }
                        Button(
                            onClick = onCheckWordBank,
                            enabled = state.assembledWords.size == question.expectedWords.size,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Έλεγχος")
                            Spacer(Modifier.width(6.dp))
                            Text("Έλεγχος")
                        }
                    }
                }
            }

            if (state.isAnswerChecked) {
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                ) {
                    Text("Επόμενη Ερώτηση")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Επόμενη")
                }
            }
        }
    }
}
